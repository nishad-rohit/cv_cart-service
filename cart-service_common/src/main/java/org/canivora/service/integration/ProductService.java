package org.canivora.service.integration;

import org.canivora.dto.product.ProductDto;
import org.canivora.dto.product.ProductOrderedInventoryDto;

import javax.validation.Valid;

public interface ProductService {
     ProductDto findProductById(@Valid String productId, String locale);
   ProductOrderedInventoryDto findOrderedProductQuantity(String productId);

}
