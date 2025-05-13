package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.ProductVariationRequest;
import com.bootcamp.urbanbazaar.dto.request.ProductVariationUpdationRequest;
import com.bootcamp.urbanbazaar.dto.response.*;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValuesId;
import com.bootcamp.urbanbazaar.entity.product.Product;
import com.bootcamp.urbanbazaar.entity.product.ProductVariation;
import com.bootcamp.urbanbazaar.enums.SortDirection;
import com.bootcamp.urbanbazaar.enums.StandardParam;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.customException.ResourceAccessDeniedException;
import com.bootcamp.urbanbazaar.exception.customException.ResourceNotFoundException;
import com.bootcamp.urbanbazaar.exception.customException.UnauthorizedResourceAccessException;
import com.bootcamp.urbanbazaar.repository.category.CategoryMetadataFieldRepo;
import com.bootcamp.urbanbazaar.repository.category.CategoryMetadataFieldValuesRepo;
import com.bootcamp.urbanbazaar.repository.product.ProductRepo;
import com.bootcamp.urbanbazaar.repository.product.ProductVariationRepo;
import com.bootcamp.urbanbazaar.repository.user.SellerRepo;
import com.bootcamp.urbanbazaar.service.ProductVariationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidDefinitionException;
import jakarta.mail.Message;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductVariationServiceImpl implements ProductVariationService {

    @Value("${base.image.url}")
    private String BASE_IMAGE_PATH ;

    private final ProductRepo productRepo;
    private final CategoryMetadataFieldRepo categoryMetadataFieldRepo;
    private final CategoryMetadataFieldValuesRepo categoryMetadataFieldValuesRepo;
    private final ObjectMapper objectMapper;
    private final ProductVariationRepo productVariationRepo;
    private final SellerRepo sellerRepo;
    private final MessageSource messageSource;
    private final UserServiceImpl userServiceImpl;

    @PersistenceContext
    private EntityManager em;

    Locale locale  = LocaleContextHolder.getLocale();


    @Override
    @Transactional
    public ProductVariationResponse addNewProductVariation(ProductVariationRequest productVariationRequest) throws JsonProcessingException {

        // check if Product ID should be valid
        log.info("Adding new product variation for productId: {}", productVariationRequest.getProductId());
        Product product = productRepo.findById(productVariationRequest.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.product.notfound", null, locale)));

        String sellerEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if(!product.getCreatedBy().equals(sellerEmail)) {
            throw new ResourceAccessDeniedException("Product is not listed by you!");
        }

        // Product should be non-deleted and active
        if (!product.isActive()) {
            throw new InvalidResourceException(messageSource.getMessage("error.product.inactive", null, locale));
        }

        if (product.isDeleted()) {
            throw new InvalidResourceException(messageSource.getMessage("error.product.deleted", null, locale));
        }


        if (productVariationRequest.getBaseImage() == null) {
            throw new InvalidResourceException(messageSource.getMessage("error.product.variation.primaryimage.empty", null, locale));
        }

        if (productVariationRequest.getCategoryMetadataField() == null || productVariationRequest.getCategoryMetadataField().isBlank()) {
            throw new InvalidResourceException(messageSource.getMessage("error.product.variation.metadata.empty", null, locale));
        }

        String jsonMetadataField = productVariationRequest.getCategoryMetadataField();
        TreeMap<String, List<String>> metadataFieldMap = objectMapper.readValue(jsonMetadataField, new TypeReference<>(){});

        // check if all the input values are unique
        for (Map.Entry<String, List<String>> entry : metadataFieldMap.entrySet()) {
            String key = entry.getKey();
            List<String> valueList = entry.getValue();

            Set<String> uniqueValues = new HashSet<>();
            for (String value : valueList) {
                if (!uniqueValues.add(value)) {
                    throw new InvalidResourceException("Duplicate value found for key '" + key + "': " + value);
                }
            }
        }

        // Ideally each variation of a product should be unique, but there's no hard requirement for this. It's a good to have constraint.
        List<String> metaData = productVariationRepo.findMetaDataByProductId(product.getId());
        for(String value : metaData) {
            TreeMap<String, List<String>> currentMetadataFieldMap = objectMapper.readValue(value, new TypeReference<>(){});
            if(currentMetadataFieldMap.equals(metadataFieldMap))
                throw new InvalidResourceException(messageSource.getMessage("error.product.variation.duplicate", null, locale));
        }

        // Variation should have at least one ""metadata field - value"" added, and all variations of a product should have same metadata structure. --> for this I'm using TreeMap to store keys in sorted order
        for(Map.Entry<String, List<String>> map : metadataFieldMap.entrySet()) {
            String key = map.getKey();
            if(!categoryMetadataFieldRepo.existsByName(key))
                throw new InvalidResourceException(messageSource.getMessage("error.metadatafield.notfound", new Object[]{key}, locale));
            Long categoryMetaFieldId = categoryMetadataFieldRepo.findIdByName(key);
            Long categoryId = product.getCategory().getId();
            CategoryMetadataFieldValuesId compositeId = new CategoryMetadataFieldValuesId(categoryId, categoryMetaFieldId);
            String metadataFieldValues = categoryMetadataFieldValuesRepo.findById(compositeId)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.metadatafieldvalue.notfound", new Object[]{key}, locale)))
                    .getFieldValues();
            List<String> value = map.getValue();
            if (value.isEmpty()) {
                throw new InvalidResourceException(messageSource.getMessage("error.metadatafield.value.empty", null, locale));
            }

                // Check --> Each metadata field value sent should be from within the possible field values defined for that field in the category
            String[] metadataFieldValuesFromAdmin = metadataFieldValues.split(",");
            Set<String> set = new HashSet<>(Arrays.stream(metadataFieldValuesFromAdmin).toList());
            for (String values : value) {
                if (!set.contains(values.toLowerCase())) {
                    throw new InvalidResourceException(messageSource.getMessage("error.metadatafield.value.invalid", new Object[]{value}, locale));
                }
            }
        }

        ProductVariation productVariation = new ProductVariation();
        productVariation.setProduct(product);
        productVariation.setPrice(productVariationRequest.getPrice());
        productVariation.setQuantityAvailable(productVariationRequest.getQuantity());

        String sortedJsonMetadata = objectMapper.writeValueAsString(metadataFieldMap);
        productVariation.setMetaData(sortedJsonMetadata);

        productVariation.setPrimaryImageName(productVariationRequest.getBaseImage().getOriginalFilename());
        productVariation.setActive(true);

        ProductVariation savedProductVariation = productVariationRepo.save(productVariation);

        // Image should be in a valid image format --> PRIMARY IMAGE
        String primaryImageUrl = null;
        String filename = productVariationRequest.getBaseImage().getOriginalFilename();
        if (filename != null && !filename.matches("(?i).+\\.(jpg|jpeg|png)$")) {
            throw new ResourceNotFoundException(messageSource.getMessage("error.image.invalid.format", null, locale));
        } else {
            saveImage(productVariationRequest.getBaseImage(), product.getId(), null, savedProductVariation.getId(), "primary");
            primaryImageUrl = getImageUrlIfExists(productVariationRequest.getProductId(), null,  savedProductVariation.getId(), "primary");
        }

        // Handling secondary image
        List<String> secondaryImageResponseList = new ArrayList<>();
        if(productVariationRequest.getSecondaryImages()!=null) {
            List<MultipartFile> secondaryImageList = productVariationRequest.getSecondaryImages();
            int index = 1;
            for (MultipartFile secondaryImage : secondaryImageList) {
                filename = secondaryImage.getOriginalFilename();
                if (filename != null && !filename.matches("(?i).+\\.(jpg|jpeg|png)$")) {
                    throw new ResourceNotFoundException(messageSource.getMessage("error.image.invalid.format", null, locale));
                } else {
                    String imageName = savedProductVariation.getId() + "_secondaryImage" + index++;
                    saveImage(secondaryImage, product.getId(), imageName, savedProductVariation.getId(),"secondary");
                    secondaryImageResponseList.add(getImageUrlIfExists(product.getId(),imageName, savedProductVariation.getId(),"secondary"));
                }
            }
        }


        TreeMap<String, List<String>> jsonMetaFieldMap = objectMapper.readValue(savedProductVariation.getMetaData(), new TypeReference<>() {});

        return ProductVariationResponse.builder()
            .id(savedProductVariation.getId())
            .parentProduct(ProductResponse.builder()
                .id(productVariation.getProduct().getId())
                .name(productVariation.getProduct().getName())
                .brand(productVariation.getProduct().getBrand())
                .description(productVariation.getProduct().getDescription())
                .category(CategoryResponse.builder()
                    .id(productVariation.getProduct().getCategory().getId())
                    .name(productVariation.getProduct().getCategory().getName())
                    .parentCategoryId(productVariation.getProduct().getCategory().getParentCategory().getId())
                    .build()
                )
                .isCancellable(productVariation.getProduct().isCancellable())
                .isReturnable(productVariation.getProduct().isReturnable())
                .isActive(productVariation.getProduct().isActive())
                .sellerId(productVariation.getProduct().getSeller().getId())
                .build()
            )
            .price(savedProductVariation.getPrice())
            .quantity(savedProductVariation.getQuantityAvailable())
            .isActive(savedProductVariation.isActive())
            .jsonMetadataField(jsonMetaFieldMap)
            .images(ProductImageResponse.builder()
                .baseImage(primaryImageUrl)
                .secondaryImage(secondaryImageResponseList)
                .build()
            )
            .build();
    }

    @Override
    public ProductVariationResponse getProductVariationById(Long productVariationId) throws JsonProcessingException {
        String sellerEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Fetching product variation for ID: {} by seller: {}", productVariationId, sellerEmail);
        ProductVariation productVariation = productVariationRepo.findById(productVariationId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.product.variation.notfound", new Object[]{productVariationId}, locale)));
        if (!productVariation.getCreatedBy().equals(sellerEmail))
            throw new ResourceAccessDeniedException(messageSource.getMessage("error.product.variation.unauthorized", null, locale));

        Map<String, List<String>> jsonMetaFieldMap = objectMapper.readValue(productVariation.getMetaData(), new TypeReference<>() {});

        return ProductVariationResponse.builder()
            .id(productVariation.getId())
            .parentProduct(ProductResponse.builder()
                .id(productVariation.getProduct().getId())
                .name(productVariation.getProduct().getName())
                .brand(productVariation.getProduct().getBrand())
                .description(productVariation.getProduct().getDescription())
                .category(CategoryResponse.builder()
                    .id(productVariation.getProduct().getCategory().getId())
                    .name(productVariation.getProduct().getCategory().getName())
                    .parentCategoryId(productVariation.getProduct().getCategory().getParentCategory().getId())
                    .build()
                )
                .isCancellable(productVariation.getProduct().isCancellable())
                .isReturnable(productVariation.getProduct().isReturnable())
                .isActive(productVariation.getProduct().isActive())
                .sellerId(productVariation.getProduct().getSeller().getId())
                .build()
            )
            .price(productVariation.getPrice())
            .images(ProductImageResponse.builder()
                .baseImage(getImageUrlIfExists(productVariation.getProduct().getId(), null, productVariation.getId(), "primary"))
                .secondaryImage(getImageUrlsIfExists(productVariation.getProduct().getId(), productVariation.getProduct().getName(), productVariation.getId(), "secondary"))
                .build())
            .quantity(productVariation.getQuantityAvailable())
            .isActive(productVariation.isActive())
            .jsonMetadataField(jsonMetaFieldMap)
            .build();

    }

    @Override
    public ProductVariationAllResponse getAllProductVariation(Long productId, Integer pageNo, Integer pageSize, String sortBy, String order, String query) throws JsonProcessingException {
        Sort sort = order.equalsIgnoreCase(SortDirection.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        String sellerEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Fetching all product variations for productId: {} by seller: {}", productId, sellerEmail);
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("product.not.found.byId", new Object[]{productId}, LocaleContextHolder.getLocale())));

        if (!product.getCreatedBy().equals(sellerEmail)) {
            throw new UnauthorizedResourceAccessException(messageSource.getMessage("error.product.notlistedbyuser", null, locale));
        }

        Page<ProductVariation> pageRequest;

        if (query == null || query.isBlank()) {
            log.debug("Fetching active product variations without query for productId: {}", productId);
            pageRequest = productVariationRepo.findByCreatedByAndProduct_IdAndIsActiveTrue(sellerEmail, productId, pageable);

        } else {
            log.debug("Fetching product variations for productId: {} with query: {}", productId, query);
            Map<String, String> queryMap = parseQueryString(query);
            Long sellerId = sellerRepo.findByEmail(sellerEmail)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.seller.notfound", null, locale)))
                    .getId();
            pageRequest = searchProductsDynamic(sellerId, productId, queryMap, pageable);
        }

        List<ProductVariationSellerResponse> productVariationResponsesList = new ArrayList<>();
        for(ProductVariation values : pageRequest.getContent()) {
            Map<String, List<String>> jsonMetaFieldMap = objectMapper.readValue(values.getMetaData(), new TypeReference<>() {});

            productVariationResponsesList.add(ProductVariationSellerResponse.builder()
                .id(values.getId())
                .price(values.getPrice())
                .quantity(values.getQuantityAvailable())
                .isActive(values.isActive())
                .metadataFieldValues(jsonMetaFieldMap)
                .baseImage(getImageUrlIfExists(productId,null, values.getId(), "primary"))
                .build());
        }
        return ProductVariationAllResponse.builder()
            .parentProduct(ProductResponse.builder()
                .id(productId)
                .name(product.getName())
                .brand(product.getBrand())
                .isActive(product.isActive())
                .category(CategoryResponse.builder()
                    .id(product.getCategory().getId())
                    .name(product.getCategory().getName())
                    .parentCategoryId(product.getCategory().getParentCategory().getId())
                    .build())
                .description(product.getDescription())
                .isCancellable(product.isCancellable())
                .isReturnable(product.isReturnable())
                .sellerId(product.getSeller().getId())
                .build())
            .productVariationResponses(productVariationResponsesList)
            .build();
    }

    @Transactional
    @Override
    public ProductVariationResponse updateProductVariation(Long productVariationId, ProductVariationUpdationRequest productVariationRequest) throws JsonProcessingException {
        ProductVariation productVariation = productVariationRepo.findById(productVariationId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.product.variation.notfound", new Object[]{productVariationId}, locale)));

        if(productVariationRequest==null) {
            throw new InvalidResourceException("Nothing to update!");
        }

        // Logged-in user should be the creator of the product
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String sellerEmail = auth.getName();
        if (!productVariationRepo.findCreatedById(productVariationId).equals(sellerEmail)) {
            throw new ResourceAccessDeniedException(messageSource.getMessage("error.unauthorized.update.variation", null, locale));
        }

        if (productVariation.getProduct()!=null && !productVariation.getProduct().isActive()) {
            throw new InvalidResourceException(messageSource.getMessage("error.product.notactive", null, locale));
        }
        if (productVariation.getProduct()!=null && productVariation.getProduct().isDeleted()) {
            throw new InvalidResourceException(messageSource.getMessage("error.product.deleted", null, locale));
        }

        // Handle metadata field validation if provided
        if (productVariation.getProduct()!=null && productVariationRequest.getCategoryMetadataField() != null) {
            String jsonMetadataField = productVariationRequest.getCategoryMetadataField();
            TreeMap<String, List<String>> metadataFieldMap = objectMapper.readValue(jsonMetadataField, new TypeReference<>(){});

            // Validation for metadata fields
            for(Map.Entry<String, List<String>> map : metadataFieldMap.entrySet()) {
                String key = map.getKey();
                if (!categoryMetadataFieldRepo.existsByName(key)) {
                    throw new InvalidResourceException(messageSource.getMessage("error.metadata.key.notexists", new Object[]{key}, locale));
                }

                Long categoryMetaFieldId = categoryMetadataFieldRepo.findIdByName(key);
                Long categoryId = productVariation.getProduct().getId();
                CategoryMetadataFieldValuesId compositeId = new CategoryMetadataFieldValuesId(categoryId, categoryMetaFieldId);
                String metadataFieldValues = categoryMetadataFieldValuesRepo.findById(compositeId)
                        .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.metadata.value.notfound", new Object[]{key}, locale)))
                        .getFieldValues();List<String> value = map.getValue();
                if (value.isEmpty()) {
                    throw new InvalidResourceException(messageSource.getMessage("error.metadata.value.empty", null, locale));
                }

                // Check --> Each metadata field value sent should be from within the possible field values defined for that field in the category
                String[] metadataFieldValuesFromAdmin = metadataFieldValues.split(",");
                Set<String> validValues = new HashSet<>(Arrays.stream(metadataFieldValuesFromAdmin).toList());
                for (String v : value) {
                    if (!validValues.contains(v.toLowerCase())) {
                        throw new InvalidResourceException(messageSource.getMessage("error.metadata.invalid.value", new Object[]{v}, locale));
                    }
                }
            }

            // Update metadata
            String sortedJsonMetadata = objectMapper.writeValueAsString(metadataFieldMap);
            productVariation.setMetaData(sortedJsonMetadata);
        }

        if (productVariation.getProduct()!=null && productVariationRequest.getPrice() != null) {
            productVariation.setPrice(productVariationRequest.getPrice());
        }
        if (productVariation.getProduct()!=null && productVariationRequest.getQuantity() != null) {
            productVariation.setQuantityAvailable(productVariationRequest.getQuantity());
        }
        if (productVariation.getProduct()!=null && productVariationRequest.getIsActive() != null) {
            productVariation.setActive(productVariationRequest.getIsActive());
        }

        ProductVariation updatedProductVariation = productVariationRepo.save(productVariation);

        String filename = null;
        String primaryImageUrl = null;
        if(productVariation.getProduct()!=null && productVariationRequest.getBaseImage()!=null) {
            // Image should be in a valid image format --> PRIMARY IMAGE
            filename = productVariationRequest.getBaseImage().getOriginalFilename();
            if (filename != null && !filename.matches("(?i).+\\.(jpg|jpeg|png)$")) {
                throw new ResourceNotFoundException(messageSource.getMessage("error.image.invalid.format", null, locale));
            } else {
                deleteImage(productVariation.getProduct().getId(), productVariation.getId(), productVariation.getProduct().getName(), "primary");
                saveImage(productVariationRequest.getBaseImage(), productVariation.getProduct().getId(), null, updatedProductVariation.getId(),"primary");
                primaryImageUrl = getImageUrlIfExists(productVariationRequest.getProductId(), null, updatedProductVariation.getId(),"primary");
            }
        }

        List<String> secondaryImageResponseList = new ArrayList<>();
        if(productVariation.getProduct() != null && productVariationRequest.getSecondaryImages() != null && !productVariationRequest.getSecondaryImages().isEmpty()) {
            List<MultipartFile> secondaryImageList = productVariationRequest.getSecondaryImages();

            int index = 1;
            for (MultipartFile secondaryImage : secondaryImageList) {
                filename = secondaryImage.getOriginalFilename();
                if (filename != null && !filename.matches("(?i).+\\.(jpg|jpeg|png)$")) {
                    throw new ResourceNotFoundException(messageSource.getMessage("error.image.invalid.format", null, locale));
                } else {
                    String imageName = productVariation.getProduct().getId() + "_secondaryImage" + index++;
                    deleteImage(productVariation.getProduct().getId(), productVariation.getId(), imageName, "secondary");
                    saveImage(secondaryImage, productVariation.getProduct().getId(), imageName,updatedProductVariation.getId(), "secondary");
                    secondaryImageResponseList.add(getImageUrlIfExists(productVariation.getProduct().getId(),imageName, updatedProductVariation.getId(),"secondary"));
                }
            }
        }

        // Convert metadata JSON string back to TreeMap for response
        TreeMap<String, List<String>> jsonMetaFieldMap = objectMapper.readValue(updatedProductVariation.getMetaData(), new TypeReference<>() {});

        // Build and return response
        return ProductVariationResponse.builder()
            .id(updatedProductVariation.getId())
            .parentProduct(ProductResponse.builder()
                .id(updatedProductVariation.getProduct().getId())
                .name(updatedProductVariation.getProduct().getName())
                .brand(updatedProductVariation.getProduct().getBrand())
                .description(updatedProductVariation.getProduct().getDescription())
                .category(CategoryResponse.builder()
                    .id(updatedProductVariation.getProduct().getCategory().getId())
                    .name(updatedProductVariation.getProduct().getCategory().getName())
                    .parentCategoryId(updatedProductVariation.getProduct().getCategory().getParentCategory().getId())
                    .build()
                )
                .isCancellable(updatedProductVariation.getProduct().isCancellable())
                .isReturnable(updatedProductVariation.getProduct().isReturnable())
                .isActive(updatedProductVariation.getProduct().isActive())
                .sellerId(updatedProductVariation.getProduct().getSeller().getId())
                .build()
            )
            .price(updatedProductVariation.getPrice())
            .quantity(updatedProductVariation.getQuantityAvailable())
            .jsonMetadataField(jsonMetaFieldMap)
            .images(ProductImageResponse.builder()
                .baseImage(primaryImageUrl)
                .secondaryImage(secondaryImageResponseList)
                .build()
            )
            .isActive(updatedProductVariation.isActive())
            .build();

    }

    private Page<ProductVariation> searchProductsDynamic(Long sellerId, Long productId, Map<String, String> queryParams, Pageable pageable) {
        // Base SQL query - making sellerId optional
        StringBuilder baseSql = new StringBuilder (
            "FROM product_variation pv " +
            "JOIN product p ON pv.product_id = p.id " +
            "WHERE 1=1"  // Always true condition to simplify adding filters
        );


        // Add sellerId filter only if provided
        if (sellerId != null) {
            baseSql.append(" AND p.seller_id = :sellerId");
        }

        if (productId != null) {
            baseSql.append(" AND p.id = :productId");
        }

        StringBuilder filterBuilder = new StringBuilder();

        // Define standard parameters
        Set<String> standardParams = StandardParam.getAllParamNames();  // Taking values from StandardParam enum

        // Filters from Product
        if (queryParams.containsKey("brand")) {
            filterBuilder.append(" AND p.brand = :brand");
        }
        if (queryParams.containsKey("name")) {
            filterBuilder.append(" AND LOWER(p.name) LIKE :name");
        }
        if (queryParams.containsKey("isCancellable")) {
            filterBuilder.append(" AND p.is_cancellable = :isCancellable");
        }
        if (queryParams.containsKey("isReturnable")) {
            filterBuilder.append(" AND p.is_returnable = :isReturnable");
        }

        // Filters from ProductVariation
        if (queryParams.containsKey("minPrice")) {
            filterBuilder.append(" AND pv.price >= :minPrice");
        }
        if (queryParams.containsKey("maxPrice")) {
            filterBuilder.append(" AND pv.price <= :maxPrice");
        }

        // metaData filters from ProductVariation
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String key = entry.getKey();

            // Skip standard params
            if (standardParams.contains(key)) {
                continue;
            }

            // Assume all non-standard params are metadata keys
            // JSON_CONTAINS for array-based metadata filtering
            filterBuilder.append(" AND JSON_CONTAINS(pv.meta_data, '\"")
                    .append(entry.getValue())
                    .append("\"', '$.")
                    .append(key)
                    .append("')");
        }

        String finalQuerySql = "SELECT pv.* " + baseSql + filterBuilder;
        String finalCountSql = "SELECT COUNT(*) " + baseSql + filterBuilder;

        // Sorting
        if (pageable.getSort().isSorted()) {
            Sort.Order sortOrder = pageable.getSort().stream().findFirst().orElse(null);
            if (sortOrder != null) {
                finalQuerySql += " ORDER BY pv." + sortOrder.getProperty() + " " + sortOrder.getDirection();
            }
        }

        Query query = em.createNativeQuery(finalQuerySql, ProductVariation.class);
        Query countQuery = em.createNativeQuery(finalCountSql);


        // Set parameters - only set sellerId if it's not null
        if (sellerId != null) {
            query.setParameter("sellerId", sellerId);
            countQuery.setParameter("sellerId", sellerId);
        }

        if (productId != null) {
            query.setParameter("productId", productId);
            countQuery.setParameter("productId", productId);
        }

        // Set dynamic parameters
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            // Only set parameters for standard fields that use named parameters
            if (standardParams.contains(key)) {
                switch (key) {
                    case "brand" -> {
                        query.setParameter("brand", value);
                        countQuery.setParameter("brand", value);
                    }
                    case "name" -> {
                        String pattern = "%" + value.toLowerCase() + "%";
                        query.setParameter("name", pattern);
                        countQuery.setParameter("name", pattern);
                    }
                    case "isCancellable", "isReturnable" -> {
                        Boolean boolVal = Boolean.parseBoolean(value);
                        query.setParameter(key, boolVal);
                        countQuery.setParameter(key, boolVal);
                    }
                    case "minPrice", "maxPrice" -> {
                        BigDecimal priceVal = new BigDecimal(value);
                        query.setParameter(key, priceVal);
                        countQuery.setParameter(key, priceVal);
                    }
                }
            }
        }

        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<ProductVariation> resultList = query.getResultList();
        long total = ((Number) countQuery.getSingleResult()).longValue();

        return new PageImpl<>(resultList, pageable, total);
    }

    public Map<String, String> parseQueryString(String queryString) {
        Map<String, String> params = new HashMap<>();
        if (queryString == null || queryString.isEmpty()) {
            return params;
        }

        String[] pairs = queryString.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split(":");
            if (keyValue.length == 2) {
                params.put(keyValue[0].trim(), keyValue[1].trim());
            }
        }
        return params;
    }

    private void saveImage(MultipartFile profileImage, Long productId, String productName, Long productVariationId, String type) {
        Locale locale = LocaleContextHolder.getLocale();
        try {
            File directory = new File(BASE_IMAGE_PATH + File.separator + "products" + File.separator + productId
                    + File.separator + "variations" + File.separator + productVariationId);

            // Get the file extension
            String originalFilename = profileImage.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            if (type.equals("primary")) {
                if (!directory.exists()) {
                    directory.mkdirs();
                    log.info("Created directory: " + directory.getAbsolutePath());
                }

                String filePathPrimary = directory.getAbsolutePath() + File.separator + productVariationId + fileExtension;
                File dest = new File(filePathPrimary);
                profileImage.transferTo(dest);
                log.info("Primary image saved successfully at: " + filePathPrimary);

            } else {
                directory = new File(directory + File.separator + "secondary");
                if (!directory.exists()) {
                    directory.mkdirs();
                    log.info("Created directory: " + directory.getAbsolutePath());
                }

                String filePathSecondary = directory.getAbsolutePath() + File.separator + productName + fileExtension;
                File dest = new File(filePathSecondary);
                profileImage.transferTo(dest);
                log.info("Secondary image saved successfully at: " + filePathSecondary);
            }

        } catch (IOException e) {
            log.error("Error saving profile image", e);
            throw new RuntimeException(messageSource.getMessage("message.user.failed.save.profile", null, locale));
        }
    }

    private void deleteImage(Long productId, Long productVariationId, String productName, String type) {
        Locale locale = LocaleContextHolder.getLocale();
        try {
            File variationDir = new File(BASE_IMAGE_PATH + File.separator + "products" + File.separator + productId + File.separator + "variations" + File.separator + productVariationId);

            File targetFile;
            if ("primary".equals(type)) {
                if (!variationDir.exists()) {
                    log.warn("Primary image directory does not exist: " + variationDir.getAbsolutePath());
                    return;
                }
                String prefix = productVariationId + ".";
                File[] matches = variationDir.listFiles((dir, name) -> name.startsWith(prefix));
                if (matches == null || matches.length == 0) {
                    log.warn("No primary image found for variation " + productVariationId
                            + " in " + variationDir.getAbsolutePath());
                    return;
                }
                targetFile = matches[0];

            } else {
                // secondary: stored in subfolder "secondary" with name productName + extension
                File secondaryDir = new File(variationDir, "secondary");
                if (!secondaryDir.exists()) {
                    log.warn("Secondary image directory does not exist: " + secondaryDir.getAbsolutePath());
                    return;
                }
                String prefix = productName + ".";
                File[] matches = secondaryDir.listFiles((dir, name) -> name.startsWith(prefix));
                if (matches == null || matches.length == 0) {
                    log.warn("No secondary image found for product " + productName
                            + " in " + secondaryDir.getAbsolutePath());
                    return;
                }
                targetFile = matches[0];
            }

            // Attempt delete
            if (targetFile.delete()) {
                log.info(type + " image deleted successfully: " + targetFile.getAbsolutePath());
            } else {
                log.error("Failed to delete " + type + " image at: " + targetFile.getAbsolutePath());
                throw new RuntimeException(
                        messageSource.getMessage("message.user.failed.delete.profile", null, locale)
                );
            }

        } catch (SecurityException e) {
            log.error("Security exception deleting image", e);
            throw new RuntimeException(
                    messageSource.getMessage("message.user.failed.delete.profile", null, locale), e
            );
        }
    }

    public String getImageUrlIfExists(Long productId, String productName, Long productVariationId, String type) {
        if(type.equals("primary")) {
            File dir = new File(BASE_IMAGE_PATH + File.separator + "products" + File.separator + productId
                    + File.separator + "variations" + File.separator + productVariationId);
            if (dir.exists() && dir.isDirectory()) {
                File[] matchingFiles = dir.listFiles(file -> file.getName().startsWith(productVariationId.toString()));
                if (matchingFiles != null && matchingFiles.length > 0) {
                    return String.format(
                        "http://%s:8080/api/images/product/primary/%s",
                        userServiceImpl.getIP(),
                        matchingFiles[0].getName()
                    );

                }
            }
            return null;
        } else {
            File dir = new File(BASE_IMAGE_PATH + File.separator + "products" + File.separator + productId
                    + File.separator + "variations" + File.separator + productVariationId + File.separator + "secondary");
            if (dir.exists() && dir.isDirectory()) {
                File[] matchingFiles = dir.listFiles(file -> file.getName().startsWith(productName));
                if (matchingFiles != null && matchingFiles.length > 0) {
                    return String.format(
                        "http://%s:8080/api/images/product/secondary/%s",
                        userServiceImpl.getIP(),
                        matchingFiles[0].getName()
                    );

                }
            }
            return null;
        }
    }

    public List<String> getImageUrlsIfExists(Long productId, String productName, Long productVariationId, String type) {
        List<String> imageUrls = new ArrayList<>();
        String baseDirPath = BASE_IMAGE_PATH + File.separator + "products" + File.separator + productId
                + File.separator + "variations" + File.separator + productVariationId;

        File dir;

        if ("primary".equalsIgnoreCase(type)) {
            dir = new File(baseDirPath);
            if (dir.exists() && dir.isDirectory()) {
                File[] matchingFiles = dir.listFiles(file -> file.getName().startsWith(productVariationId.toString()));
                if (matchingFiles != null && matchingFiles.length > 0) {
                    String imageUrl = String.format(
                        "http://%s:8080/api/images/product/primary/%s",
                        userServiceImpl.getIP(),
                        matchingFiles[0].getName()
                    );
                    imageUrls.add(imageUrl);
                }
            }
        } else if ("secondary".equalsIgnoreCase(type)) {
            dir = new File(baseDirPath + File.separator + "secondary");
            if (dir.exists() && dir.isDirectory()) {
                File[] matchingFiles = dir.listFiles(file -> file.getName().contains(productVariationId.toString()));
                if (matchingFiles != null && matchingFiles.length > 0) {
                    imageUrls = Arrays.stream(matchingFiles)
                        .map(file -> String.format(
                            "http://%s:8080/api/images/product/secondary/%s",
                            userServiceImpl.getIP(),
                            file.getName()))
                        .collect(Collectors.toList());
                }
            }
        }

        return imageUrls;
    }

}
