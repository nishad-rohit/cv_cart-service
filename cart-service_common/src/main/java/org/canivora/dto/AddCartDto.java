package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.FlatRateType;

import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class AddCartDto {
    private String cartId;
    private String userId;
    private Boolean isGuest;
    private String channelId;
    private String cartCurrencyCode;
    private Boolean isGift;
    private List<CartItemDto> cartItems;
    private BigDecimal subTotal;
    private String shippingMethod;
    private BigDecimal shippingAmount;
    private FlatRateType flatType;
     private BigDecimal taxTotal;
    private BigDecimal grandTotal;
    private BigDecimal discountPrice;
    private BigDecimal promotionAmount;
    private BigDecimal promotionDiscountAmount;
    private String locale;
}
