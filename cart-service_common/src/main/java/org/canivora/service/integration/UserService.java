package org.canivora.service.integration;

import org.canivora.dto.AddressDto;
import org.canivora.dto.UserDto;
import org.canivora.dto.user.UserShopDto;

public interface UserService {
    AddressDto findDefaultAddressByUserId(String userId);
    AddressDto findAddressByAddressId(String addressId);
    UserDto getUserByToken(String token);
    UserShopDto getUserShopById(String userId);


}
