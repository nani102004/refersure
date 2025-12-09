package com.webapp.refermart.configuration;

import com.webapp.refermart.constant.OAuthConstants;
import com.webapp.refermart.constant.OAuthProvider;
import com.webapp.refermart.util.OAuthUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

import static org.springframework.security.oauth2.core.ClientAuthenticationMethod.CLIENT_SECRET_POST;

@Configuration
public class OAuth2ClientConfig {

    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(final OAuthUtil oAuthUtil) {
        final ClientRegistration googleClientRegistration = getGoogleClientRegistration(oAuthUtil);
        final ClientRegistration linkedinClientRegistration = getLinkedinClientRegistration(oAuthUtil);
        return new InMemoryClientRegistrationRepository(googleClientRegistration, linkedinClientRegistration);
    }

    private static ClientRegistration getGoogleClientRegistration(final OAuthUtil oAuthUtil) {
        return ClientRegistration
                .withRegistrationId(OAuthProvider.GOOGLE.getRegistrationId())
                .clientId(oAuthUtil.getClientId(OAuthProvider.GOOGLE))
                .clientSecret(oAuthUtil.getClientSecret(OAuthProvider.GOOGLE))
                .scope(
                        OAuthConstants.SCOPE_OPENID,
                        OAuthConstants.SCOPE_PROFILE,
                        OAuthConstants.SCOPE_EMAIL
                )
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationUri(OAuthConstants.GoogleOAuthConstants.AUTHORIZATION_URI)
                .tokenUri(OAuthConstants.GoogleOAuthConstants.TOKEN_URI)
                .userInfoUri(OAuthConstants.GoogleOAuthConstants.USER_INFO_URI)
                .jwkSetUri(OAuthConstants.GoogleOAuthConstants.JWK_SET_URI)
                .userNameAttributeName(OAuthConstants.USER_NAME_ATTRIBUTE)
                .redirectUri(OAuthConstants.REDIRECT_URI_TEMPLATE)
                .clientName(OAuthConstants.GoogleOAuthConstants.CLIENT_NAME)
                .build();
    }

    private static ClientRegistration getLinkedinClientRegistration(final OAuthUtil oAuthUtil) {
        return ClientRegistration.withRegistrationId(OAuthProvider.LINKEDIN.getRegistrationId())
                .clientId(oAuthUtil.getClientId(OAuthProvider.LINKEDIN))
                .clientSecret(oAuthUtil.getClientSecret(OAuthProvider.LINKEDIN))
                .scope(
                        OAuthConstants.SCOPE_OPENID,
                        OAuthConstants.SCOPE_PROFILE,
                        OAuthConstants.SCOPE_EMAIL
                )
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationUri(OAuthConstants.LinkedinOAuthConstants.AUTHORIZATION_URI)
                .tokenUri(OAuthConstants.LinkedinOAuthConstants.TOKEN_URI)
                .userInfoUri(OAuthConstants.LinkedinOAuthConstants.USER_INFO_URI)
                .jwkSetUri(OAuthConstants.LinkedinOAuthConstants.JWK_SET_URI)
                .userNameAttributeName(OAuthConstants.USER_NAME_ATTRIBUTE)
                .redirectUri(OAuthConstants.REDIRECT_URI_TEMPLATE)
                .clientName(OAuthConstants.LinkedinOAuthConstants.CLIENT_NAME)
                .clientAuthenticationMethod(CLIENT_SECRET_POST)
                .build();
    }
}

