package com.roshan.space.security.oauth;

import com.roshan.space.dto.auth.response.TokenResponse;
import com.roshan.space.entity.User;
import com.roshan.space.service.AuthService;
import com.roshan.space.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    private final JwtService jwtService;
    private final AuthService authService;

    public OAuth2SuccessHandler( AuthService authService,JwtService jwtService) {
        this.jwtService = jwtService;
        this.authService = authService;
    }
    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    )throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        User user = authService.loadOrCreateUser(email,name);

        String accessToken = jwtService.generateAccessToken(email,user.getUserRole());
        String refreshToken = jwtService.generateRefreshToken(email,user.getUserRole());

        response.getWriter().write(new TokenResponse(accessToken,refreshToken).toString());
        String redirectUrl = "http://localhost:3000/welcome";
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
