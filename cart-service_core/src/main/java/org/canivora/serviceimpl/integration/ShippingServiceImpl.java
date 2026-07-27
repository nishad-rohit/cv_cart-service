package org.canivora.serviceimpl.integration;

import lombok.RequiredArgsConstructor;
import org.canivora.feignclients.ShippingServiceClient;
import org.springframework.stereotype.Service;
import org.canivora.dto.AddressDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.shipping.RateCalculationDto;
import org.canivora.enums.Domain;
import org.canivora.exception.CustomGlobalException;
import org.canivora.service.integration.ShippingService;
import org.canivora.utils.CommonUtil;

@Service
@RequiredArgsConstructor
public class ShippingServiceImpl implements ShippingService {
    private final ShippingServiceClient emiratesPostServiceClient;
    @Override
    public RateCalculationDto calculatePriceRate(RateCalculationDto rateCalculationDto) {
         RequestWrapperDTO<RateCalculationDto, RateCalculationDto> wrapperDTO=emiratesPostServiceClient.calculatePriceRate(rateCalculationDto);
        if (!CommonUtil.isNullOrEmpty(wrapperDTO.getErrors())) {
            throw new CustomGlobalException(wrapperDTO.getErrors().iterator().next().getCode(),
                    wrapperDTO.getErrors().iterator().next().getMessage());
        }
        return wrapperDTO.getResponse().get(Domain.SHIPMENT.getDescription());
    }

    @Override
    public RateCalculationDto calculateFedexPriceRate(AddressDto addressDto) {
        RequestWrapperDTO<RateCalculationDto, RateCalculationDto> wrapperDTO=emiratesPostServiceClient.calculateFedexPriceRate(addressDto);
        if (!CommonUtil.isNullOrEmpty(wrapperDTO.getErrors())) {
            throw new CustomGlobalException(wrapperDTO.getErrors().iterator().next().getCode(),
                    wrapperDTO.getErrors().iterator().next().getMessage());
        }
        return wrapperDTO.getResponse().get(Domain.SHIPMENT.getDescription());
    }
}
