package org.canivora.serviceimpl.integration;

import lombok.RequiredArgsConstructor;
import org.canivora.dto.user.UserShopDto;
import org.canivora.enums.Domain;
import org.canivora.feignclients.UserShopServiceClient;
import org.springframework.stereotype.Service;
import org.canivora.dto.AddressDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.UserDto;
import org.canivora.exception.CustomGlobalException;
import org.canivora.feignclients.UserServiceClient;
import org.canivora.service.integration.UserService;
import org.canivora.utils.CommonUtil;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserServiceClient userServiceClient;
    private final UserShopServiceClient userService;

    @Override
    public AddressDto findDefaultAddressByUserId(String userId) {
        RequestWrapperDTO<String, AddressDto> identifier = userServiceClient.findDefaultAddressByUserId(userId);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get("UserAddress");
    }

    @Override
    public AddressDto findAddressByAddressId(String addressId) {
        RequestWrapperDTO<String, AddressDto> identifier = userServiceClient.findAddressByAddressId(addressId);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get("UserAddress");
    }
    
    @Override
    public UserDto getUserByToken(String token) {
         RequestWrapperDTO<String, UserDto> identifier = userServiceClient.getUserByToken(token);
        if (!CommonUtil.isNullOrEmpty(identifier.getErrors())) {
            throw new CustomGlobalException(identifier.getErrors().iterator().next().getCode(),
                    identifier.getErrors().iterator().next().getMessage());
        }
        return identifier.getResponse().get("User");
    }

    @Override
    public UserShopDto getUserShopById(String userId) {
        RequestWrapperDTO<String, UserShopDto> userShopDto=userService.getUserShopById(userId);
        if (!CommonUtil.isNullOrEmpty(userShopDto.getErrors())) {
            //throw new CustomGlobalException(userShopDto.getErrors().iterator().next().getCode(),
            //   userShopDto.getErrors().iterator().next().getMessage());
            return null;
        }
        return userShopDto.getResponse().get(Domain.USER_SHOP.getDescription());
    }
}
