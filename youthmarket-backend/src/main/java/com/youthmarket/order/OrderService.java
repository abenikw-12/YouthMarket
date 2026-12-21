package com.youthmarket.order;

import com.youthmarket.address.Address;
import com.youthmarket.address.AddressRepository;
import com.youthmarket.cart.Cart;
import com.youthmarket.cart.CartItem;
import com.youthmarket.cart.CartRepository;
import com.youthmarket.commission.PlatformSetting;
import com.youthmarket.commission.PlatformSettingRepository;
import com.youthmarket.common.AppException;
import com.youthmarket.delivery.Delivery;
import com.youthmarket.delivery.DeliveryRepository;
import com.youthmarket.inventory.Inventory;
import com.youthmarket.inventory.InventoryRepository;
import com.youthmarket.product.Product;
import com.youthmarket.seller.SellerProfile;
import com.youthmarket.seller.SellerService;
import com.youthmarket.store.Store;
import com.youthmarket.user.User;
import com.youthmarket.user.UserRepository;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
public class OrderService {

    public record CheckoutRequest(@NotNull UUID addressId, String deliveryInstructions) {}

    public record OrderItemDto(UUID id, UUID productId, String productName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {}

    public record SellerOrderDto(
            UUID id,
            String sellerOrderNumber,
            UUID sellerId,
            UUID storeId,
            String storeName,
            BigDecimal subtotalAmount,
            BigDecimal deliveryFee,
            BigDecimal commissionRate,
            BigDecimal commissionAmount,
            BigDecimal sellerNetAmount,
            String status,
            String deliveryStatus,
            String trackingCode,
            List<OrderItemDto> items
    ) {}

    public record OrderDto(
            UUID id,
            String orderNumber,
            BigDecimal subtotalAmount,
            BigDecimal totalDeliveryFee,
            BigDecimal totalAmount,
            String currency,
            String paymentStatus,
            String overallStatus,
            String shippingRecipientName,
            String shippingPhone,
            String shippingCity,
            String shippingSubCity,
            String shippingStreetAddress,
            Instant createdAt,
            List<SellerOrderDto> sellerOrders
    ) {}

    private final OrderRepository orderRepository;
    private final SellerOrderRepository sellerOrderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final InventoryRepository inventoryRepository;
    private final DeliveryRepository deliveryRepository;
    private final PlatformSettingRepository settingRepository;
    private final UserRepository userRepository;
    private final SellerService sellerService;

    public OrderService(
            OrderRepository orderRepository,
            SellerOrderRepository sellerOrderRepository,
            CartRepository cartRepository,
            AddressRepository addressRepository,
            InventoryRepository inventoryRepository,
            DeliveryRepository deliveryRepository,
            PlatformSettingRepository settingRepository,
            UserRepository userRepository,
            SellerService sellerService
    ) {
        this.orderRepository = orderRepository;
        this.sellerOrderRepository = sellerOrderRepository;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.inventoryRepository = inventoryRepository;
        this.deliveryRepository = deliveryRepository;
        this.settingRepository = settingRepository;
        this.userRepository = userRepository;
        this.sellerService = sellerService;
    }

    @Transactional
    public OrderDto createOrderFromCart(UUID customerId, CheckoutRequest req) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        Cart cart = cartRepository.findByUserId(customerId)
                .orElseThrow(() -> new AppException("Cart is empty", HttpStatus.BAD_REQUEST));
        if (cart.getItems().isEmpty()) {
            throw new AppException("Cart is empty", HttpStatus.BAD_REQUEST);
        }

        Address address = addressRepository.findById(req.addressId())
                .orElseThrow(() -> new AppException("Delivery address not found", HttpStatus.NOT_FOUND));
        if (!address.getUser().getId().equals(customerId)) {
            throw new AppException("Address does not belong to you", HttpStatus.FORBIDDEN);
        }

        BigDecimal commissionRate = settingRepository.findById("commission_rate")
                .map(PlatformSetting::getSettingValue)
                .map(BigDecimal::new)
                .orElse(new BigDecimal("0.02"));

        // Group cart items by seller
        Map<UUID, List<CartItem>> itemsBySeller = new LinkedHashMap<>();
        for (CartItem ci : cart.getItems()) {
            UUID sellerId = ci.getProduct().getStore().getSeller().getId();
            itemsBySeller.computeIfAbsent(sellerId, k -> new ArrayList<>()).add(ci);
        }

        Order order = new Order();
        order.setOrderNumber("YM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setCustomer(customer);
        order.setShippingAddressId(address.getId());
        order.setShippingRecipientName(address.getRecipientName());
        order.setShippingPhone(address.getPhone());
        order.setShippingCity(address.getCity());
        order.setShippingSubCity(address.getSubCity());
        order.setShippingStreetAddress(address.getStreetAddress());
        order.setDeliveryInstructions(req.deliveryInstructions() != null ? req.deliveryInstructions() : address.getDeliveryInstructions());

        BigDecimal grandSubtotal = BigDecimal.ZERO;
        BigDecimal grandDeliveryFee = BigDecimal.ZERO;

        List<SellerOrder> sellerOrders = new ArrayList<>();
        int idx = 1;
        for (Map.Entry<UUID, List<CartItem>> entry : itemsBySeller.entrySet()) {
            List<CartItem> sellerItems = entry.getValue();
            Store store = sellerItems.get(0).getProduct().getStore();
            SellerProfile seller = store.getSeller();

            SellerOrder so = new SellerOrder();
            so.setOrder(order);
            so.setSeller(seller);
            so.setStore(store);
            so.setSellerOrderNumber(order.getOrderNumber() + "-S" + idx++);

            BigDecimal sellerSubtotal = BigDecimal.ZERO;
            for (CartItem ci : sellerItems) {
                Product p = ci.getProduct();
                if (!p.isActive()) {
                    throw new AppException("Product '" + p.getName() + "' is no longer available", HttpStatus.BAD_REQUEST);
                }
                Inventory inv = inventoryRepository.findByProductId(p.getId())
                        .orElseThrow(() -> new AppException("Inventory not found for " + p.getName(), HttpStatus.BAD_REQUEST));
                if (inv.getQuantityAvailable() < ci.getQuantity()) {
                    throw new AppException("Insufficient stock for '" + p.getName() + "'", HttpStatus.BAD_REQUEST);
                }
                inv.setQuantityAvailable(inv.getQuantityAvailable() - ci.getQuantity());
                inventoryRepository.save(inv);

                BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
                sellerSubtotal = sellerSubtotal.add(lineTotal);

                OrderItem oi = new OrderItem();
                oi.setSellerOrder(so);
                oi.setProduct(p);
                oi.setProductName(p.getName());
                oi.setUnitPrice(p.getPrice());
                oi.setQuantity(ci.getQuantity());
                oi.setLineTotal(lineTotal);
                so.getItems().add(oi);
            }

            BigDecimal deliveryFee = store.getDefaultDeliveryFee() != null ? store.getDefaultDeliveryFee() : BigDecimal.ZERO;
            BigDecimal commissionAmount = sellerSubtotal.multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal sellerNet = sellerSubtotal.subtract(commissionAmount).add(deliveryFee);

            so.setSubtotalAmount(sellerSubtotal);
            so.setDeliveryFee(deliveryFee);
            so.setCommissionRate(commissionRate);
            so.setCommissionAmount(commissionAmount);
            so.setSellerNetAmount(sellerNet);
            sellerOrders.add(so);

            grandSubtotal = grandSubtotal.add(sellerSubtotal);
            grandDeliveryFee = grandDeliveryFee.add(deliveryFee);
        }

        order.setSubtotalAmount(grandSubtotal);
        order.setTotalDeliveryFee(grandDeliveryFee);
        order.setTotalAmount(grandSubtotal.add(grandDeliveryFee));
        order.setSellerOrders(sellerOrders);

        Order savedOrder = orderRepository.save(order);

        // Create independent delivery record for each seller order
        for (SellerOrder so : savedOrder.getSellerOrders()) {
            Delivery d = new Delivery();
            d.setSellerOrder(so);
            d.setSeller(so.getSeller());
            d.setDeliveryFee(so.getDeliveryFee());
            d.setStatus("PENDING");
            d.setTrackingCode("TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            deliveryRepository.save(d);
        }

        // Clear cart
        cart.getItems().clear();
        cartRepository.save(cart);

        return toDto(savedOrder);
    }

    public List<OrderDto> getMyOrders(UUID customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(this::toDto)
                .toList();
    }

    public OrderDto getOrderById(UUID customerId, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException("Order not found", HttpStatus.NOT_FOUND));
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new AppException("You do not have permission to view this order", HttpStatus.FORBIDDEN);
        }
        return toDto(order);
    }

    public List<SellerOrderDto> getSellerOrders(UUID sellerUserId) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(sellerUserId);
        return sellerOrderRepository.findBySellerIdOrderByCreatedAtDesc(seller.getId()).stream()
                .map(this::toSellerOrderDto)
                .toList();
    }

    public OrderDto toDto(Order o) {
        List<SellerOrderDto> soDtos = o.getSellerOrders().stream().map(this::toSellerOrderDto).toList();
        return new OrderDto(
                o.getId(), o.getOrderNumber(), o.getSubtotalAmount(), o.getTotalDeliveryFee(),
                o.getTotalAmount(), o.getCurrency(), o.getPaymentStatus(), o.getOverallStatus(),
                o.getShippingRecipientName(), o.getShippingPhone(), o.getShippingCity(),
                o.getShippingSubCity(), o.getShippingStreetAddress(), o.getCreatedAt(), soDtos
        );
    }

    public SellerOrderDto toSellerOrderDto(SellerOrder so) {
        Delivery del = deliveryRepository.findBySellerOrderId(so.getId()).orElse(null);
        List<OrderItemDto> itemDtos = so.getItems().stream()
                .map(i -> new OrderItemDto(i.getId(), i.getProduct().getId(), i.getProductName(), i.getUnitPrice(), i.getQuantity(), i.getLineTotal()))
                .toList();
        return new SellerOrderDto(
                so.getId(), so.getSellerOrderNumber(), so.getSeller().getId(), so.getStore().getId(),
                so.getStore().getName(), so.getSubtotalAmount(), so.getDeliveryFee(),
                so.getCommissionRate(), so.getCommissionAmount(), so.getSellerNetAmount(),
                so.getStatus(), del != null ? del.getStatus() : "PENDING",
                del != null ? del.getTrackingCode() : null, itemDtos
        );
    }
}
