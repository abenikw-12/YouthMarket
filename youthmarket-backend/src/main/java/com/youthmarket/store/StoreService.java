package com.youthmarket.store;

import com.youthmarket.common.AppException;
import com.youthmarket.seller.SellerProfile;
import com.youthmarket.seller.SellerService;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class StoreService {

    public record StoreDto(
            UUID id,
            UUID sellerId,
            String name,
            String slug,
            String description,
            String logoUrl,
            String bannerUrl,
            BigDecimal defaultDeliveryFee,
            String city,
            String subCity,
            String contactPhone,
            String contactEmail,
            boolean active,
            BigDecimal ratingAvg,
            int totalReviews
    ) {}

    public record StoreUpsertRequest(
            @NotBlank(message = "Store name is required") String name,
            String description,
            String logoUrl,
            String bannerUrl,
            @DecimalMin("0.00") BigDecimal defaultDeliveryFee,
            String city,
            String subCity,
            String contactPhone,
            String contactEmail
    ) {}

    private final StoreRepository storeRepository;
    private final SellerService sellerService;

    public StoreService(StoreRepository storeRepository, SellerService sellerService) {
        this.storeRepository = storeRepository;
        this.sellerService = sellerService;
    }

    public List<StoreDto> listPublicStores() {
        return storeRepository.findByActiveTrue().stream().map(this::toDto).toList();
    }

    public StoreDto getStoreById(UUID id) {
        Store store = storeRepository.findById(id)
                .orElseThrow(() -> new AppException("Store not found", HttpStatus.NOT_FOUND));
        return toDto(store);
    }

    public StoreDto getMyStore(UUID userId) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(userId);
        Store store = storeRepository.findBySellerId(seller.getId())
                .orElseThrow(() -> new AppException("Store not created yet", HttpStatus.NOT_FOUND));
        return toDto(store);
    }

    @Transactional
    public StoreDto upsertMyStore(UUID userId, StoreUpsertRequest req) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(userId);
        Store store = storeRepository.findBySellerId(seller.getId()).orElseGet(() -> {
            Store s = new Store();
            s.setSeller(seller);
            s.setSlug(generateSlug(req.name()));
            return s;
        });

        store.setName(req.name().trim());
        store.setDescription(req.description());
        store.setLogoUrl(req.logoUrl());
        store.setBannerUrl(req.bannerUrl());
        store.setDefaultDeliveryFee(req.defaultDeliveryFee() != null ? req.defaultDeliveryFee() : BigDecimal.ZERO);
        store.setCity(req.city() != null && !req.city().isBlank() ? req.city() : "Addis Ababa");
        store.setSubCity(req.subCity());
        store.setContactPhone(req.contactPhone());
        store.setContactEmail(req.contactEmail());

        return toDto(storeRepository.save(store));
    }

    private String generateSlug(String name) {
        String base = name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return base + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    public StoreDto toDto(Store s) {
        return new StoreDto(
                s.getId(), s.getSeller().getId(), s.getName(), s.getSlug(), s.getDescription(),
                s.getLogoUrl(), s.getBannerUrl(), s.getDefaultDeliveryFee(), s.getCity(),
                s.getSubCity(), s.getContactPhone(), s.getContactEmail(), s.isActive(),
                s.getRatingAvg(), s.getTotalReviews()
        );
    }
}
