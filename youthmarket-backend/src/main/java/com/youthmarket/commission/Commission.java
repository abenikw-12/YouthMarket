package com.youthmarket.commission;

import com.youthmarket.order.SellerOrder;
import com.youthmarket.seller.SellerProfile;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "commissions")
public class Commission {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_order_id", nullable = false, unique = true)
    private SellerOrder sellerOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private SellerProfile seller;

    @Column(name = "gross_product_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal grossProductAmount;

    @Column(name = "delivery_fee_excluded", nullable = false, precision = 14, scale = 2)
    private BigDecimal deliveryFeeExcluded = BigDecimal.ZERO;

    @Column(name = "commission_rate", nullable = false, precision = 6, scale = 4)
    private BigDecimal commissionRate;

    @Column(name = "commission_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal commissionAmount;

    @Column(name = "seller_net_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal sellerNetAmount;

    @Column(nullable = false, length = 30)
    private String status = "RECORDED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public SellerOrder getSellerOrder() { return sellerOrder; }
    public void setSellerOrder(SellerOrder sellerOrder) { this.sellerOrder = sellerOrder; }
    public SellerProfile getSeller() { return seller; }
    public void setSeller(SellerProfile seller) { this.seller = seller; }
    public BigDecimal getGrossProductAmount() { return grossProductAmount; }
    public void setGrossProductAmount(BigDecimal grossProductAmount) { this.grossProductAmount = grossProductAmount; }
    public BigDecimal getDeliveryFeeExcluded() { return deliveryFeeExcluded; }
    public void setDeliveryFeeExcluded(BigDecimal deliveryFeeExcluded) { this.deliveryFeeExcluded = deliveryFeeExcluded; }
    public BigDecimal getCommissionRate() { return commissionRate; }
    public void setCommissionRate(BigDecimal commissionRate) { this.commissionRate = commissionRate; }
    public BigDecimal getCommissionAmount() { return commissionAmount; }
    public void setCommissionAmount(BigDecimal commissionAmount) { this.commissionAmount = commissionAmount; }
    public BigDecimal getSellerNetAmount() { return sellerNetAmount; }
    public void setSellerNetAmount(BigDecimal sellerNetAmount) { this.sellerNetAmount = sellerNetAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
