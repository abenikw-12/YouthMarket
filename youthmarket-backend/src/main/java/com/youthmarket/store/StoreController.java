package com.youthmarket.store;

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
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping("/stores")
    public ResponseEntity<ApiResponse<List<StoreService.StoreDto>>> listStores() {
        return ResponseEntity.ok(ApiResponse.ok(storeService.listPublicStores()));
    }

    @GetMapping("/stores/{id}")
    public ResponseEntity<ApiResponse<StoreService.StoreDto>> getStore(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(storeService.getStoreById(id)));
    }

    @GetMapping("/seller/stores/me")
    public ResponseEntity<ApiResponse<StoreService.StoreDto>> getMyStore(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(storeService.getMyStore(principal.getId())));
    }

    @PostMapping("/seller/stores")
    public ResponseEntity<ApiResponse<StoreService.StoreDto>> createStore(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody StoreService.StoreUpsertRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Store saved", storeService.upsertMyStore(principal.getId(), request)));
    }

    @PutMapping("/seller/stores/{id}")
    public ResponseEntity<ApiResponse<StoreService.StoreDto>> updateStore(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id,
            @Valid @RequestBody StoreService.StoreUpsertRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Store updated", storeService.upsertMyStore(principal.getId(), request)));
    }
}
