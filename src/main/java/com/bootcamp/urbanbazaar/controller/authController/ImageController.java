package com.bootcamp.urbanbazaar.controller.authController;

import com.bootcamp.urbanbazaar.exception.customException.ResourceNotFoundException;
import com.bootcamp.urbanbazaar.repository.product.ProductVariationRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@RestController
@RequestMapping("/api/images")
@Slf4j
@RequiredArgsConstructor
public class ImageController {

    @Value("${base.image.url}")
    private String IMAGE_BASE_PATH;

    private final ProductVariationRepo productVariationRepo;

    @GetMapping("/users/{imageName:.+}")
    public ResponseEntity<byte[]> getUserImage(@PathVariable String imageName) {
        log.info("User fetched the profile images {}", imageName);
        File imageFile = new File(IMAGE_BASE_PATH + "users" + File.separator + imageName);

        if (!imageFile.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        try {
            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());

            String mimeType = Files.probeContentType(imageFile.toPath());
            if (mimeType == null) {
                mimeType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(mimeType));
            return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);

        } catch (IOException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/product/primary/{imageName:.+}")
    public ResponseEntity<byte[]> getProductPrimaryImage(@PathVariable String imageName) {
        log.info("Seller fetched the product variation primary-images {}", imageName);
        String[] parts = imageName.split("\\.");
        Long productVariationId = Long.parseLong(parts[0]);
        Long productId = productVariationRepo.findById(productVariationId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found")).getProduct().getId();

        File imageFile = new File(IMAGE_BASE_PATH + "products" + File.separator + productId
                + File.separator + "variations" + File.separator + productVariationId + File.separator + imageName);

        if (!imageFile.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        try {
            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());

            String mimeType = Files.probeContentType(imageFile.toPath());
            if (mimeType == null) {
                mimeType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(mimeType));
            return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);

        } catch (IOException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/product/secondary/{imageName:.+}")
    public ResponseEntity<byte[]> getProductSecondaryImage(@PathVariable String imageName) {
        log.info("Seller fetched the product variation secondary-images {}", imageName);

        Long productVariationId = Long.parseLong(imageName.split("_")[0]);
        Long productId = productVariationRepo.findById(productVariationId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found")).getProduct().getId();

        File imageFile = new File(IMAGE_BASE_PATH + "products" + File.separator + productId
                + File.separator + "variations" + File.separator + productVariationId + File.separator + "secondary" + File.separator + imageName);

        if (!imageFile.exists()) {
            throw new ResourceNotFoundException("Image not found!");
        }
        try {
            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());

            String mimeType = Files.probeContentType(imageFile.toPath());
            if (mimeType == null) {
                mimeType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(mimeType));
            return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);

        } catch (IOException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
