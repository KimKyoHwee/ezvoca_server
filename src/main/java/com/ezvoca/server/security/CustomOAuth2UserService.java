package com.ezvoca.server.security;

import com.ezvoca.server.entity.User;
import com.ezvoca.server.security.oauth2.OAuth2UserInfo;
import com.ezvoca.server.security.oauth2.OAuth2UserInfoFactory;
import com.ezvoca.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    
    @Autowired
    private UserService userService;
    
    @Override
    public OAuth2User loadUser(OAuth2UserRequest oAuth2UserRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(oAuth2UserRequest);
        
        return processOAuth2User(oAuth2UserRequest, oAuth2User);
    }
    
    private OAuth2User processOAuth2User(OAuth2UserRequest oAuth2UserRequest, OAuth2User oAuth2User) {
        String registrationId = oAuth2UserRequest.getClientRegistration().getRegistrationId();
        OAuth2UserInfo oAuth2UserInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(
            registrationId, 
            oAuth2User.getAttributes()
        );
        
        if (oAuth2UserInfo.getEmail() == null || oAuth2UserInfo.getEmail().isEmpty()) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }
        
        User user = userService.findOrCreateUser(
            oAuth2UserInfo.getEmail(),
            oAuth2UserInfo.getName(),
            registrationId,
            oAuth2UserInfo.getId(),
            oAuth2UserInfo.getImageUrl()
        );
        
        return UserPrincipal.create(user, oAuth2User.getAttributes());
    }
}