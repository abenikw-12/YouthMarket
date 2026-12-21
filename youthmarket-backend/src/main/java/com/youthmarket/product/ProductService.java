package com.youthmarket.product;

import com.youthmarket.category.Category;
import com.youthmarket.category.CategoryRepository;
import com.youthmarket.common.AppException;
import com.youthmarket.inventory.Inventory;
import com.youthmarket.inventory.InventoryRepository;
import com.youthmarket.seller.SellerProfile;
import com.youthmarket.seller.SellerService;
import com.youthmarket.store.Store;
import com.youthmarket.store.StoreRepository;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    public record ProductImageDto(UUID id, String imageUrl, String altText, boolean primary, int sortOrder) {}

    public record ProductDto(
            UUID id,
            UUID storeId,
            String storeName,
            UUID categoryId,
            String categoryName,
            String name,
            String slug,
            String description,
            BigDecimal price,
            BigDecimal compareAtPrice,
            String sku,
            boolean active,
            boolean featured,
            BigDecimal ratingAvg,
            int totalReviews,
            int quantityAvailable,
            List<ProductImageDto> images
    ) {}

    public record ProductUpsertRequest(
            UUID categoryId,
            @NotBlank(message = "Product name is required") String name,
            @NotBlank(message = "Description is required") String description,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            BigDecimal compareAtPrice,
            String sku,
            @Min(0) int stockQuantity,
            Boolean active,
            List<String> imageUrls
    ) {}

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final CategoryRepository categoryRepository;
    private final StoreRepository storeRepository;
    private final SellerService sellerService;

    public ProductService(
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            CategoryRepository categoryRepository,
            StoreRepository storeRepository,
            SellerService sellerService
    ) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.categoryRepository = categoryRepository;
        this.storeRepository = storeRepository;
        this.sellerService = sellerService;
    }

    public List<ProductDto> listPublicProducts(String q, UUID categoryId, UUID storeId) {
        List<Product> products;
        if (q != null && !q.isBlank()) {
            products = productRepository.findByActiveTrueAndNameContainingIgnoreCase(q.trim());
        } else if (categoryId != null) {
            products = productRepository.findByCategoryIdAndActiveTrue(categoryId);
        } else if (storeId != null) {
            products = productRepository.findByStoreIdAndActiveTrue(storeId);
        } else {
            products = productRepository.findByActiveTrue();
        }
        return products.stream().map(this::toDto).toList();
    }

    public ProductDto getProduct(UUID id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new AppException("Product not found", HttpStatus.NOT_FOUND));
        return toDto(p);
    }

    public List<ProductDto> listSellerProducts(UUID userId) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(userId);
        Store store = storeRepository.findBySellerId(seller.getId())
                .orElseThrow(() -> new AppException("Please create your store first", HttpStatus.BAD_REQUEST));
        return productRepository.findByStoreId(store.getId()).stream().map(this::toDto).toList();
    }

    @Transactional
    public ProductDto createProduct(UUID userId, ProductUpsertRequest req) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(userId);
        Store store = storeRepository.findBySellerId(seller.getId())
                .orElseThrow(() -> new AppException("Please create your store before adding products", HttpStatus.BAD_REQUEST));

        Product p = new Product();
        p.setStore(store);
        p.setSlug(req.name().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "")
                + "-" + UUID.randomUUID().toString().substring(0, 6));
        applyFields(p, req);
        Product saved = productRepository.save(p);

        Inventory inv = new Inventory();
        inv.setProduct(saved);
        inv.setQuantityAvailable(req.stockQuantity());
        inventoryRepository.save(inv);

        return toDto(saved);
    }

    @Transactional
    public ProductDto updateProduct(UUID userId, UUID productId, ProductUpsertRequest req) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(userId);
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new AppException("Product not found", HttpStatus.NOT_FOUND));

        if (!p.getStore().getSeller().getId().equals(seller.getId())) {
            throw new AppException("You do not have permission to modify this product", HttpStatus.FORBIDDEN);
        }

        applyFields(p, req);
        Product saved = productRepository.save(p);

        Inventory inv = inventoryRepository.findByProductId(saved.getId()).orElseGet(() -> {
            Inventory i = new Inventory();
            i.setProduct(saved);
            return i;
        });
        inv.setQuantityAvailable(req.stockQuantity());
        inventoryRepository.save(inv);

        return toDto(saved);
    }

    @Transactional
    public void deleteProduct(UUID userId, UUID productId) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(userId);
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new AppException("Product not found", HttpStatus.NOT_FOUND));
        if (!p.getStore().getSeller().getId().equals(seller.getId())) {
            throw new AppException("You do not have permission to delete this product", HttpStatus.FORBIDDEN);
        }
        p.setActive(false);
        productRepository.save(p);
    }

    private void applyFields(Product p, ProductUpsertRequest req) {
        if (req.categoryId() != null) {
            Category cat = categoryRepository.findById(req.categoryId())
                    .orElseThrow(() -> new AppException("Category not found", HttpStatus.NOT_FOUND));
            p.setCategory(cat);
        }
        p.setName(req.name().trim());
        p.setDescription(req.description().trim());
        p.setPrice(req.price());
        p.setCompareAtPrice(req.compareAtPrice());
        p.setSku(req.sku());
        if (req.active() != null) p.setActive(req.active());

        if (req.imageUrls() != null) {
            p.getImages().clear();
            List<ProductImage> imgs = new ArrayList<>();
            for (int i = 0; i < req.imageUrls().size(); i++) {
                ProductImage img = new ProductImage();
                img.setProduct(p);
                img.setImageUrl(req.imageUrls().get(i));
                img.setPrimary(i == 0);
                img.setSortOrder(i);
                imgs.add(img);
            }
            p.getImages().addAll(imgs);
        }
    }

    public ProductDto toDto(Product p) {
        int qty = inventoryRepository.findByProductId(p.getId())
                .map(Inventory::getQuantityAvailable)
                .orElse(0);
        List<ProductImageDto> imgDtos = p.getImages().stream()
                .map(i -> new ProductImageDto(i.getId(), i.getImageUrl(), i.getAltText(), i.isPrimary(), i.getSortOrder()))
                .toList();
        return new ProductDto(
                p.getId(),
                p.getStore().getId(),
                p.getStore().getName(),
                p.getCategory() != null ? p.getCategory().getId() : null,
                p.getCategory() != null ? p.getCategory().getName() : null,
                p.getName(),
                p.getSlug(),
                p.getDescription(),
                p.getPrice(),
                p.getCompareAtPrice(),
                p.getSku(),
                p.isActive(),
                p.isFeatured(),
                p.getRatingAvg(),
                p.getTotalReviews(),
                qty,
                imgDtos
        );
    }
}
