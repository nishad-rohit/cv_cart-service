package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.canivora.enums.FlatRateType;
import org.canivora.enums.ShippingMethod;
import org.canivora.enums.Status;
import org.canivora.utils.CustomSequenceGenerator;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_cart")
public class CartEntity extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cart_sequence")
    @GenericGenerator(name = "cart_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CRT"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "cart_id")
    private String cartId;

    @Column(name = "customer_email")
    private String userEmailId;

    @Column(name = "customer_first_name")
    private String userFirstName;

    @Column(name = "customer_last_name")
    private String userLastName;

    @Column(name = "shipping_method")
    @Enumerated(EnumType.STRING)
    private ShippingMethod shippingMethod;

    private BigDecimal shippingAmount;

    @Enumerated(EnumType.STRING)
    private FlatRateType flatType;

    @Column(name = "coupon_code")
    private String couponCode;

    @Column(name = "is_gift")
    private Boolean isGift;

    @Column(name = "items_count")
    private Integer itemsCount;

    @Column(name = "items_qty")
    private BigDecimal itemsQty;

    @Column(name = "exchange_rate")
    private BigDecimal exchangeRate;

    @Column(name = "global_currency_code")
    private String globalCurrencyCode;

    @Column(name = "base_currency_code")
    private String baseCurrencyCode;

    @Column(name = "channel_currency_code")
    private String channelCurrencyCode;

    @Column(name = "cart_currency_code")
    private String cartCurrencyCode;

    @Column(name = "grand_total")
    private BigDecimal grandTotal;

    @Column(name = "base_grand_total")
    private BigDecimal baseGrandTotal;

    @Column(name = "sub_total")
    private BigDecimal subTotal;

    @Column(name = "base_sub_total")
    private BigDecimal baseSubTotal;

    @Column(name = "tax_total")
    private BigDecimal taxTotal;

    @Column(name = "base_tax_total")
    private BigDecimal baseTaxTotal;

    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    @Column(name = "base_discount_amount")
    private BigDecimal baseDiscountAmount;

    @Column(name = "checkout_method")
    private String checkoutMethod;

    @Column(name = "is_guest")
    private Boolean isGuest;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    @Column(name = "conversion_time")
    private LocalDateTime conversionTime;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "channel_id")
    private String channelId;

    @Column(name = "applied_cart_rule_ids")
    private String appliedCartRuleIds;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL)
    private List<CartItemEntity> cartItem;
}