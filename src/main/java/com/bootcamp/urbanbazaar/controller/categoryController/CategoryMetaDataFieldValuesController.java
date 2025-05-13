package com.bootcamp.urbanbazaar.controller.categoryController;

import com.bootcamp.urbanbazaar.dto.request.CategoryMetadataFieldValuesRequest;
import com.bootcamp.urbanbazaar.dto.response.CategoryMetadataFieldValuesResponse;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.service.CategoryMetaDataFieldValuesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping("/api/metadata-value")
@RequiredArgsConstructor
@Slf4j
public class CategoryMetaDataFieldValuesController {

    private final CategoryMetaDataFieldValuesService categoryMetaDataFieldValuesService;
    private final MessageSource messageSource;

    Locale locale = LocaleContextHolder.getLocale();

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> addNewCategory(@Valid @RequestBody CategoryMetadataFieldValuesRequest categoryMetadataFieldValuesRequest) {
        log.info("Received request to add new category metadata field values: {}", categoryMetadataFieldValuesRequest);

        CategoryMetadataFieldValuesResponse data = categoryMetaDataFieldValuesService.addNewCategoryFieldValue(categoryMetadataFieldValuesRequest);

        log.info("Successfully added new metadata field values for categoryId: {}", categoryMetadataFieldValuesRequest.getCategoryId());

        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.category.metadata.field.value.add.success", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateCategory(@Valid @RequestBody CategoryMetadataFieldValuesRequest categoryMetadataFieldValuesRequest) {
        log.info("Received request to update metadata field values for categoryId: {}", categoryMetadataFieldValuesRequest.getCategoryId());

        CategoryMetadataFieldValuesResponse data = categoryMetaDataFieldValuesService.updateCategoryFieldValue(categoryMetadataFieldValuesRequest);

        log.info("Successfully updated metadata field values for categoryId: {}", categoryMetadataFieldValuesRequest.getCategoryId());
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.category.metadata.field.value.update.success", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }
}
