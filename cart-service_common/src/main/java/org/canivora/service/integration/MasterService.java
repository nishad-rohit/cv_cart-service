package org.canivora.service.integration;

import org.canivora.dto.master.ChannelDto;
import org.canivora.dto.master.CityBuilder;
import org.canivora.dto.master.CoreConfigDto;
import org.canivora.dto.master.CountryBuilder;
import org.canivora.dto.master.CurrencyExchangeDto;
import org.canivora.dto.master.FlatRateDto;
import org.canivora.dto.master.TaxRateDto;

import java.math.BigDecimal;

public interface MasterService {
    ChannelDto getDefaultChannel();
    ChannelDto getChannelById(String channelId);
    TaxRateDto findTaxByCategoryName(String categoryName);
    CurrencyExchangeDto convertCurrency(String sourceCurrency, String targetCurrency, BigDecimal price);
    FlatRateDto  getFlatRateByCityName(String cityName);
    CoreConfigDto getCoreConfigById(String coreConfigId);
    CityBuilder getCityByName(String name);
    CountryBuilder getCountryById(String countryId);
}
