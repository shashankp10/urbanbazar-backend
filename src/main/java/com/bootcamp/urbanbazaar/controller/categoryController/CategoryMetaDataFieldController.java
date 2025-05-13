package com.bootcamp.urbanbazaar.controller.categoryController;

import com.bootcamp.urbanbazaar.dto.request.CategoryMetadataFieldRequest;
import com.bootcamp.urbanbazaar.dto.response.CategoryMetadataFieldResponse;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.service.CategoryMetaDataFieldService;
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
@RequestMapping("/api/metadata")
@RequiredArgsConstructor
@Slf4j
public class CategoryMetaDataFieldController {

    private final CategoryMetaDataFieldService metaDataFieldService;
    private final MessageSource messageSource;

    Locale locale = LocaleContextHolder.getLocale();

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> addMetadataField(@Valid @RequestBody CategoryMetadataFieldRequest metadataFieldRequest) {
        log.info("Received request to add metadata field: {}", metadataFieldRequest);
        ApiResponse response = ApiResponse.builder()
                .message(messageSource.getMessage("message.category.metadata.field.success", null, locale))
                .status(HttpStatus.OK.value())
                .data(metaDataFieldService.addMetadataField(metadataFieldRequest))
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllMetadataField(@Valid @RequestParam(defaultValue = "0", required = false)
                                                           @Min(value = 0, message = "{error.page.number.min}")
                                                           @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                           @RequestParam(defaultValue = "10", required = false)
                                                           @Min(value = 1, message = "{error.page.size.min}")
                                                           @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                           @RequestParam(defaultValue = "id", required = false) String sortBy,
                                                           @RequestParam(defaultValue = "asc", required = false) String order,
                                                           @RequestParam(required = false) String query) {
        log.info("Received request to get all metadata fields: pageNo={}, pageSize={}, sortBy={}, order={}, query={}",
                pageNo, pageSize, sortBy, order, query);

        if (!order.equalsIgnoreCase("asc") && !order.equals("desc")) {
            log.warn("Invalid sort order: {}", order);
            throw new IllegalArgumentException(messageSource.getMessage("message.invalid.parameter", null, locale));
        }

        List<CategoryMetadataFieldResponse> data = metaDataFieldService.getAllMetadataField(pageNo, pageSize, sortBy, order, query);

        log.info("Fetched {} metadata fields", data.size());

        ApiResponse response = ApiResponse.builder()
                .message(messageSource.getMessage("message.category.metadata.field.all", null, locale))
                .status(HttpStatus.OK.value())
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }
}
