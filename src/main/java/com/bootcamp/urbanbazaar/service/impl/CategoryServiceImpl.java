package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.CategoryRequest;
import com.bootcamp.urbanbazaar.dto.response.*;
import com.bootcamp.urbanbazaar.entity.category.Category;
import com.bootcamp.urbanbazaar.entity.product.Product;
import com.bootcamp.urbanbazaar.entity.product.ProductVariation;
import com.bootcamp.urbanbazaar.enums.SortDirection;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.customException.ResourceNotFoundException;
import com.bootcamp.urbanbazaar.repository.category.CategoryMetadataFieldRepo;
import com.bootcamp.urbanbazaar.repository.category.CategoryMetadataFieldValuesRepo;
import com.bootcamp.urbanbazaar.repository.category.CategoryRepo;
import com.bootcamp.urbanbazaar.repository.product.ProductRepo;
import com.bootcamp.urbanbazaar.service.CategoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepo categoryRepo;
    private final CategoryMetadataFieldValuesRepo categoryMetadataFieldValuesRepo;
    private final ProductRepo productRepo;
    private final MessageSource messageSource;
    private final ObjectMapper objectMapper;

    Locale locale  = LocaleContextHolder.getLocale();

    @Override
    public CategoryResponse addNewCategory(CategoryRequest categoryRequest) {
        Long parentCategoryId = categoryRequest.getParentCategoryId();
        String newCategoryName = categoryRequest.getName();
        log.info("Received request to add new category: '{}'", newCategoryName);

        /**
         *    Validation-1 : Category name should be unique
         *             - root level
         *             - breadth/depth level
         */

        if (parentCategoryId == null) {
            // Optional parent category id is not provided : It's a parent category
            if (categoryRepo.existsByNameAndParentCategory(newCategoryName, null)) {
                throw new InvalidResourceException(messageSource.getMessage("error.category.exists", null, locale));
            }
            // add new root category
            Category newCategory = new Category();
            newCategory.setName(newCategoryName.toLowerCase());
            newCategory.setParentCategory(null);
            Category savedNewCategory = categoryRepo.save(newCategory);
            log.info("Created new root category with id {}", savedNewCategory.getId());
            return CategoryResponse.builder()
                .id(savedNewCategory.getId())
                .name(savedNewCategory.getName())
                .parentCategoryId(null)
                .build();
        }

        // Optional parent category id is provided : It's a child category
        Category parentCategory = categoryRepo.findById(parentCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.category.parent.notfound", null, locale)));

        // breadth check
        if (categoryRepo.existsByNameAndParentCategory(newCategoryName, parentCategory)) {
            throw new InvalidResourceException(messageSource.getMessage("error.category.exists", null, locale));
        }

        // depth check
        Category currentParent = parentCategory;
        while (currentParent != null) {
            if (currentParent.getName().equalsIgnoreCase(newCategoryName)) {
                throw new InvalidResourceException(messageSource.getMessage("error.category.exists", null, locale));
            }
            currentParent = currentParent.getParentCategory();
        }


        /**
         *
         *    Validation-2 : Parent Category ID is passed,
         *                  should not be associated with any existing (non-deleted) product
         */

        if (productRepo.existsByCategory(parentCategory)) {
            throw new InvalidResourceException(messageSource.getMessage("error.category.parent.hasproducts", null, locale));
        }

        // add new category
        Category newCategory = new Category();
        newCategory.setName(categoryRequest.getName());
        newCategory.setParentCategory(parentCategory);

        Category savedNewCategory = categoryRepo.save(newCategory);

        log.info("Created new child category '{}' under parent id {}", newCategoryName, parentCategoryId);

        return CategoryResponse.builder()
            .id(savedNewCategory.getId())
            .name(savedNewCategory.getName())
            .parentCategoryId(savedNewCategory.getParentCategory().getId())
            .build();
    }


    @Override
    public CategoryChainResponse getCategoryById(Long categoryId) {
        log.info("Fetching category chain for categoryId: {}", categoryId);
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.category.notfound", null, locale)));

        // collect for parent categories
        List<CategoryResponse> getAllParentCategories = new ArrayList<>();
        Category currentParent = category.getParentCategory();
        while (currentParent != null) {
            getAllParentCategories.add(CategoryResponse.builder()
                .id(currentParent.getId())
                .name(currentParent.getName())
                .parentCategoryId(currentParent.getParentCategory() != null
                        ? currentParent.getParentCategory().getId() : null)
                .build());
            currentParent = currentParent.getParentCategory();
        }

        Collections.reverse(getAllParentCategories); // for top-down order

        // collect all children categories
        List<CategoryResponse> getAllChildrenCategories = new ArrayList<>();
        categoryRepo.findByParentCategory(category)
            .forEach(e -> getAllChildrenCategories.add(
                CategoryResponse.builder()
                    .id(e.getId())
                    .name(e.getName())
                    .parentCategoryId(e.getParentCategory() != null ? e.getParentCategory().getId() : null)
                    .build())
            );

        // collect all meta field values
        List<MetadataFieldResponse> getAllMetadataFieldValues = new ArrayList<>();
        categoryMetadataFieldValuesRepo.findByCategory(category).forEach(
            e -> getAllMetadataFieldValues.add(
                MetadataFieldResponse
                    .builder()
                    .id(e.getId())
                    .metadataFieldId(e.getCategoryMetadataField().getId())
                    .metaFieldValue(e.getFieldValues())
                    .build()
            )
        );

        return CategoryChainResponse.builder()
            .id(category.getId())
            .name(category.getName())
            .parentCategory(getAllParentCategories)
            .childCategory(getAllChildrenCategories)
            .metadataFieldValues(getAllMetadataFieldValues)
            .build();

    }

    @Override
    public List<CategoryChainResponse> getAllCategories(Integer pageNo, Integer pageSize, String sortBy, String order, String query) {
        log.info("Fetching categories: pageNo={}, pageSize={}, sortBy={}, order={}, query={}", pageNo, pageSize, sortBy, order, query);

        Sort sort = order.equalsIgnoreCase(SortDirection.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        List<CategoryChainResponse> categoryChainResponseList = new ArrayList<>();
        Page<Category> pageRequest;
        if (query == null || query.isBlank()) {
            log.debug("No query provided. Fetching all categories.");
            pageRequest = categoryRepo.findAll(pageable);

        } else {
            log.debug("Query provided: '{}'. Fetching categories with name starting with query.", query);
            pageRequest = categoryRepo.findAllByNameStartingWith(query, pageable);
        }

        for (Category category : pageRequest) {
            Long currentCategoryId = category.getId();
            categoryChainResponseList.add(getCategoryById(currentCategoryId));
        }
        return categoryChainResponseList;

    }

    @Override
    public CategoryResponse updateCategory(CategoryRequest categoryRequest) {
        log.info("Updating category with ID: {}", categoryRequest.getId());

        Category category = categoryRepo.findById(categoryRequest.getId())
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.category.notfound", null, locale)));

        // check for parent categories
        Category currentParent = category.getParentCategory();
        while (currentParent != null) {
            if (currentParent.getName().equals(categoryRequest.getName()))
                throw new InvalidResourceException(messageSource.getMessage("error.category.duplicate", null, locale));
            currentParent = currentParent.getParentCategory();
        }

        // check all sibling categories
        List<Category> siblingCategories = categoryRepo.findByParentCategory(category.getParentCategory());
        for (Category currentCategory : siblingCategories) {
            if (currentCategory.getName().equals(categoryRequest.getName()))
                throw new InvalidResourceException(messageSource.getMessage("error.category.duplicate", null, locale));
        }

        // check for all children --> BFS
        Queue<Category> categoryQueue = new LinkedList<>();
        categoryQueue.offer(category);
        if (category.getName().equals(categoryRequest.getName()))
            throw new InvalidResourceException(messageSource.getMessage("error.category.duplicate", null, locale));
        while (!categoryQueue.isEmpty()) {
            Category currentCategory = categoryQueue.poll();
            List<Category> currentCategorySiblings = categoryRepo.findByParentCategory(currentCategory);
            for (Category currentSiblingCategory : currentCategorySiblings) {
                if (currentSiblingCategory.getName().equals(categoryRequest.getName()))
                    throw new InvalidResourceException(messageSource.getMessage("error.category.duplicate", null, locale));
                categoryQueue.offer(currentSiblingCategory);
            }
        }

        // update the category
        category.setName(categoryRequest.getName());
        Category updatedCategory = categoryRepo.save(category);
        log.info("Category updated successfully: ID={}, Name={}", updatedCategory.getId(), updatedCategory.getName());

        return CategoryResponse.builder()
                .id(updatedCategory.getId())
                .name(updatedCategory.getName())
                .parentCategoryId(updatedCategory.getParentCategory().getId())
                .build();
    }

    @Override
    public List<LeafCategoryMetadataResponse> getAllCategoriesForSeller() {
        List<LeafCategoryMetadataResponse> response = new ArrayList<>();
        List<Category> listOfAllLeafCategories = getAllLeafCategories();

        for (Category currentLeafCategory : listOfAllLeafCategories) {

            // collect for parent categories
            List<CategoryResponse> getAllParentCategories = new ArrayList<>();
            Category currentParent = currentLeafCategory.getParentCategory();
            while (currentParent != null) {
                getAllParentCategories.add(CategoryResponse.builder()
                    .id(currentParent.getId())
                    .name(currentParent.getName())
                    .parentCategoryId(currentParent.getParentCategory() != null ? currentParent.getParentCategory().getId() : null)
                    .build());
                currentParent = currentParent.getParentCategory();
            }

            // collect all meta-field values for the category
            List<CategoryMetadataFieldValuesResponse> responseList = new ArrayList<>();
            categoryMetadataFieldValuesRepo.findByCategory(currentLeafCategory)
                .forEach(e -> {
                    responseList.add(CategoryMetadataFieldValuesResponse.builder()
                                .categoryId(e.getCategory().getId())
                            .metadataFieldResponseList(List.of(
                                MetadataFieldResponse.builder()
                                    .id(e.getId())
                                    .metadataFieldId(e.getCategoryMetadataField().getId())
                                    .metaFieldValue(e.getCategoryMetadataField().getName())
                                    .build()
                            ))
                        .build());
                    }
                );

            response.add(LeafCategoryMetadataResponse.builder()
                    .categoryId(currentLeafCategory.getId())
                    .categoryName(currentLeafCategory.getName())
                    .metadata(responseList)
                    .parentCategoryChain(getAllParentCategories)
                    .build());
        }

        return response;
    }

    @Override
    public List<CategoryResponse> getAllImmediateChildCategories(Long id) {

        Category category = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Category %s not found", id)));

        // Fetch immediate child categories (assuming this method exists)
        List<Category> list = categoryRepo.findByParentCategory(category);

        List<CategoryResponse> getAllParentCategoryList = new ArrayList<>();
        for (Category currCategory : list) {
            getAllParentCategoryList.add(
                CategoryResponse.builder()
                    .id(currCategory.getId())
                    .name(currCategory.getName())
                    .parentCategoryId(currCategory.getParentCategory().getId())
                    .build()
            );
        }
        return getAllParentCategoryList;

    }

    @Override
    public FilterCategoryResponse getFilteredCategory(Long categoryId) throws JsonProcessingException {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found having id : " + categoryId));


        // Why? because I'm showing similar products when user is seeing leaf category
        if(!categoryRepo.findByParentCategory(category).isEmpty()) {
            throw new InvalidResourceException("Category Id : " + categoryId + " is not a leaf category!");
        }

        List<Product> productList = productRepo.findAllByCategory(category);

        // 1. All metadata field along with possible values for that category
        Map<String, Set<String>> metaFieldValueMap = new HashMap<>();
        List<String> listOfAllMetaFields = categoryRepo.getAllFieldByCategoryId(categoryId);

        for (String field : listOfAllMetaFields) {
            metaFieldValueMap.put(field, new HashSet<>());
        }

        // 2. Brands list compiled from associated products of that node (or its child nodes)
        Set<String> listOfBrands = new HashSet<>();

        // 3. Minimum and Maximum price possible from lowest and highest valued product under that category
        BigDecimal maxPrice = BigDecimal.ZERO;
        BigDecimal minPrice = new BigDecimal(Integer.MAX_VALUE);

        for (Product product : productList) {
            listOfBrands.add(product.getBrand());
            Set<ProductVariation> allProductVariations = product.getProductVariations();
            for (ProductVariation productVariation : allProductVariations) {
                maxPrice = maxPrice.max(productVariation.getPrice());
                minPrice = minPrice.min(productVariation.getPrice());
                Map<String, List<String>> jsonMetaFieldMap = objectMapper.readValue(productVariation.getMetaData(), new TypeReference<>() {
                });
                for (Map.Entry<String, List<String>> map : jsonMetaFieldMap.entrySet()) {
                    String metaField = map.getKey();
                    List<String> metaFieldValue = map.getValue();

                    Set<String> existingValues = metaFieldValueMap.get(metaField);
                    existingValues.addAll(metaFieldValue);

                    metaFieldValueMap.put(metaField, existingValues);
                }
            }
        }
        return FilterCategoryResponse.builder()
                .brandList(listOfBrands)
                .metaFieldDetails(metaFieldValueMap)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .build();
    }

    @Override
    public List<CategoryResponse> getAllParentCategories() {
        List<CategoryResponse> getAllParentCategoryList = new ArrayList<>();
        List<Category> list = categoryRepo.findByParentCategory(null);
        for (Category category : list) {
            getAllParentCategoryList.add(
                CategoryResponse.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .build()
            );
        }
        return getAllParentCategoryList;
    }

    private List<Category> getAllLeafCategories() {
        List<Category> listOfAllLeafCategories = new ArrayList<>();
        // List all the parent categories
        List<Category> listOfAllParentCategories = categoryRepo.findByParentCategory(null);

        // get the leaf node for each parent category
        for (Category currentParentCategory : listOfAllParentCategories) {

            // DFS to find the leaf categories
            Deque<Category> categoryStack = new ArrayDeque<>();
            categoryStack.offer(currentParentCategory);
            while (!categoryStack.isEmpty()) {
                Category currentCategory = categoryStack.poll();
                List<Category> listOfAllChildCategory = categoryRepo.findByParentCategory(currentCategory);
                if (listOfAllChildCategory.isEmpty()) {
                    // it's a child category
                    listOfAllLeafCategories.add(currentCategory);
                }
                categoryStack.addAll(listOfAllChildCategory);
            }
        }
        return listOfAllLeafCategories;
    }

}
