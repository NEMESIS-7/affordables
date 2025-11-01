package org.reynolds.uniaffordables.modules.user.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.reynolds.uniaffordables.modules.user.dto.*;
import org.reynolds.uniaffordables.modules.user.enums.Roles;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.reynolds.uniaffordables.modules.user.mappers.SellerMapper;
import org.reynolds.uniaffordables.modules.user.mappers.UserMapper;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.SellersRepository;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService implements IUserService {

    private final UserRepository userRepository;
    private final SellersRepository sellersRepository;
    private final ObjectMapper objectMapper;
    private final SellerMapper sellerMapper;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository,
                       SellersRepository sellersRepository,
                       ObjectMapper objectMapper,
                       SellerMapper sellerMapper,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.sellersRepository = sellersRepository;
        this.objectMapper = objectMapper;
        this.sellerMapper = sellerMapper;
        this.userMapper = userMapper;
    }

    @Override
    public UserDto updateUser(UpdateUser updateUser) {
        Users user = userRepository.findById(updateUser.getUserID())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        user.setFullName(updateUser.getFullName());
        user.setEmail(updateUser.getEmail());
        user.setPhone(updateUser.getPhone());
        userRepository.save(user);
        return userMapper.entityToDto(user);
    }

    @Override
    public UserDto updateUserDetails(UpdateUserDetails updateUserDetails) {
        Users user = userRepository.findById(updateUserDetails.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        switch (updateUserDetails.getField().toLowerCase()) {
            case "fullname":
                user.setFullName(updateUserDetails.getValue());
                if (user.getRole().equals(Roles.SELLER)) {
                    Sellers seller = sellersRepository.findById(updateUserDetails.getUserId())
                            .orElseThrow(() -> new UserNotFoundException("User not found"));
                    seller.setOwnerName(updateUserDetails.getValue());
                    sellersRepository.save(seller);
                }
                userRepository.save(user);
                break;
            case "email":
                user.setEmail(updateUserDetails.getValue());
                userRepository.save(user);
                break;
            case "phone":
                user.setPhone(updateUserDetails.getValue());
                userRepository.save(user);
                break;
            default:
                return null;
        }
        return userMapper.entityToDto(user);
    }

    @Override
    public UserDto getUser(UUID userId) {
        return userMapper.entityToDto(userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found")));
    }

    public List<UserDto> getUsers() {
        return userRepository
                .findAll()
                .stream()
                .map(userMapper::entityToDto)
                .toList();
    }

    @Override
    public SellerDTO updateSeller(UpdateSeller updateSeller) {
        Sellers seller = sellersRepository.findById(updateSeller.getSellerId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        seller.setAddress(updateSeller.getAddress());
        seller.setCity(updateSeller.getCity());
        seller.setUserReferences(updateSeller.getReferences());
        seller.setBusinessName(updateSeller.getBusinessName());
        sellersRepository.save(seller);
        return sellerMapper.entityToDto(seller);
    }

    @Override
    public SellerDTO updateSellerDetails(UpdateSellerDetails sellerDetails) {
        Sellers seller = sellersRepository.findById(sellerDetails.getSellerId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        switch (sellerDetails.getField().toLowerCase()) {
            case "address":
                seller.setAddress(sellerDetails.getValue().toString());
                sellersRepository.save(seller);
                break;
            case "city":
                seller.setCity(sellerDetails.getValue().toString());
                sellersRepository.save(seller);
                break;
            case "businessname":
                seller.setBusinessName(sellerDetails.getValue().toString());
                sellersRepository.save(seller);
                break;
            case "region":
                seller.setRegion(sellerDetails.getValue().toString());
                sellersRepository.save(seller);
                break;
            case "userreferences":
                seller.setUserReferences(objectMapper.convertValue(sellerDetails.getValue(), new TypeReference<>() {
                }));
                sellersRepository.save(seller);
                break;
            default:
                throw new UserNotFoundException("User not found");
        }
        return sellerMapper.entityToDto(seller);
    }

    @Override
    public SellerDTO getSeller(UUID sellerId) {
        return sellerMapper.entityToDto(sellersRepository.findById(sellerId)
                .orElseThrow(() -> new UserNotFoundException("Seller not found.")));

    }

    @Override
    public List<SellerDTO> getSellers() {
        return sellersRepository.findAll()
                .stream()
                .map(sellerMapper::entityToDto)
                .toList();
    }
}