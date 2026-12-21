package com.youthmarket.product;

import com.youthmarket.common.ApiResponse;
import com.youthmarket.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<ProductService.ProductDto>>> listProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID storeId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(productService.listPublicProducts(q, categoryId, storeId)));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ApiResponse<ProductService.ProductDto>> getProduct(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getProduct(id)));
    }

    @GetMapping("/seller/products")
    public ResponseEntity<ApiResponse<List<ProductService.ProductDto>>> listSellerProducts(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(productService.listSellerProducts(principal.getId())));
    }

    @PostMapping("/seller/products")
    public ResponseEntity<ApiResponse<ProductService.ProductDto>> createProduct(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody ProductService.ProductUpsertRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created", productService.createProduct(principal.getId(), request)));
    }

    @PutMapping("/seller/products/{id}")
    public ResponseEntity<ApiResponse<ProductService.ProductDto>> updateProduct(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id,
            @Valid @RequestBody ProductService.ProductUpsertRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Product updated", productService.updateProduct(principal.getId(), id, request)));
    }

    @DeleteMapping("/seller/products/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id
    ) {
        productService.deleteProduct(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Product deactivated", null));
    }
}
