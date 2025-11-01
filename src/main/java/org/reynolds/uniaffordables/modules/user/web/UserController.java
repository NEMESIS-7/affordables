package org.reynolds.uniaffordables.modules.user.web;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.reynolds.uniaffordables.modules.config.JWTService;
import org.reynolds.uniaffordables.modules.user.dto.UpdateSeller;
import org.reynolds.uniaffordables.modules.user.dto.UpdateSellerDetails;
import org.reynolds.uniaffordables.modules.user.dto.UpdateUser;
import org.reynolds.uniaffordables.modules.user.dto.UpdateUserDetails;
import org.reynolds.uniaffordables.modules.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {
    private final UserService userService;
    private final ObjectMapper objectMapper;
    private final HttpServletRequest request;
    private final JWTService jwtService;


    @Autowired
    public UserController(UserService userService,
                          ObjectMapper objectMapper,
                          HttpServletRequest request,
                          JWTService jwtService) {
        this.userService = userService;
        this.objectMapper = objectMapper;
        this.request = request;
        this.jwtService = jwtService;
    }

    private UUID extractID(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7);
        return jwtService.extractUserId(token);
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(@RequestBody UpdateUser updateUserDetails) {
        try{
            UUID userID = jwtService.getUserId(request);
            updateUserDetails.setUserID(userID);
            return new ResponseEntity<>(userService.updateUser(updateUserDetails), HttpStatus.OK);
        }catch(Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/update-details")
    public ResponseEntity<?> updateUserDetails(@RequestBody UpdateUserDetails updateUserDetails) {
        try{
            UUID userID = extractID(request);
            updateUserDetails.setUserId(userID);
            return new ResponseEntity<>(userService.updateUserDetails(updateUserDetails), HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/get-users")
    public ResponseEntity<?> getAllUsers() {
        return new ResponseEntity<>(userService.getUsers(), HttpStatus.OK);
    }

    @PutMapping("/seller-update")
    public ResponseEntity<?> updateSeller(@RequestBody UpdateSeller updateSeller) {
        try{
            UUID sellerId = jwtService.getSellerId(request);
            updateSeller.setSellerId(sellerId);
            return new ResponseEntity<>(userService.updateSeller(updateSeller), HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/update/seller-details")
    public ResponseEntity<?> updateSellerDetails(@RequestBody UpdateSellerDetails updateSellerDetails) {
        try{
            UUID sellerId = jwtService.getSellerId(request);
            updateSellerDetails.setSellerId(sellerId);

            if (updateSellerDetails.getField().equalsIgnoreCase("userReferences")) {
                Map<String, String> references = objectMapper.convertValue(updateSellerDetails.getValue(),
                        new TypeReference<>() {});
                updateSellerDetails.setValue(references);
            }
            return new ResponseEntity<>(userService.updateSellerDetails(updateSellerDetails), HttpStatus.OK);
        }
        catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getSellers")
    public ResponseEntity<?> getAllSellers() {
        return new ResponseEntity<>(userService.getSellers(), HttpStatus.OK);
    }

    @GetMapping("/details-seller")
    public ResponseEntity<?> getSellerDetails() {
        UUID sellerId = jwtService.getSellerId(request);
        return new ResponseEntity<>(userService.getSeller(sellerId), HttpStatus.OK);
    }

    @GetMapping("/get-user")
    public ResponseEntity<?> getUser() {
        UUID userId = jwtService.getUserId(request);
        return new ResponseEntity<>(userService.getUser(userId), HttpStatus.OK);
    }
}