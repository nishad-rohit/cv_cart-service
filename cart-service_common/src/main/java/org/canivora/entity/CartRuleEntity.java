package org.canivora.entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.canivora.enums.ActionType;
import org.canivora.enums.ConditionType;
import org.canivora.enums.CouponType;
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
@Table(name = "tbl_cart_rules")
public class CartRuleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cart_rule_sequence")
    @GenericGenerator(name = "cart_rule_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CRL"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "cart_rule_id")
    private String cartRuleId;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "starts_from")
    private LocalDateTime startsFrom;

    @Column(name = "ends_till")
    private LocalDateTime endsTill;

    @Column(name = "status")
    private String status;

    @Column(name = "coupon_type")
    @Enumerated(EnumType.STRING)
    private CouponType couponType;
    
    private String autoGenerateCoupon;
    
    private String couponCode;
    
    private int userPerCoupon;
    
    @OneToMany(mappedBy = "cartRule", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<CatelogConditionEntity> conditions;

    @Column(name = "use_auto_generation")
    private int useAutoGeneration;

    @Column(name = "usage_per_customer")
    private int usagePerCustomer;


    @Column(name = "times_used")
    private int timesUsed;

    @Column(name = "condition_type")
    @Enumerated(EnumType.STRING)
    private ConditionType conditionType;


    @Column(name = "action_type")
    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    @Column(name = "discount_quantity")
    private int discountQuantity;

    @Column(name = "buyXQuantity")
    private int buyXQuantity;
    
    @Column(name = "maximumQuantity")
    private int maximumQuantity;
    
    @Column(name = "endOfOtherRules")
    private String endOfOtherRules;

    @Column(name = "apply_to_shipping")
    private Boolean applyToShipping;

    @Column(name = "free_shipping")
    private Boolean freeShipping;


    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "settings_id", referencedColumnName = "settings_id")  // Ensure correct mapping to foreign key
    private CatelogSettingsEntity settings;
    
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "coupon_info_id", referencedColumnName = "coupon_info_id")  // Ensure correct mapping to foreign key
    private CouponCodeInfoEntity CouponCodeInfo;
    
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