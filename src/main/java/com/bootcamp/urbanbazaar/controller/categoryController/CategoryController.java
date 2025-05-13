package com.bootcamp.urbanbazaar.controller.categoryController;

import com.bootcamp.urbanbazaar.dto.request.CategoryRequest;
import com.bootcamp.urbanbazaar.dto.response.CategoryChainResponse;
import com.bootcamp.urbanbazaar.dto.response.CategoryResponse;
import com.bootcamp.urbanbazaar.dto.response.FilterCategoryResponse;
import com.bootcamp.urbanbazaar.dto.response.LeafCategoryMetadataResponse;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.service.CategoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
@Slf4j
public class CategoryController {

    private final CategoryService categoryService;
    private final MessageSource messageSource;

    Locale locale = LocaleContextHolder.getLocale();

    /**
     * ADMIN
     */

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> addNewCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
        log.info("Received request to add new category: {}", categoryRequest);
        CategoryResponse data = categoryService.addNewCategory(categoryRequest);
        log.info("Category successfully added with ID: {}", data.getId());
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.category.add.success", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getCategoryById(@PathVariable Long categoryId) {
        log.info("Fetching details for category with ID: {}", categoryId);
        CategoryChainResponse data = categoryService.getCategoryById(categoryId);
        log.info("Successfully fetched category details for ID: {}", categoryId);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.category.details", new Object[]{categoryId}, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllCategoriesAdmin(@Valid @RequestParam(defaultValue = "0", required = false)
                                                             @Min(value = 0, message = "{error.page.number.min}")
                                                             @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                             @RequestParam(defaultValue = "10", required = false)
                                                             @Min(value = 1, message = "{error.page.size.min}")
                                                             @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                             @RequestParam(defaultValue = "id", required = false) String sortBy,
                                                             @RequestParam(defaultValue = "asc", required = false) String order,
                                                             @RequestParam(required = false) String query) {

        log.info("Admin request to get all categories: pageNo={}, pageSize={}, sortBy={}, order={}, query={}",
                pageNo, pageSize, sortBy, order, query);

        if (!order.equalsIgnoreCase("asc") && !order.equals("desc")) {
            log.warn("Invalid sort order received: {}", order);
            throw new IllegalArgumentException(messageSource.getMessage("message.invalid.parameter", null, locale));
        }

        List<CategoryChainResponse> data = categoryService.getAllCategories(pageNo, pageSize, sortBy, order, query);

        log.info("Successfully fetched {} categories for admin", data.size());

        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.category.list.all", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
        log.info("Admin request to update category: {}", categoryRequest);

        CategoryResponse data = categoryService.updateCategory(categoryRequest);

        log.info("Successfully updated category with ID: {}", data.getId());

        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.category.add.success", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * SELLER API
     */

    @GetMapping("seller/all")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> getAllCategoriesSeller() {
        log.info("Seller request to fetch all leaf categories");

        List<LeafCategoryMetadataResponse> data = categoryService.getAllCategoriesForSeller();

        log.info("Successfully fetched {} categories for seller", data.size());
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.categories.fetched.successfully", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * CUSTOMER APIs
     */

    @GetMapping("customer/all")
    @PreAuthorize(("hasRole('CUSTOMER')"))
    public ResponseEntity<ApiResponse> getAllCategoriesCustomer(@Valid @RequestParam(required = false) Long categoryId) {
        if (categoryId == null) {
            log.info("Customer request to fetch all parent categories");

            List<CategoryResponse> data = categoryService.getAllParentCategories();

            log.info("Fetched {} parent categories", data.size());

            ApiResponse response = ApiResponse.builder()
                    .status(HttpStatus.OK.value())
                    .message(messageSource.getMessage("message.category.list.leaf", null, locale))
                    .data(data)
                    .build();
            return ResponseEntity.ok(response);
        } else {
            log.info("Customer request to fetch child categories of categoryId: {}", categoryId);

            List<CategoryResponse> data = categoryService.getAllImmediateChildCategories(categoryId);

            log.info("Fetched {} child categories for parent ID: {}", data.size(), categoryId);

            ApiResponse response = ApiResponse.builder()
                    .status(HttpStatus.OK.value())
                    .message(messageSource.getMessage("message.category.list.child", new Object[]{categoryId}, locale))
                    .data(data)
                    .build();
            return ResponseEntity.ok(response);
        }

    }

    @GetMapping("customer/filter/{categoryId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse> filteringDetailsOfCategory(@Valid @PathVariable Long categoryId) throws JsonProcessingException {
        log.info("Customer requested filtering details for categoryId: {}", categoryId);
        FilterCategoryResponse data = categoryService.getFilteredCategory(categoryId);
        String message = messageSource.getMessage("message.category.filter.details", new Object[]{categoryId}, locale);

        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

}
