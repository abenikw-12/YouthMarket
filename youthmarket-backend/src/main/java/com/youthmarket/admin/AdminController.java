package com.youthmarket.admin;

import com.youthmarket.commission.CommissionRepository;
import com.youthmarket.commission.PlatformSetting;
import com.youthmarket.commission.PlatformSettingRepository;
import com.youthmarket.common.ApiResponse;
import com.youthmarket.common.AppException;
import com.youthmarket.order.OrderRepository;
import com.youthmarket.payment.PaymentRepository;
import com.youthmarket.product.ProductRepository;
import com.youthmarket.security.CustomUserDetails;
import com.youthmarket.seller.SellerProfile;
import com.youthmarket.seller.SellerProfileRepository;
import com.youthmarket.store.StoreRepository;
import com.youthmarket.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final SellerProfileRepository sellerRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CommissionRepository commissionRepository;
    private final PlatformSettingRepository settingRepository;

    public AdminController(
            UserRepository userRepository,
            SellerProfileRepository sellerRepository,
            StoreRepository storeRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            CommissionRepository commissionRepository,
            PlatformSettingRepository settingRepository
    ) {
        this.userRepository = userRepository;
        this.sellerRepository = sellerRepository;
        this.storeRepository = storeRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.commissionRepository = commissionRepository;
        this.settingRepository = settingRepository;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "totalUsers", userRepository.count(),
                "totalSellers", sellerRepository.count(),
                "pendingSellers", sellerRepository.findByApprovalStatus("PENDING").size(),
                "totalStores", storeRepository.count(),
                "totalProducts", productRepository.count(),
                "totalOrders", orderRepository.count(),
                "totalPayments", paymentRepository.count(),
                "totalCommissions", commissionRepository.count()
        )));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<?>> listUsers() {
        return ResponseEntity.ok(ApiResponse.ok(userRepository.findAll().stream()
                .map(u -> Map.of(
                        "id", u.getId(),
                        "fullName", u.getFullName(),
                        "email", u.getEmail(),
                        "active", u.isActive(),
                        "roles", u.getRoles().stream().map(r -> r.getName()).toList()
                )).toList()));
    }

    @GetMapping("/sellers")
    public ResponseEntity<ApiResponse<?>> listSellers(@RequestParam(required = false) String status) {
        var list = status != null ? sellerRepository.findByApprovalStatus(status) : sellerRepository.findAll();
        return ResponseEntity.ok(ApiResponse.ok(list.stream()
                .map(s -> Map.of(
                        "id", s.getId(),
                        "businessName", s.getBusinessName(),
                        "businessPhone", s.getBusinessPhone(),
                        "city", s.getCity(),
                        "approvalStatus", s.getApprovalStatus()
                )).toList()));
    }

    @PutMapping("/sellers/{id}/approve")
    public ResponseEntity<ApiResponse<Void>> approveSeller(
            @AuthenticationPrincipal CustomUserDetails admin,
            @PathVariable UUID id
    ) {
        SellerProfile seller = sellerRepository.findById(id)
                .orElseThrow(() -> new AppException("Seller not found", HttpStatus.NOT_FOUND));
        seller.setApprovalStatus("APPROVED");
        seller.setApprovedBy(admin.getId());
        seller.setApprovedAt(Instant.now());
        seller.setRejectionReason(null);
        sellerRepository.save(seller);
        return ResponseEntity.ok(ApiResponse.ok("Seller approved", null));
    }

    @PutMapping("/sellers/{id}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectSeller(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> body
    ) {
        SellerProfile seller = sellerRepository.findById(id)
                .orElseThrow(() -> new AppException("Seller not found", HttpStatus.NOT_FOUND));
        seller.setApprovalStatus("REJECTED");
        seller.setRejectionReason(body != null ? body.get("reason") : "Application rejected by administrator");
        sellerRepository.save(seller);
        return ResponseEntity.ok(ApiResponse.ok("Seller rejected", null));
    }

    @GetMapping("/commissions")
    public ResponseEntity<ApiResponse<?>> listCommissions() {
        return ResponseEntity.ok(ApiResponse.ok(commissionRepository.findAll()));
    }

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<?>> getSettings() {
        return ResponseEntity.ok(ApiResponse.ok(settingRepository.findAll()));
    }

    @PutMapping("/settings/{key}")
    public ResponseEntity<ApiResponse<PlatformSetting>> updateSetting(
            @PathVariable String key,
            @RequestBody Map<String, String> body
    ) {
        PlatformSetting setting = settingRepository.findById(key)
                .orElseThrow(() -> new AppException("Setting not found: " + key, HttpStatus.NOT_FOUND));
        setting.setSettingValue(body.get("value"));
        setting.setUpdatedAt(Instant.now());
        return ResponseEntity.ok(ApiResponse.ok("Setting updated", settingRepository.save(setting)));
    }
}
