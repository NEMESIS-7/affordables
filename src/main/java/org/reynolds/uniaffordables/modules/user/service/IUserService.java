package org.reynolds.uniaffordables.modules.user.service;

import org.reynolds.uniaffordables.modules.user.dto.*;

import java.util.List;
import java.util.UUID;

public interface IUserService {

    UserDto updateUser(UpdateUser updateUser);
    UserDto updateUserDetails(UpdateUserDetails updateUserDetails);
    UserDto getUser(UUID userId);
    List<UserDto> getUsers();

    SellerDTO updateSeller(UpdateSeller updateSeller);
    SellerDTO updateSellerDetails(UpdateSellerDetails sellerDetails);
    SellerDTO getSeller(UUID sellerId);
    List<SellerDTO> getSellers();
}
