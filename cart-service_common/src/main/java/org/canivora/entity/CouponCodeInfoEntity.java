package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_coupon_information")
public class CouponCodeInfoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "coupon_info_sequence")
    @GenericGenerator(
            name = "coupon_info_sequence",
            strategy = "org.canivora.utils.CustomSequenceGenerator",
            parameters = {
                    @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
                    @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CUP"),
                    @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")
            }
    )
    @Column(name = "coupon_info_id")
    private String couponInfoId;

    @Column(name = "coupon_quantity", nullable = false)
    private int couponQuantity;

    @Column(name = "coupon_length", nullable = false)
    private int couponLength;

    @Column(name = "code_format", nullable = false)
    private String codeFormat;

    @Column(name = "code_prefix")
    private String codePrefix;

    @Column(name = "code_suffix")
    private String codeSuffix;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "cart_rule_id", referencedColumnName = "cart_rule_id")
    private CartRuleEntity cartRule;
    
    @OneToMany(mappedBy = "couponCodeInfoEntity", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<CouponCodeEntity> couponCodes;

    @PrePersist
    void beforePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now(ZoneId.systemDefault());
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now(ZoneId.systemDefault());
        }
    }
}
