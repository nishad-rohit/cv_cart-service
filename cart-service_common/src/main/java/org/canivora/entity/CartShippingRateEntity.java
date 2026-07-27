package org.canivora.entity;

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

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_cart_shipping_rates")
public class CartShippingRateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cart_shipping_rates_sequence")
    @GenericGenerator(name = "cart_shipping_rates_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CSR"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "cart_shipping_rate_id")
    private String cartShippingRateId;
    @Column(name = "carrier")
    private String carrier;

    @Column(name = "carrier_title")
    private String carrierTitle;

    @Column(name = "method")
    private String method;

    @Column(name = "method_title")
    private String methodTitle;

    @Column(name = "method_description")
    private String methodDescription;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "base_price")
    private BigDecimal basePrice;

    @Column(name = "cart_address_id")
    private String cartAddressId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    @Column(name = "base_discount_amount")
    private BigDecimal baseDiscountAmount;

    @Column(name = "is_calculate_tax")
    private BigDecimal isCalculateTax;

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