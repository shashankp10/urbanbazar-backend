package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.ProductRequest;
import com.bootcamp.urbanbazaar.dto.request.ProductUpdateRequest;
import com.bootcamp.urbanbazaar.dto.response.*;
import com.bootcamp.urbanbazaar.entity.category.Category;
import com.bootcamp.urbanbazaar.entity.product.Product;
import com.bootcamp.urbanbazaar.entity.product.ProductVariation;
import com.bootcamp.urbanbazaar.entity.user.Seller;
import com.bootcamp.urbanbazaar.enums.SortDirection;
import com.bootcamp.urbanbazaar.enums.StandardParam;
import com.bootcamp.urbanbazaar.exception.customException.*;
import com.bootcamp.urbanbazaar.jobs.EmailService;
import com.bootcamp.urbanbazaar.repository.category.CategoryRepo;
import com.bootcamp.urbanbazaar.repository.product.ProductRepo;
import com.bootcamp.urbanbazaar.repository.product.ProductVariationRepo;
import com.bootcamp.urbanbazaar.repository.user.SellerRepo;
import com.bootcamp.urbanbazaar.service.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.Message;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepo productRepo;
    private final CategoryRepo categoryRepo;
    private final SellerRepo sellerRepo;
    private final EmailService emailService;
    private final ModelMapper modelMapper;
    private final ObjectMapper objectMapper;
    private final ProductVariationRepo productVariationRepo;
    private final ProductVariationServiceImpl productVariationService;
    private final MessageSource messageSource;

    @PersistenceContext
    private EntityManager em;

    Locale locale  = LocaleContextHolder.getLocale();

    /**
     *
     *      SELLER Services
     */

    @Override
    public ProductResponse addNewProduct(ProductRequest productRequest) {
        // category id should be valid leaf category
        Category category = categoryRepo.findById(productRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.category.notfound", null, locale)));
        if (!categoryRepo.findByParentCategory(category).isEmpty()) {
            throw new InvalidResourceException(messageSource.getMessage("error.category.notleaf", null, locale));
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSeller = auth.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_SELLER"));
        if (!isSeller) {
            throw new InvalidTokenException(messageSource.getMessage("error.only.seller.allowed", null, locale));
        }

        String sellerEmail = auth.getName();
        Seller seller = sellerRepo.findByEmail(sellerEmail)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.seller.notfound", null, locale)));
        // check unique name wrt brand, category, seller
        boolean exists = productRepo.existsByNameAndBrandAndCategoryAndSeller(productRequest.getName(), productRequest.getBrand(), category, seller);
        if (exists) {
            throw new InvalidResourceException( messageSource.getMessage("error.product.exists", null, locale));
        }
        Product newProduct = new Product();
        newProduct.setBrand(productRequest.getBrand());
        newProduct.setName(productRequest.getName());
        newProduct.setCategory(category);
        newProduct.setDescription(productRequest.getDescription()== null ? "" : productRequest.getDescription());
        newProduct.setActive(false);
        newProduct.setCancellable(productRequest.getIsCancellable() != null && productRequest.getIsCancellable());
        newProduct.setReturnable(productRequest.getIsReturnable()!= null && productRequest.getIsReturnable());
        newProduct.setSeller(seller);
        Product savedProduct = productRepo.save(newProduct);

        // send email to admin to activate the product
        emailService.sendProductActivationRequestToAdmin(savedProduct, seller);

        return ProductResponse.builder()
            .id(savedProduct.getId())
            .name(savedProduct.getName())
            .brand(savedProduct.getBrand())
            .description(savedProduct.getDescription())
            .category(CategoryResponse.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .parentCategoryId(category.getParentCategory().getId())
                    .build()
            )
            .isCancellable(savedProduct.isCancellable())
            .isReturnable(savedProduct.isReturnable())
            .isActive(savedProduct.isActive())
            .sellerId(savedProduct.getSeller().getId())
            .build();
    }

    @Override
    public ProductResponse getProductById(Long productId) {
        String sellerEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.product.notfound", new Object[]{productId}, locale)));

        if (!product.getCreatedBy().equals(sellerEmail)) {
            throw new UnauthorizedResourceAccessException(messageSource.getMessage("error.product.notlistedbyuser", null, locale));
        }

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .category(CategoryResponse.builder()
                        .id(product.getCategory().getId())
                        .name(product.getCategory().getName())
                        .parentCategoryId(product.getCategory().getParentCategory().getId())
                        .build()
                )
                .isActive(product.isActive())
                .description(product.getDescription())
                .brand(product.getBrand())
                .isCancellable(product.isCancellable())
                .isReturnable(product.isReturnable())
                .sellerId(product.getSeller().getId())
                .build();

    }

    @Override
    public List<ProductResponse> getAllProduct(Integer pageNo, Integer pageSize,
                                               String sortBy, String order, String query) {

        Sort sort =  order.equalsIgnoreCase(SortDirection.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        String sellerEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Seller seller = sellerRepo.findByEmail(sellerEmail)
            .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.seller.notfound", null, locale)));

        Page<Product> pageRequest;
        List<ProductResponse> productResponseList = new ArrayList<>();
        if(query==null || query.isBlank()) {
            pageRequest = productRepo.findBySeller(seller, pageable);

        } else {
            Map<String, String> queryParams = productVariationService.parseQueryString(query);
            pageRequest = productRepo.filterProducts(seller.getId(), queryParams.get("brand"), queryParams.get("name"),
                queryParams.containsKey("isCancellable") ? Boolean.parseBoolean(queryParams.get("isCancellable")) : null,
                queryParams.containsKey("isReturnable") ? Boolean.parseBoolean(queryParams.get("isReturnable")) : null,
                pageable
            );
        }
        for(Product product : pageRequest) {
            Long currentCategoryId = product.getId();
            productResponseList.add(getProductById(currentCategoryId));
        }
        return productResponseList;
    }

    @Override
    public String deleteProductById(Long productId) {
        String sellerEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("product.notFound", new Object[]{productId}, LocaleContextHolder.getLocale())));

        // Check if the logged-in user is the creator of the product
        if (!product.getCreatedBy().equals(sellerEmail)) {
            throw new ResourceAccessDeniedException(messageSource.getMessage("product.notOwner", null, LocaleContextHolder.getLocale()));
        }

        // Check if the product is already deleted
        if (product.isDeleted()) {
            throw new ResourceNotFoundException(messageSource.getMessage("product.alreadyDeleted", new Object[]{productId}, LocaleContextHolder.getLocale()));
        }
        productRepo.deleteById(productId);
        return messageSource.getMessage("product.successDeleted", new Object[]{productId}, LocaleContextHolder.getLocale());

    }

    @Override
    public ProductResponse updateProduct(Long productId, ProductUpdateRequest productRequest) {
        // Check if product exists with productId
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("product.notFound", new Object[]{productId}, LocaleContextHolder.getLocale())));
        // Logged-in user should be the creator of the product
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String sellerEmail = auth.getName();
        if (!productRepo.findCreatedById(productId).equals(sellerEmail)) {
            throw new InvalidResourceException(messageSource.getMessage("product.notCreator", null, LocaleContextHolder.getLocale()));
        }

        // check unique name wrt brand, category, seller
        Seller seller = sellerRepo.findByEmail(sellerEmail)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.seller.notfound", null, LocaleContextHolder.getLocale())));
        boolean exists = productRepo.existsByNameAndBrandAndCategoryAndSeller(productRequest.getBrand(), productRequest.getName(), product.getCategory(), seller);
        if (exists) {
            throw new InvalidResourceException(messageSource.getMessage("product.productExists", null, LocaleContextHolder.getLocale()));
        }

        if (productRequest.getName() != null) product.setName(productRequest.getName());
        if (productRequest.getDescription() != null) product.setDescription(productRequest.getDescription());
        if (productRequest.getBrand() != null) product.setBrand(productRequest.getBrand());
        if (productRequest.getIsReturnable() != null) product.setReturnable(productRequest.getIsReturnable());
        if (productRequest.getIsCancellable() != null) product.setCancellable(productRequest.getIsCancellable());

        Product savedProduct = productRepo.save(product);
        return ProductResponse.builder()
                .id(savedProduct.getId())
                .name(savedProduct.getName())
                .brand(savedProduct.getBrand())
                .description(savedProduct.getDescription())
                .category(CategoryResponse.builder()
                        .id(savedProduct.getCategory().getId())
                        .name(savedProduct.getCategory().getName())
                        .parentCategoryId(savedProduct.getCategory().getParentCategory().getId())
                        .build()
                )
                .isCancellable(savedProduct.isCancellable())
                .isReturnable(savedProduct.isReturnable())
                .isActive(savedProduct.isActive())
                .sellerId(savedProduct.getSeller().getId())
                .build();
    }

    /**
     *
     *          CUSTOMER Services
     *
     */


    @Override
    public CustomerProductResponse getProductByIdForCustomer(Long productId) throws JsonProcessingException {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("product.notFound", new Object[]{productId}, locale)));

        Category category = categoryRepo.findById(product.getCategory().getId())
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("category.notFound", null, locale)));

        if (!product.isActive()) {
            throw new InvalidResourceException(messageSource.getMessage("product.notActive", null, locale));
        }
        List<ProductVariation> productVariationList = productVariationRepo.findAllByProduct(product);
        if (productVariationList.isEmpty()) {
            throw new InvalidResourceException(messageSource.getMessage("product.variation.empty", null, locale));
        }
        List<ProductVariationResponse> productVariationResponseList = new ArrayList<>();
        for(ProductVariation values : productVariationList) {
            Map<String, List<String>> jsonMetaFieldMap = objectMapper.readValue(values.getMetaData(), new TypeReference<>() {});

            ProductVariationResponse response = ProductVariationResponse.builder()
                .id(values.getId())
                .parentProduct(ProductResponse.builder()
                        .id(values.getProduct().getId())
                        .name(values.getProduct().getName())
                        .brand(values.getProduct().getBrand())
                        .isActive(values.getProduct().isActive())
                        .description(values.getProduct().getDescription())
                        .isCancellable(values.getProduct().isCancellable())
                        .isReturnable(values.getProduct().isReturnable())
                        .sellerId(values.getProduct().getSeller().getId())
                        .category(CategoryResponse.builder()
                                .id(values.getProduct().getCategory().getId())
                                .name(values.getProduct().getCategory().getName())
                                .parentCategoryId(values.getProduct().getCategory().getParentCategory().getId())
                                .build())
                        .build())
                .price(values.getPrice())
                .quantity(values.getQuantityAvailable())
                .jsonMetadataField(jsonMetaFieldMap)
                .isActive(values.isActive())
                .images(ProductImageResponse.builder()
                        .baseImage(productVariationService.getImageUrlIfExists(productId,null, values.getId(), "primary"))
                        .secondaryImage(productVariationService.getImageUrlsIfExists(productId, product.getName(), values.getId(), "secondary"))
                        .build())
                .build();
            productVariationResponseList.add(response);
        }
        CategoryResponse categoryResponse = CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .parentCategoryId(category.getParentCategory()==null ? null :  category.getParentCategory().getId())
                .build();
        return CustomerProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .brand(product.getBrand())
                .isCancellable(product.isCancellable())
                .isReturnable(product.isReturnable())
                .category(categoryResponse)
                .productVariationList(productVariationResponseList)
                .build();
    }

    @Override
    public List<List<CustomerProductResponse>> getAllProductByCategoryId(Integer pageNo, Integer pageSize,
                                                                         String sortBy, String order,
                                                                         String query, Long categoryId) throws JsonProcessingException {

        Sort sort =  order.equalsIgnoreCase(SortDirection.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        Category category = categoryRepo.findById(categoryId).orElseThrow(() ->
                new ResourceNotFoundException(messageSource.getMessage("category.notFound.byId", new Object[]{categoryId}, locale)));

        List<List<CustomerProductResponse>> response = new ArrayList<>();
        // check if it is a leaf category
        if(categoryRepo.findByParentCategory(category).isEmpty()) {
            return new ArrayList<>(List.of(helperToGetAllProductByCategory(category, pageable, query)));
        } else {
            // If it's not a leaf category! --> Implement DFS to get the leaf categories
            Deque<Category>  categoryStack = new ArrayDeque<>();
            categoryStack.offer(category);
            while(!categoryStack.isEmpty()) {
                Category currentCategory = categoryStack.poll();
                // check if it's a leaf category
                if(categoryRepo.findByParentCategory(currentCategory).isEmpty()) {
                    List<CustomerProductResponse> leafCategoryData = helperToGetAllProductByCategory(currentCategory, pageable, query);
                    if (leafCategoryData != null) {
                        // Remove all nulls from the list
                        leafCategoryData.removeIf(Objects::isNull);
                        if (!leafCategoryData.isEmpty()) {
                            response.add(leafCategoryData);
                        }
                    }

                } else {
                    // add all the child category into the stack
                    List<Category> childCategoryList = categoryRepo.findByParentCategory(currentCategory);
                    categoryStack.addAll(childCategoryList);
                }
            }
            return response;
        }
    }
    @Override
    public List<ProductResponse> getSimilarProduct(Integer pageNo, Integer pageSize, String sortBy, String order, /*String query,*/ Long productId) throws JsonProcessingException {
        Sort sort =  order.equalsIgnoreCase(SortDirection.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("product.not.found.byId", new Object[]{productId}, LocaleContextHolder.getLocale())));

        Page<Product> similarProductList = productRepo.findByBrandAndCategory_Id(product.getBrand(), product.getCategory().getId(), pageable);

        List<ProductResponse> productResponseList = new ArrayList<>();

        for(Product productResponse : similarProductList) {
            if(productResponse.getId().equals(productId))
                continue;
            productResponseList.add(ProductResponse.builder()
                    .id(productResponse.getId())
                    .name(productResponse.getName())
                    .brand(productResponse.getBrand())
                    .isActive(productResponse.isActive())
                    .description(productResponse.getDescription())
                    .isCancellable(productResponse.isCancellable())
                    .isReturnable(productResponse.isReturnable())
                    .sellerId(productResponse.getSeller().getId())
                    .category(CategoryResponse.builder()
                            .id(productResponse.getCategory().getId())
                            .name(productResponse.getCategory().getName())
                            .parentCategoryId(productResponse.getCategory().getParentCategory().getId())
                            .build())
                    .build()
            );
        }

        return productResponseList;

    }

    private List<CustomerProductResponse> helperToGetAllProductByCategory(Category category, Pageable pageable, String query) throws JsonProcessingException {
        Page<Product> listOfProduct;
        if(query==null || query.isEmpty()){
            listOfProduct = productRepo.findByCategory_IdAndIsActiveTrue(category.getId(), pageable);
        } else {
            Map<String, String> queryMap = productVariationService.parseQueryString(query);
            listOfProduct = getProductsByCategoryId(category.getId(), queryMap, pageable);
        }
        List<CustomerProductResponse> response = new ArrayList<>();

        for (Product product : listOfProduct) {
            List<ProductVariationResponse> productVariationResponseList = new ArrayList<>();

            for (ProductVariation variation : product.getProductVariations()) {
                Map<String, List<String>> metaDataMap = objectMapper.readValue(
                        variation.getMetaData(), new TypeReference<>() {}
                );

                ProductVariationResponse variationResponse = ProductVariationResponse.builder()
                    .id(variation.getId())
                    .price(variation.getPrice())
                    .quantity(variation.getQuantityAvailable())
                    .isActive(variation.isActive())
                    .jsonMetadataField(metaDataMap)
                    .images(ProductImageResponse.builder()
                        .baseImage(productVariationService.getImageUrlIfExists(
                                variation.getProduct().getId(), null, variation.getId(), "primary"))
                        .secondaryImage(productVariationService.getImageUrlsIfExists(variation.getProduct().getId(), variation.getProduct().getName(), variation.getId(), "secondary"))
                        .build())
                    .build();
                productVariationResponseList.add(variationResponse);
            }

            response.add(CustomerProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .brand(product.getBrand())
                .description(product.getDescription())
                .isCancellable(product.isCancellable())
                .isReturnable(product.isReturnable())
                .category(CategoryResponse.builder()
                    .id(product.getCategory().getId())
                    .name(product.getCategory().getName())
                    .parentCategoryId(product.getCategory().getParentCategory().getId())
                    .build())
                .productVariationList(productVariationResponseList)
                .build());
        }

        return response;
    }

    private Page<Product> getProductsByCategoryId(Long categoryId, Map<String, String> queryParams, Pageable pageable) {
        StringBuilder sql = new StringBuilder(
            "FROM product p " +
            "JOIN product_variation pv ON pv.product_id = p.id " +
            "WHERE p.category_id = :categoryId"
        );

        Set<String> standardParams = StandardParam.getAllParamNames();

        // Filters from Product
        if (queryParams.containsKey("brand")) {
            sql.append(" AND p.brand = :brand");
        }
        if (queryParams.containsKey("name")) {
            sql.append(" AND LOWER(p.name) LIKE :name");
        }
        if (queryParams.containsKey("isCancellable")) {
            sql.append(" AND p.is_cancellable = :isCancellable");
        }
        if (queryParams.containsKey("isReturnable")) {
            sql.append(" AND p.is_returnable = :isReturnable");
        }

        // Filters from variation.meta_data
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String key = entry.getKey();
            if (!standardParams.contains(key)) {
                sql.append(" AND JSON_CONTAINS(pv.meta_data, '\"")
                        .append(entry.getValue())
                        .append("\"', '$.")
                        .append(key)
                        .append("')");
            }
        }

        // Remove duplicates
        String querySql = "SELECT DISTINCT p.* " + sql;
        String countSql = "SELECT COUNT(DISTINCT p.id) " + sql;

        Query query = em.createNativeQuery(querySql, Product.class);
        Query countQuery = em.createNativeQuery(countSql);

        query.setParameter("categoryId", categoryId);
        countQuery.setParameter("categoryId", categoryId);

        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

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
                }
            }
        }

        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<Product> results = query.getResultList();
        long total = ((Number) countQuery.getSingleResult()).longValue();

        return new PageImpl<>(results, pageable, total);
    }

    /**
     *
     *     ADMIN Services
     */

    @Override
    public CustomerProductResponse getProductByIdForAdmin(Long productId) throws JsonProcessingException {
        Product product = productRepo.findProductById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("product.not.found.byId", new Object[]{productId}, LocaleContextHolder.getLocale())));

        Category category = categoryRepo.findCategoryById(product.getCategory().getId())
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("category.not.found", null, LocaleContextHolder.getLocale())));

        List<ProductVariation> productVariationList = productVariationRepo.findVariationsByProductId(productId);
        List<ProductVariationResponse> productVariationResponseList = new ArrayList<>();
        for(ProductVariation values : productVariationList) {
            Map<String, List<String>> jsonMetaFieldMap = objectMapper.readValue(
                    values.getMetaData(), new TypeReference<>() {});

            ProductVariationResponse response = ProductVariationResponse.builder()
                    .id(values.getId())
                    .parentProduct(ProductResponse.builder()
                            .id(values.getProduct().getId())
                            .name(values.getProduct().getName())
                            .brand(values.getProduct().getBrand())
                            .isActive(values.getProduct().isActive())
                            .description(values.getProduct().getDescription())
                            .isCancellable(values.getProduct().isCancellable())
                            .isReturnable(values.getProduct().isReturnable())
                            .sellerId(values.getProduct().getSeller().getId())
                            .category(CategoryResponse.builder()
                                    .id(values.getProduct().getCategory().getId())
                                    .name(values.getProduct().getCategory().getName())
                                    .parentCategoryId(values.getProduct().getCategory().getParentCategory().getId())
                                    .build())
                            .build())
                    .price(values.getPrice())
                    .quantity(values.getQuantityAvailable())
                    .isActive(values.isActive())
                    .jsonMetadataField(jsonMetaFieldMap)
                    .images(ProductImageResponse.builder()
                            .baseImage(productVariationService.getImageUrlIfExists(productId,null, values.getId(), "primary"))
                            .secondaryImage(productVariationService.getImageUrlsIfExists(productId, product.getName(), values.getId(), "secondary"))
                            .build())
                    .build();

            productVariationResponseList.add(response);
        }

        CategoryResponse categoryResponse = CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .parentCategoryId(category.getParentCategory()==null ? null : category.getParentCategory().getId())
                .build();

        return CustomerProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .brand(product.getBrand())
                .isCancellable(product.isCancellable())
                .isReturnable(product.isReturnable())
                .category(categoryResponse)
                .productVariationList(productVariationResponseList)
                .build();
    }

    @Override
    public List<CustomerProductResponse> getAllProducts(Integer pageNo, Integer pageSize, String sortBy, String order, String query) throws JsonProcessingException {
        Sort sort =  order.equalsIgnoreCase(SortDirection.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        Page<Product> listOfProduct = null;
        if(query==null || query.isEmpty()) {
            listOfProduct = productRepo.findAllByIsActiveTrue(pageable);
        } else {
            Map<String, String> jsonMetaFieldMap = productVariationService.parseQueryString(query);
            if (!jsonMetaFieldMap.containsKey("seller_id") && jsonMetaFieldMap.containsKey("category_id")) {
                listOfProduct = productRepo.findAllByCategory_IdAndIsActiveTrue(Long.valueOf(jsonMetaFieldMap.get("category_id")), pageable);
            }

            if (jsonMetaFieldMap.containsKey("seller_id") && !jsonMetaFieldMap.containsKey("category_id")) {
                listOfProduct = productRepo.findAllBySeller_IdAndIsActiveTrue(Long.valueOf(jsonMetaFieldMap.get("seller_id")), pageable);
            }

            if (jsonMetaFieldMap.containsKey("seller_id") && jsonMetaFieldMap.containsKey("category_id")) {
                listOfProduct = productRepo.findAllBySeller_IdAndCategory_IdAndIsActiveTrue(Long.valueOf(jsonMetaFieldMap.get("seller_id")), Long.valueOf(jsonMetaFieldMap.get("category_id")), pageable);
            }
        }
        List<CustomerProductResponse> response = new ArrayList<>();

        for (Product product : listOfProduct) {
            List<ProductVariationResponse> productVariationResponseList = new ArrayList<>();

            for (ProductVariation variation : product.getProductVariations()) {
                Map<String, List<String>> metaDataMap = objectMapper.readValue(
                        variation.getMetaData(), new TypeReference<>() {}
                );

                ProductVariationResponse variationResponse = ProductVariationResponse.builder()
                    .id(variation.getId())
                        .parentProduct(ProductResponse.builder()
                            .id(product.getId())
                            .name(product.getName())
                            .brand(product.getBrand())
                            .isActive(product.isActive())
                            .description(product.getDescription())
                            .isCancellable(product.isCancellable())
                            .isReturnable(product.isReturnable())
                            .sellerId(product.getSeller().getId())
                            .category(CategoryResponse.builder()
                                    .id(product.getCategory().getId())
                                    .name(product.getCategory().getName())
                                    .parentCategoryId(product.getCategory().getParentCategory().getId())
                                    .build())
                            .build())
                    .price(variation.getPrice())
                    .quantity(variation.getQuantityAvailable())
                    .isActive(variation.isActive())
                    .jsonMetadataField(metaDataMap)
                    .images(ProductImageResponse.builder()
                            .baseImage(productVariationService.getImageUrlIfExists(
                                    variation.getProduct().getId(), null, variation.getId(), "primary"))
                            .secondaryImage(productVariationService.getImageUrlsIfExists(variation.getProduct().getId(), variation.getProduct().getName(), variation.getId(), "secondary"))
                            .build())
                    .build();

                productVariationResponseList.add(variationResponse);
            }

            response.add(CustomerProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .brand(product.getBrand())
                .description(product.getDescription())
                .isCancellable(product.isCancellable())
                .isReturnable(product.isReturnable())
                .category(CategoryResponse.builder()
                        .id(product.getCategory().getId())
                        .name(product.getCategory().getName())
                        .parentCategoryId(product.getCategory().getParentCategory().getId())
                        .build())
                .productVariationList(productVariationResponseList)
                .build());
        }

        return response;
    }

    @Override
    public String updateProductActivationStatus(Long productId, String status) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("product.not.found.byId", new Object[]{productId}, LocaleContextHolder.getLocale())));

        if (status != null && (status.isBlank() || (!status.equalsIgnoreCase("true") && !status.equalsIgnoreCase("false")))) {
            throw new InvalidResourceException(messageSource.getMessage("product.status.invalid", null, LocaleContextHolder.getLocale()));
        }

        Seller seller = product.getSeller();

        if (status == null || status.isBlank() || status.equalsIgnoreCase("true")) {
            if (product.isActive())
                throw new InvalidResourceException(messageSource.getMessage("product.already.active", null, LocaleContextHolder.getLocale()));
            product.setActive(true);
            productRepo.save(product);
            emailService.sendProductActivationStatusToSeller(product, seller, true);
            return messageSource.getMessage("product.activated.success", null, LocaleContextHolder.getLocale());
        } else {
            if (!product.isActive())
                throw new InvalidResourceException(messageSource.getMessage("product.already.deactive", null, LocaleContextHolder.getLocale()));
            product.setActive(false);
            productRepo.save(product);
            emailService.sendProductActivationStatusToSeller(product, seller, false);
            return messageSource.getMessage("product.deactivated.success", null, LocaleContextHolder.getLocale());
        }
    }


}
