package org.canivora.service.integration;

import org.springframework.web.bind.annotation.RequestBody;
import org.canivora.dto.AddressDto;
import org.canivora.dto.shipping.RateCalculationDto;

public interface ShippingService {
     RateCalculationDto calculatePriceRate(@RequestBody RateCalculationDto rateCalculationDto);
     RateCalculationDto calculateFedexPriceRate(@RequestBody AddressDto addressDto);

}
