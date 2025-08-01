package com.example.cabbooking.oauth2;

import com.example.cabbooking.entity.User;
import com.example.cabbooking.entity.UserType;
import com.example.cabbooking.repository.UserRepository;
import com.example.cabbooking.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        Map<String, Object> attributes = oAuth2User.getAttributes();
        String email = (String) attributes.get("email");

        // Find an existing user or create a new one for the OAuth2 login
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFirstName((String) attributes.get("given_name"));
            newUser.setLastName((String) attributes.get("family_name"));
            newUser.setProfilePictureUrl((String) attributes.get("picture"));
            newUser.setUserType(UserType.CUSTOMER); // Default to CUSTOMER for OAuth2 signups
            newUser.setPassword("OAUTH2_USER_NO_PASSWORD"); // Placeholder for non-password accounts
            return userRepository.save(newUser);
        });

        // Create UserDetails for JWT generation
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(), // This password won't be used for auth, just for UserDetails object creation
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getUserType().name()))
        );

        // Generate the JWT token
        String token = jwtUtil.generateToken(userDetails);

        // Redirect the user to a frontend URL with the token as a query parameter.
        // The frontend can then store this token and use it for authenticated API calls.
        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:3000/oauth2/redirect") // Your frontend URL
                .queryParam("token", token)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);

    }
}