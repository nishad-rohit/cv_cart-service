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

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_coupon_codes")
public class CouponCodeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "coupon_code_sequence")
    @GenericGenerator(
            name = "coupon_code_sequence",
            strategy = "org.canivora.utils.CustomSequenceGenerator",
            parameters = {
                    @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
                    @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CUPC"),
                    @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")
            }
    )
    @Column(name = "coupon_id")
    private String couponId;

    @Column(name = "coupon_code", nullable = false)
    private String couponCode;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "expiration_date")
    private LocalDateTime expirationDate;

    @Column(name = "times_used", nullable = false)
    private int timesUsed;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_info_id", referencedColumnName = "coupon_info_id")
    private CouponCodeInfoEntity couponCodeInfoEntity;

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
