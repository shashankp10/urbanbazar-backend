package com.bootcamp.urbanbazaar.controller.productController;

import com.bootcamp.urbanbazaar.dto.request.ProductRequest;
import com.bootcamp.urbanbazaar.dto.request.ProductUpdateRequest;
import com.bootcamp.urbanbazaar.dto.response.CustomerProductResponse;
import com.bootcamp.urbanbazaar.dto.response.ProductResponse;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.exception.entity.SuccessResponse;
import com.bootcamp.urbanbazaar.service.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
@RequestMapping("/api/product")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;
    private final MessageSource messageSource;

    Locale locale = LocaleContextHolder.getLocale();

    /**
     * SELLER
     */

    @PostMapping("/add")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> addProduct(@Valid @RequestBody ProductRequest productRequest) {
        log.info("Received request to add product: {}", productRequest);
        ProductResponse data = productService.addNewProduct(productRequest);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("product.add.success", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }


    @GetMapping("/{productId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> getProductVariationById(@PathVariable Long productId) {
        log.info("Fetching product with ID: {}", productId);
        ProductResponse data = productService.getProductById(productId);
        String message = messageSource.getMessage("product.fetch.by.id", new Object[]{productId}, locale);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> getAllProductVariation(@Valid @RequestParam(defaultValue = "0", required = false)
                                                              @Min(value = 0, message = "{error.page.number.min}")
                                                              @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                              @RequestParam(defaultValue = "10", required = false)
                                                              @Min(value = 1, message = "{error.page.size.min}")
                                                              @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                              @RequestParam(defaultValue = "id", required = false) String sortBy,
                                                              @RequestParam(defaultValue = "asc", required = false) String order,
                                                              @RequestParam(required = false) String query) {
        log.info("Getting all products for page: {}, size: {}, sort: {}, order: {}, query: {}", pageNo, pageSize, sortBy, order, query);
        List<ProductResponse> data = productService.getAllProduct(pageNo, pageSize, sortBy, order, query);
        String message = messageSource.getMessage("product.fetch.all", null, locale);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<SuccessResponse> deleteProductById(@PathVariable Long productId) {
        log.info("Deleting product with ID: {}", productId);
        productService.deleteProductById(productId);
        SuccessResponse response = SuccessResponse.builder()
                .message(messageSource.getMessage("product.delete.success", new Object[]{productId}, locale))
                .status(HttpStatus.OK.value())
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> updateProduct(@PathVariable Long productId, @Valid @RequestBody ProductUpdateRequest productRequest) {
        log.info("Updating product with ID: {}", productId);
        ProductResponse data = productService.updateProduct(productId, productRequest);
        String message = messageSource.getMessage("product.update.success", null, locale);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * CUSTOMER
     */


    @GetMapping("/customer/product/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse> getProductVariationByIdForCustomer(@PathVariable Long productId) throws JsonProcessingException {
        log.info("Fetching product for customer with ID: {}", productId);
        CustomerProductResponse data = productService.getProductByIdForCustomer(productId);
        String message = messageSource.getMessage("customer.product.fetch", new Object[]{productId}, locale);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/category/{categoryId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse> getAllProductByProductIdForCustomer(@Valid @RequestParam(defaultValue = "0", required = false)
                                                                           @Min(value = 0, message = "{error.page.number.min}")
                                                                           @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                                           @RequestParam(defaultValue = "10", required = false)
                                                                           @Min(value = 1, message = "{error.page.size.min}")
                                                                           @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                                           @RequestParam(defaultValue = "id", required = false) String sortBy,
                                                                           @RequestParam(defaultValue = "asc", required = false) String order,
                                                                           @RequestParam(required = false) String query,
                                                                           @PathVariable Long categoryId) throws JsonProcessingException {
        log.info("Fetching customer products for category ID: {}, page: {}, size: {}", categoryId, pageNo, pageSize);
        List<List<CustomerProductResponse>> data = productService.getAllProductByCategoryId(pageNo, pageSize, sortBy, order, query, categoryId);
        String message = messageSource.getMessage("customer.category.fetch", new Object[]{categoryId}, locale);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/similar/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse> getSimilarProduct(@Valid @RequestParam(defaultValue = "0", required = false)
                                                         @Min(value = 0, message = "{error.page.number.min}")
                                                         @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                         @RequestParam(defaultValue = "10", required = false)
                                                         @Min(value = 1, message = "{error.page.size.min}")
                                                         @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                         @RequestParam(defaultValue = "id", required = false) String sortBy,
                                                         @RequestParam(defaultValue = "asc", required = false) String order,
                                                         @RequestParam(required = false) String query,
                                                         @PathVariable Long productId) throws JsonProcessingException {
        log.info("Fetching similar products for product ID: {}", productId);
        List<ProductResponse> data = productService.getSimilarProduct(pageNo, pageSize, sortBy, order, /*query*/ productId);
        String message = messageSource.getMessage("customer.similar.fetch", new Object[]{productId}, locale);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * ADMIN
     */

    @GetMapping("/admin/product/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getProductVariationByIdForAdmin(@PathVariable Long productId) throws JsonProcessingException {
        log.info("Admin is requesting product details for ID: {}", productId);
        CustomerProductResponse data = productService.getProductByIdForAdmin(productId);
        String message = messageSource.getMessage("admin.product.fetch", new Object[]{productId}, locale);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllProducts(@Valid @RequestParam(defaultValue = "0", required = false)
                                                      @Min(value = 0, message = "{error.page.number.min}")
                                                      @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                      @RequestParam(defaultValue = "10", required = false)
                                                      @Min(value = 1, message = "{error.page.size.min}")
                                                      @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                      @RequestParam(defaultValue = "id", required = false) String sortBy,
                                                      @RequestParam(defaultValue = "asc", required = false) String order,
                                                      @RequestParam(required = false) String query) throws JsonProcessingException {
        log.info("Admin fetching all products: page={}, size={}, sortBy={}, order={}, query={}", pageNo, pageSize, sortBy, order, query);
        List<CustomerProductResponse> data = productService.getAllProducts(pageNo, pageSize, sortBy, order, query);
        String message = messageSource.getMessage("admin.products.fetch.all", null, locale);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> updateProductActivationStatus(@PathVariable @NotNull(message = "Product Id cannot be null") Long id,
                                                                         @RequestParam(required = false) String active) {
        log.info("Admin updating activation status for product ID: {}, active={}", id, active);
        String serviceMessage = productService.updateProductActivationStatus(id, active);
        String message = messageSource.getMessage("admin.product.activation.update", new Object[]{id}, locale);
        SuccessResponse response = SuccessResponse.builder()
                .message(message + ": " + serviceMessage)
                .status(HttpStatus.OK.value())
                .build();
        return ResponseEntity.ok(response);
    }

}
