package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.CategoryMetadataFieldRequest;
import com.bootcamp.urbanbazaar.dto.response.CategoryMetadataFieldResponse;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataField;
import com.bootcamp.urbanbazaar.enums.SortDirection;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.repository.category.CategoryMetadataFieldRepo;
import com.bootcamp.urbanbazaar.service.CategoryMetaDataFieldService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryMetaDataFieldServiceImpl implements CategoryMetaDataFieldService {

    private final CategoryMetadataFieldRepo categoryMetadataFieldRepo;
    private final MessageSource messageSource;

    Locale locale  = LocaleContextHolder.getLocale();

    @Override
    public CategoryMetadataFieldResponse addMetadataField(CategoryMetadataFieldRequest metadataFieldRequest) {
        log.info("Checking if metadata field '{}' already exists", metadataFieldRequest.getMetadataFieldName());

        if(metadataFieldRequest.getMetadataFieldName().trim().isBlank())
            throw new InvalidResourceException("Meta field cannot be empty!");

        boolean doesMetadatafieldExists = categoryMetadataFieldRepo.existsByName(metadataFieldRequest.getMetadataFieldName().trim());
        if (doesMetadatafieldExists) {
            String errorMsg = messageSource.getMessage(
                    "error.metadata.field.duplicate", new Object[]{metadataFieldRequest.getMetadataFieldName()}, locale);
            log.warn("Metadata field creation failed: {}", errorMsg);
            throw new InvalidResourceException(errorMsg);
        }
        log.info("Creating new metadata field: {}", metadataFieldRequest.getMetadataFieldName());

        CategoryMetadataField categoryMetadataField = new CategoryMetadataField();
        categoryMetadataField.setName(metadataFieldRequest.getMetadataFieldName());
        CategoryMetadataField savedMetaField =  categoryMetadataFieldRepo.save(categoryMetadataField);

        log.info("New metadata field added successfully, id: {}, name: {}", savedMetaField.getId(), savedMetaField.getName());

        return CategoryMetadataFieldResponse.builder()
            .id(savedMetaField.getId())
            .name(savedMetaField.getName())
            .build();
    }

    @Override
    public List<CategoryMetadataFieldResponse> getAllMetadataField(Integer pageNo, Integer pageSize,
                                                                    String sortBy, String order, String query) {
        log.info("Fetching metadata fields: pageNo={}, pageSize={}, sortBy={}, order={}, query='{}'",
                pageNo, pageSize, sortBy, order, query);
        Pageable pageable = PageRequest.of(pageNo, pageSize,
                order.equalsIgnoreCase(SortDirection.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending());

        List<CategoryMetadataFieldResponse> responseList = new ArrayList<>();
        if(query==null || query.isBlank()) {
            log.info("No query provided, fetching all metadata fields");
            Page<CategoryMetadataField> pageRequest = categoryMetadataFieldRepo.findAll(pageable);
             pageRequest.forEach(e ->
                 responseList.add(CategoryMetadataFieldResponse.builder()
                     .id(e.getId())
                     .name(e.getName())
                     .build())
             );
        } else {
            log.info("Query provided, fetching metadata fields containing '{}'", query);
            Page<CategoryMetadataField> pageRequest = categoryMetadataFieldRepo.findAllByNameStartingWith(query, pageable);
            pageRequest.stream()
                .filter(e -> e.getName().contains(query))
                .forEach(e ->
                    responseList.add(CategoryMetadataFieldResponse.builder()
                        .id(e.getId())
                        .name(e.getName())
                        .build())
                );
        }
        log.info("Fetched {} metadata fields", responseList.size());
        return responseList;
    }
}
