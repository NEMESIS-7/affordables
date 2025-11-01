package org.reynolds.uniaffordables.modules.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.reynolds.uniaffordables.modules.user.enums.Roles;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final JWTService jwtService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public OAuth2AuthenticationSuccessHandler(JWTService jwtService,
                                              UserRepository userRepository,
                                              ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();

        Users oauthUser = userRepository.findByEmailOrPhone(oAuth2User.getName())
                .orElseThrow(() -> new UserNotFoundException("User with name: " + oAuth2User.getName() + " not found."));

        String token = jwtService.generateToken(oAuth2User.getName(), 15552000000L, oAuth2User.getUser().getRole(), oAuth2User.getUser().getUserId());

        String redirectURL = "https://unia-web.vercel.app/";

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("message", "User verified");
        responseBody.put("succuss", true);
        responseBody.put("token",token);
        responseBody.put("role", oauthUser.getRole().toString());
        responseBody.put("userId", oauthUser.getUserId());

        //todo fetch seller from using the user ID, user doesn't need a reference to seller

        if(oauthUser.getRole().toString().equals(Roles.SELLER.toString())){
//            responseBody.put("sellerId",oauthUser.getSellers().getSellerId());
        }

        response.setContentType("application/json");
        String responseObject = objectMapper.writeValueAsString(responseBody);
        response.getWriter().write(responseObject);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        FilterChain chain,
                                        Authentication authentication) throws IOException, ServletException {
        AuthenticationSuccessHandler.super.onAuthenticationSuccess(request, response, chain, authentication);
    }
}
