package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.CategoryMetadataFieldValuesRequest;
import com.bootcamp.urbanbazaar.dto.request.MetadataFieldRequest;
import com.bootcamp.urbanbazaar.dto.response.CategoryMetadataFieldValuesResponse;
import com.bootcamp.urbanbazaar.dto.response.MetadataFieldResponse;
import com.bootcamp.urbanbazaar.entity.category.Category;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataField;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValues;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValuesId;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.customException.ResourceNotFoundException;
import com.bootcamp.urbanbazaar.repository.category.CategoryMetadataFieldRepo;
import com.bootcamp.urbanbazaar.repository.category.CategoryMetadataFieldValuesRepo;
import com.bootcamp.urbanbazaar.repository.category.CategoryRepo;
import com.bootcamp.urbanbazaar.service.CategoryMetaDataFieldValuesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryMetaDataFieldValuesServiceImpl implements CategoryMetaDataFieldValuesService {

    private final CategoryMetadataFieldValuesRepo categoryMetadataFieldValuesRepo;
    private final CategoryMetadataFieldRepo categoryMetadataFieldRepo;
    private final CategoryRepo categoryRepo;
    private final MessageSource messageSource;

    Locale locale  = LocaleContextHolder.getLocale();


    @Override
    @Transactional
    public CategoryMetadataFieldValuesResponse addNewCategoryFieldValue(CategoryMetadataFieldValuesRequest categoryMetadataFieldValuesRequest) {
        Long categoryId = categoryMetadataFieldValuesRequest.getCategoryId();
        log.info("Request received to add metadata field values for categoryId: {}", categoryId);

        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.category.notfound", null, locale)));


        if (!categoryRepo.findByParentCategory(category).isEmpty()) {
            log.warn("Category {} is not a leaf node", categoryId);
            throw new InvalidResourceException(messageSource.getMessage("error.category.notleaf", null, locale));
        }

        List<MetadataFieldResponse> responseList = new ArrayList<>();

        for (MetadataFieldRequest fieldReq : categoryMetadataFieldValuesRequest.getMetadataFieldValues()) {
            // Get metadata‐field
            Long metadataFieldId = fieldReq.getMetadataFieldId();
            log.info("Processing metadataFieldId: {}", metadataFieldId);

            CategoryMetadataField metaField = categoryMetadataFieldRepo.findById(metadataFieldId)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.metadatafield.notfound", new Object[]{metadataFieldId}, locale)));

            if (fieldReq.getMetadataFieldValue() == null || fieldReq.getMetadataFieldValue().isEmpty()) {
                throw new InvalidResourceException(messageSource.getMessage("error.metadatafield.novalues", new Object[]{metadataFieldId}, locale));
            }

            // Check for duplicate input values
            LinkedHashSet<String> uniqueValues = new LinkedHashSet<>();  // to preserve order
            for (String raw : fieldReq.getMetadataFieldValue()) {
                String norm = raw.trim().toLowerCase();
                if (!uniqueValues.add(norm)) {
                    throw new InvalidResourceException(messageSource.getMessage("error.metadatafield.duplicate", new Object[]{raw, metadataFieldId}, locale));
                }
            }

            String fieldValues = String.join(",", uniqueValues);

            // This is to ensure that I'm not overwriting an existing leaf‐category/value combination
            CategoryMetadataFieldValuesId id = new CategoryMetadataFieldValuesId(categoryId, metaField.getId());
            categoryMetadataFieldValuesRepo.findById(id)
                .ifPresent(existing -> {
                    throw new InvalidResourceException(messageSource.getMessage("error.metadatafield.combination.exists",
                                new Object[]{categoryId, metadataFieldId}, locale));
                });

            CategoryMetadataFieldValues entity = new CategoryMetadataFieldValues();
            entity.setId(id);
            entity.setCategory(category);
            entity.setCategoryMetadataField(metaField);
            entity.setFieldValues(fieldValues);

            CategoryMetadataFieldValues saved =
                    categoryMetadataFieldValuesRepo.save(entity);
            log.info("Saved metadataFieldId: {} with values: {}", metadataFieldId, fieldValues);

            responseList.add(MetadataFieldResponse.builder()
                    .id(saved.getId())
                    .metadataFieldId(saved.getCategoryMetadataField().getId())
                    .metaFieldValue(saved.getFieldValues())
                    .build());
        }

        log.info("Successfully added metadata values for categoryId: {}", categoryId);

        return CategoryMetadataFieldValuesResponse.builder()
                .categoryId(categoryId)
                .metadataFieldResponseList(responseList)
                .build();
    }

    @Override
    @Transactional
    public CategoryMetadataFieldValuesResponse updateCategoryFieldValue(CategoryMetadataFieldValuesRequest categoryMetadataFieldValuesRequest) {
        Long categoryId = categoryMetadataFieldValuesRequest.getCategoryId();
        log.info("Received request to update metadata field values for categoryId: {}", categoryId);

        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.category.notfound", null, locale)));

        if (!categoryRepo.findByParentCategory(category).isEmpty()) {
            log.warn("Category {} is not a leaf node", categoryId);
            throw new InvalidResourceException(messageSource.getMessage("error.category.notleaf", null, locale));
        }

        List<MetadataFieldResponse> responseList = new ArrayList<>();

        for (MetadataFieldRequest fieldReq : categoryMetadataFieldValuesRequest.getMetadataFieldValues()) {
            // Validate field ID
            Long metadataFieldId = fieldReq.getMetadataFieldId();
            log.info("Updating metadataFieldId: {}", metadataFieldId);

            CategoryMetadataField metaField = categoryMetadataFieldRepo.findById(metadataFieldId)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.metadatafield.notfound", new Object[]{metadataFieldId}, locale)));

            if (fieldReq.getMetadataFieldValue() == null || fieldReq.getMetadataFieldValue().isEmpty()) {
                throw new InvalidResourceException(messageSource.getMessage("error.metadatafield.novalues", new Object[]{metadataFieldId}, locale));
            }

            // Retrieve existing association
            CategoryMetadataFieldValuesId id = new CategoryMetadataFieldValuesId(categoryId, metaField.getId());

            CategoryMetadataFieldValues existing = categoryMetadataFieldValuesRepo.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("error.metadatafield.combination.notfound", new Object[]{categoryId, metadataFieldId}, locale)));

            // Merge and ensure uniqueness
            LinkedHashSet<String> existingValues = new LinkedHashSet<>();
            if (existing.getFieldValues() != null && !existing.getFieldValues().isEmpty()) {
                for (String val : existing.getFieldValues().split(",")) {
                    existingValues.add(val.trim().toLowerCase());
                }
            }

            for (String newVal : fieldReq.getMetadataFieldValue()) {
                String norm = newVal.trim().toLowerCase();
                if (!existingValues.add(norm)) {
                    throw new InvalidResourceException(messageSource.getMessage("error.metadatafield.duplicate", new Object[]{newVal, metadataFieldId}, locale));
                }
            }

            String updatedFieldValues = String.join(",", existingValues);
            existing.setFieldValues(updatedFieldValues);

            CategoryMetadataFieldValues saved = categoryMetadataFieldValuesRepo.save(existing);

            log.info("Updated metadataFieldId: {} with new values: {}", metadataFieldId, updatedFieldValues);

            responseList.add(MetadataFieldResponse.builder()
                .id(saved.getId())
                .metadataFieldId(saved.getCategoryMetadataField().getId())
                .metaFieldValue(saved.getFieldValues())
                .build());
        }

        log.info("Successfully updated metadata values for categoryId: {}", categoryId);

        return CategoryMetadataFieldValuesResponse.builder()
            .categoryId(categoryId)
            .metadataFieldResponseList(responseList)
            .build();
    }

}

