package com.youthmarket.seller;

import com.youthmarket.auth.AuthDtos;
import com.youthmarket.auth.AuthService;
import com.youthmarket.common.AppException;
import com.youthmarket.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerService {

    private final SellerProfileRepository sellerProfileRepository;
    private final AuthService authService;

    public SellerService(SellerProfileRepository sellerProfileRepository, AuthService authService) {
        this.sellerProfileRepository = sellerProfileRepository;
        this.authService = authService;
    }

    @Transactional
    public AuthDtos.AuthResponse registerSeller(AuthDtos.SellerRegisterRequest request) {
        User user = authService.createUserWithRole(
                request.fullName(),
                request.email(),
                request.phone(),
                request.password(),
                "SELLER"
        );

        SellerProfile profile = new SellerProfile();
        profile.setUser(user);
        profile.setBusinessName(request.businessName().trim());
        profile.setBusinessLicenseNumber(request.businessLicenseNumber());
        profile.setTinNumber(request.tinNumber());
        profile.setNationalIdNumber(request.nationalIdNumber());
        profile.setBusinessPhone(request.businessPhone().trim());
        profile.setBusinessAddress(request.businessAddress().trim());
        profile.setCity(request.city() != null && !request.city().isBlank() ? request.city() : "Addis Ababa");
        profile.setSubCity(request.subCity());
        profile.setApprovalStatus("PENDING");
        sellerProfileRepository.save(profile);

        return authService.buildAuthResponse(user, profile.getApprovalStatus());
    }

    public SellerProfile getApprovedSellerByUserId(java.util.UUID userId) {
        SellerProfile profile = sellerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException("Seller profile not found", HttpStatus.NOT_FOUND));
        if (!"APPROVED".equals(profile.getApprovalStatus())) {
            throw new AppException("Seller account is not approved yet (status: " + profile.getApprovalStatus() + ")", HttpStatus.FORBIDDEN);
        }
        return profile;
    }
}
