package org.canivora.serviceimpl.integration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import org.canivora.constants.domain.product.ProductReqResConstant;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.product.ProductDto;
import org.canivora.dto.product.ProductOrderedInventoryDto;
import org.canivora.feignclients.ProductServiceClient;
import org.canivora.service.integration.ProductService;
import org.canivora.utils.CommonUtil;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductServiceClient productServiceClient;


    @Override
    public ProductDto findProductById(String productId, String locale) {
        RequestWrapperDTO<String, ProductDto> productDtoRequestWrapperDTO = productServiceClient.findProductById(productId, locale);
        if (!CommonUtil.isNullOrEmpty(productDtoRequestWrapperDTO.getErrors())) {
//            throw new CustomGlobalException(productDtoRequestWrapperDTO.getErrors().iterator().next().getCode(),
//                    productDtoRequestWrapperDTO.getErrors().iterator().next().getMessage());
            return null;
        }
        return  productDtoRequestWrapperDTO.getResponse().get(ProductReqResConstant.AM_PRODUCT);
    }

    @Override
    public ProductOrderedInventoryDto findOrderedProductQuantity(String productId) {
        RequestWrapperDTO<String, ProductOrderedInventoryDto> productDtoRequestWrapperDTO =
                productServiceClient.findOrderedProductQuantity(productId);
        if (!CommonUtil.isNullOrEmpty(productDtoRequestWrapperDTO.getErrors())) {
            return null;
        }
        return  productDtoRequestWrapperDTO.getResponse().get("ReserveProduct");
    }
    
    
}
