package org.canivora.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_cart_item")
public class CartItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cart_item_sequence")
    @GenericGenerator(name = "cart_item_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CRI"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "cart_item_id")
    private String cartItemId;

    @Column(name = "quantity")
    private int quantity;

    @Column(name = "sku")
    private String sku;

    @Column(name = "type")
    private String type;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "coupon_code")
    private String couponCode;

    private String locale;

    @Column(name = "weight")
    private Double weight;

    @Column(name = "total_weight")
    private Double totalWeight;

    @Column(name = "base_total_weight")
    private Double baseTotalWeight;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "base_price")
    private BigDecimal basePrice;

    @Column(name = "total")
    private BigDecimal total;

    @Column(name = "base_total")
    private BigDecimal baseTotal;

    @Column(name = "tax_percent")
    private BigDecimal taxPercent;

    @Column(name = "tax_amount")
    private BigDecimal taxAmount;

    @Column(name = "base_tax_amount")
    private BigDecimal baseTaxAmount;

    @Column(name = "discount_percent")
    private BigDecimal discountPercent;

    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    @Column(name = "base_discount_amount")
    private BigDecimal baseDiscountAmount;

    @Column(name = "parent_id")
    private String parentId;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    private String productImageUrl;

    @Column(name = "vendor_id")
    private String vendorId;

    private String vendorShopName;

    private Boolean isGuestCheckOut;

    @Column(name = "tax_category")
    private String taxCategoryId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "custom_price")
    private BigDecimal customPrice;

    @Column(name = "additional")
    private String additional;

    @Column(name = "applied_cart_rule_ids")
    private String appliedCartRuleIds;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", referencedColumnName = "cart_id")
    @JsonIgnore
    private CartEntity cart;

    @OneToMany(mappedBy = "cartItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItemInventoryEntity> cartItemInventory;

    @PrePersist
    void before() {
        if (null == this.createdAt) {
            Date in = new Date();
            this.createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        }
        if (null == this.updatedAt) {
            Date in = new Date();
            this.updatedAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        }
    }
}