package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.canivora.dto.product.ProductDto;

import java.math.BigDecimal;
@JsonInclude(JsonInclude.Include.NON_NULL)
 @NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CartItemDto {
     private String productId;
     private String urlKey;
     private String vendorId;
     private String vendorShopName;
     private String sku;
     private Double weight;
     private BigDecimal price;
     private BigDecimal discountPrice;
     private BigDecimal taxAmount;
     private BigDecimal totalAmount;
     private String productName;
     private String productImageUrl;
     private int quantity;
     private int productQty;
     private String type;
     private Boolean isGuestCheckOut;
     private String taxCategory;
     private Integer taxPercent;
     private ProductDto product;
     private Integer reserveQty;
     private BigDecimal promotionAmount;
     private BigDecimal promotionDiscountAmount;
     
     @JsonProperty("checkout")
     private CheckoutDTO checkoutResponse;
     
     private String productType;
}
