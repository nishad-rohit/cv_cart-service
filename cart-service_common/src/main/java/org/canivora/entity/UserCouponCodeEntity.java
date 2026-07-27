package org.canivora.entity;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.Table;

import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_user_coupon_codes")
public class UserCouponCodeEntity {

	@Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_coupon_code_sequence")
    @GenericGenerator(
            name = "user_coupon_code_sequence",
            strategy = "org.canivora.utils.CustomSequenceGenerator",
            parameters = {
                    @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
                    @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "UCOP"),
                    @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")
            }
    )
    @Column(name = "user_coupon_id")
    private String userCouponId;
	
	private String couponCode;
	
	private String userId;
	
	private int usageCount;
	
	private String orderId;
	
	@Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
	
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
