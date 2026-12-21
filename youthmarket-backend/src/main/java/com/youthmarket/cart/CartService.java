package com.youthmarket.cart;

import com.youthmarket.common.AppException;
import com.youthmarket.inventory.Inventory;
import com.youthmarket.inventory.InventoryRepository;
import com.youthmarket.product.Product;
import com.youthmarket.product.ProductRepository;
import com.youthmarket.user.User;
import com.youthmarket.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class CartService {

    public record CartItemDto(
            UUID id,
            UUID productId,
            String productName,
            UUID storeId,
            String storeName,
            BigDecimal storeDeliveryFee,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal lineTotal,
            String imageUrl
    ) {}

    public record CartDto(
            UUID id,
            List<CartItemDto> items,
            BigDecimal subtotal,
            int totalItems
    ) {}

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            UserRepository userRepository
    ) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CartDto getCart(UUID userId) {
        Cart cart = getOrCreateCart(userId);
        return toDto(cart);
    }

    @Transactional
    public CartDto addItem(UUID userId, UUID productId, int quantity) {
        if (quantity <= 0) throw new AppException("Quantity must be at least 1", HttpStatus.BAD_REQUEST);

        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException("Product not found", HttpStatus.NOT_FOUND));
        if (!product.isActive()) {
            throw new AppException("Product is not available", HttpStatus.BAD_REQUEST);
        }

        int available = inventoryRepository.findByProductId(productId)
                .map(Inventory::getQuantityAvailable)
                .orElse(0);

        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        int newQty = (existing != null ? existing.getQuantity() : 0) + quantity;
        if (newQty > available) {
            throw new AppException("Insufficient stock. Available: " + available, HttpStatus.BAD_REQUEST);
        }

        if (existing != null) {
            existing.setQuantity(newQty);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(quantity);
            cart.getItems().add(item);
        }

        return toDto(cartRepository.save(cart));
    }

    @Transactional
    public CartDto updateItemQuantity(UUID userId, UUID itemId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new AppException("Cart item not found", HttpStatus.NOT_FOUND));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            int available = inventoryRepository.findByProductId(item.getProduct().getId())
                    .map(Inventory::getQuantityAvailable)
                    .orElse(0);
            if (quantity > available) {
                throw new AppException("Insufficient stock. Available: " + available, HttpStatus.BAD_REQUEST);
            }
            item.setQuantity(quantity);
        }
        return toDto(cartRepository.save(cart));
    }

    @Transactional
    public CartDto removeItem(UUID userId, UUID itemId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return toDto(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(UUID userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.save(cart);
        });
    }

    private Cart getOrCreateCart(UUID userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
            Cart c = new Cart();
            c.setUser(user);
            return cartRepository.save(c);
        });
    }

    private CartDto toDto(Cart cart) {
        List<CartItemDto> itemDtos = cart.getItems().stream().map(i -> {
            Product p = i.getProduct();
            BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
            String img = p.getImages().isEmpty() ? null : p.getImages().get(0).getImageUrl();
            return new CartItemDto(
                    i.getId(), p.getId(), p.getName(), p.getStore().getId(),
                    p.getStore().getName(), p.getStore().getDefaultDeliveryFee(),
                    p.getPrice(), i.getQuantity(), lineTotal, img
            );
        }).toList();

        BigDecimal subtotal = itemDtos.stream()
                .map(CartItemDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalItems = itemDtos.stream().mapToInt(CartItemDto::quantity).sum();
        return new CartDto(cart.getId(), itemDtos, subtotal, totalItems);
    }
}
