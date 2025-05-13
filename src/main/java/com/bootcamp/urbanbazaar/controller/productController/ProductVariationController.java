package com.bootcamp.urbanbazaar.controller.productController;

import com.bootcamp.urbanbazaar.dto.request.ProductVariationRequest;
import com.bootcamp.urbanbazaar.dto.request.ProductVariationUpdationRequest;
import com.bootcamp.urbanbazaar.dto.response.ProductVariationAllResponse;
import com.bootcamp.urbanbazaar.dto.response.ProductVariationResponse;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.service.ProductVariationService;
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
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/product-variation")
@RequiredArgsConstructor
@Slf4j
public class ProductVariationController {

    private final ProductVariationService productVariationService;
    private final MessageSource messageSource;

    Locale locale = LocaleContextHolder.getLocale();

    /**
     * SELLER
     */

    @PostMapping("/add")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> addProductVariation(@Valid  @RequestParam("productId") Long productId,
                                                           @RequestParam("price") BigDecimal price,
                                                           @RequestParam("quantity") Long quantity,
                                                           @RequestParam("categoryMetadataField") String categoryMetadataFieldJson,
                                                           @RequestParam(value = "baseImage", required = false) MultipartFile baseImage,
                                                           @RequestParam(value = "secondaryImages", required = false) List<MultipartFile> secondaryImages) throws JsonProcessingException {
        log.info("Seller is adding a product variation: productId={}, price={}, quantity={}", productId, price, quantity);
        if(baseImage==null || baseImage.isEmpty())
            throw new InvalidResourceException("Base Image cannot be empty!");
        if (!isImageFile(baseImage)) {
            throw new IllegalArgumentException(messageSource.getMessage("error.image.invalid.format", null, locale));
        }
        ProductVariationRequest productVariationRequest = ProductVariationRequest.builder()
                .productId(productId)
                .price(price)
                .quantity(quantity)
                .categoryMetadataField(categoryMetadataFieldJson)
                .baseImage(baseImage)
                .secondaryImages(secondaryImages)
                .build();

        ProductVariationResponse data = productVariationService.addNewProductVariation(productVariationRequest);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.product.variation.added", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productVariationId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> getProductVariationById(@PathVariable Long productVariationId) throws JsonProcessingException {
        log.info("Fetching product variation by id: {}", productVariationId);
        ProductVariationResponse data = productVariationService.getProductVariationById(productVariationId);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.product.variation.details", new Object[]{productVariationId}, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all/{productId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> getAllProductVariation(@PathVariable Long productId, @Valid
                                                              @RequestParam(defaultValue = "0", required = false)
                                                              @Min(value = 0, message = "{error.page.number.min}")
                                                              @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                              @RequestParam(defaultValue = "10", required = false)
                                                              @Min(value = 1, message = "{error.page.size.min}")
                                                              @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                              @RequestParam(defaultValue = "id", required = false) String sortBy,
                                                              @RequestParam(defaultValue = "asc", required = false) String order,
                                                              @RequestParam(required = false) String query) throws JsonProcessingException {
        log.info("Fetching all product variations for productId={}, page={}, size={}, sortBy={}, order={}", productId, pageNo, pageSize, sortBy, order);

        ProductVariationAllResponse data = productVariationService.getAllProductVariation(productId, pageNo, pageSize, sortBy, order, query);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.product.variation.list", new Object[]{productId}, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }


    @PutMapping("/{productVariationId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse> updateProductVariation(@PathVariable Long productVariationId,
                                                              @RequestParam(value = "price", required = false) BigDecimal price,
                                                              @RequestParam(value = "quantity", required = false) Long quantity,
                                                              @RequestParam(value = "categoryMetadataField", required = false) String categoryMetadataFieldJson,
                                                              @RequestParam(value = "baseImage", required = false) MultipartFile baseImage,
                                                              @RequestParam(value = "secondaryImages", required = false) List<MultipartFile> secondaryImages) throws JsonProcessingException {

        log.info("Updating product variation with id: {}", productVariationId);

        if (baseImage != null && !baseImage.isEmpty() && !isImageFile(baseImage)) {
            throw new IllegalArgumentException(messageSource.getMessage("error.image.invalid.format", null, locale));
        }

        ProductVariationUpdationRequest productVariationRequest = ProductVariationUpdationRequest.builder()
                .price(price)
                .quantity(quantity)
                .categoryMetadataField(categoryMetadataFieldJson)
                .baseImage(baseImage)
                .secondaryImages(secondaryImages)
                .build();

        ProductVariationResponse data = productVariationService.updateProductVariation(productVariationId, productVariationRequest);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.product.variation.updated", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && (
                contentType.equals("image/png") ||
                        contentType.equals("image/jpg") ||
                        contentType.equals("image/jpeg") ||
                        contentType.equals("image/gif")
        );
    }

}
