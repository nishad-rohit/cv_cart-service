package org.canivora.serviceimpl.integration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.master.ChannelDto;
import org.canivora.dto.master.CityBuilder;
import org.canivora.dto.master.CoreConfigDto;
import org.canivora.dto.master.CountryBuilder;
import org.canivora.dto.master.CurrencyExchangeDto;
import org.canivora.dto.master.FlatRateDto;
import org.canivora.dto.master.TaxRateDto;
import org.canivora.enums.Domain;
import org.canivora.exception.CustomGlobalException;
import org.canivora.feignclients.MasterServiceClient;
import org.canivora.service.integration.MasterService;
import org.canivora.utils.CommonUtil;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@RequiredArgsConstructor
public class MasterServiceImpl implements MasterService {
    private final MasterServiceClient masterServiceClient;
    @Override
    public ChannelDto getDefaultChannel() {
        RequestWrapperDTO<String, ChannelDto> defaultChannel=  masterServiceClient.getDefaultChannel();
        if (!CommonUtil.isNullOrEmpty(defaultChannel.getErrors())) {
            throw new CustomGlobalException(defaultChannel.getErrors().iterator().next().getCode(),
                    defaultChannel.getErrors().iterator().next().getMessage());
        }
        return  defaultChannel.getResponse().get(Domain.CHANNEL.getDescription());
    }

    @Override
    public ChannelDto getChannelById(String channelId) {
        RequestWrapperDTO<String, ChannelDto> defaultChannel=  masterServiceClient.getChannelById(channelId);
        if (!CommonUtil.isNullOrEmpty(defaultChannel.getErrors())) {
            throw new CustomGlobalException(defaultChannel.getErrors().iterator().next().getCode(),
                    defaultChannel.getErrors().iterator().next().getMessage());
        }
        return  defaultChannel.getResponse().get(Domain.CHANNEL.getDescription());
    }

    @Override
    public TaxRateDto findTaxByCategoryName(String categoryName) {
        RequestWrapperDTO<String, TaxRateDto> identifier=masterServiceClient.getTaxCategoryByName(categoryName);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get(Domain.TAX_CATEGORY.getDescription());
    }

    @Override
    public CurrencyExchangeDto convertCurrency(String sourceCurrency, String targetCurrency, BigDecimal price) {
        RequestWrapperDTO<String, CurrencyExchangeDto> identifier = masterServiceClient.convertCurrency(sourceCurrency, targetCurrency, price);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get(Domain.CURRENCY.getDescription());
    }

    @Override
    public FlatRateDto getFlatRateByCityName(String cityName) {
        RequestWrapperDTO<String, FlatRateDto> identifier = masterServiceClient.getFlatRateByCityName(cityName);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get(Domain.FLAT_RATE.getDescription());
    }

	@Override
	public CoreConfigDto getCoreConfigById(String coreConfigId) {
		RequestWrapperDTO<Object, CoreConfigDto> identifier = masterServiceClient.getCoreConfigById(coreConfigId);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get(Domain.CORE_CONFIG.getDescription());
	}

	@Override
	public CityBuilder getCityByName(String name) {
		RequestWrapperDTO<String, CityBuilder> identifier = masterServiceClient.getCityByName(name);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get(Domain.CITY.getDescription());
	}

	@Override
	public CountryBuilder getCountryById(String countryId) {
		RequestWrapperDTO<String, CountryBuilder> identifier = masterServiceClient.getCountryById(countryId);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get(Domain.COUNTRY.getDescription());
	}
}
