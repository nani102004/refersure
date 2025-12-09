package com.webapp.refermart.configuration;

import com.webapp.refermart.filter.JwtAuthenticationFilter;
import com.webapp.refermart.listener.OAuthAccessDeniedHandler;
import com.webapp.refermart.listener.OAuthAuthenticationEntryPoint;
import com.webapp.refermart.listener.OAuthSuccessHandler;
import com.webapp.refermart.model.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.client.OAuth2LoginConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsUtils;

import static com.webapp.refermart.constant.SecurityConstants.*;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final OAuthSuccessHandler oAuthSuccessHandler;
    private final ClientRegistrationRepository clientRegistrationRepository;
    private final OAuthAccessDeniedHandler oAuthAccessDeniedHandler;
    private final OAuthAuthenticationEntryPoint oAuthAuthenticationEntryPoint;

    @Autowired
    public SecurityConfig(final OAuthSuccessHandler oAuthSuccessHandler,
                          final ClientRegistrationRepository clientRegistrationRepository,
                          final OAuthAccessDeniedHandler oAuthAccessDeniedHandler,
                          final OAuthAuthenticationEntryPoint oAuthAuthenticationEntryPoint) {
        this.oAuthSuccessHandler = oAuthSuccessHandler;
        this.clientRegistrationRepository = clientRegistrationRepository;
        this.oAuthAccessDeniedHandler = oAuthAccessDeniedHandler;
        this.oAuthAuthenticationEntryPoint = oAuthAuthenticationEntryPoint;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http,
                                                   final JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(getAuthorizationConfig())
                .oauth2Login(getOAuth2LoginConfig())
                .exceptionHandling(getExceptionHandlingConfig())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }

    private Customizer<ExceptionHandlingConfigurer<HttpSecurity>> getExceptionHandlingConfig() {
        return exceptionHandlingConfigurer ->
                exceptionHandlingConfigurer
                        .accessDeniedHandler(oAuthAccessDeniedHandler)
                        .authenticationEntryPoint(oAuthAuthenticationEntryPoint);
    }

    private Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry>
    getAuthorizationConfig() {
        return authConfig -> authConfig
                //Open end-points
                .requestMatchers(CorsUtils::isPreFlightRequest).permitAll()
                .requestMatchers(PUBLIC_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll()
                .requestMatchers(AUTH_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll()
                .requestMatchers(OAUTH_AUTHORIZATION_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll()
                .requestMatchers(OAUTH_REDIRECTION_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll()
                //Role protected end-points
                .requestMatchers(CANDIDATE_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).hasAuthority(UserRole.CANDIDATE.name())
                .requestMatchers(REFERRER_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).hasAuthority(UserRole.REFERRER.name())
                .requestMatchers(INTERNAL_ENDPOINT_PREFIX + MATCH_ALL_PATTERN).permitAll() // TODO: Implement authentication and authorization for internal API endpoints
                //Authenticated end-points (no role requirement)
                .anyRequest().authenticated();
    }

    private Customizer<OAuth2LoginConfigurer<HttpSecurity>> getOAuth2LoginConfig() {
        return oauth2 -> oauth2
                .authorizationEndpoint((authorizationEndpointConfig ->
                        authorizationEndpointConfig.authorizationRequestResolver(
                                customOAuth2ZRequestResolver(this.clientRegistrationRepository)
                        ))
                )
                .clientRegistrationRepository(clientRegistrationRepository)
                .authorizationEndpoint(authorization -> authorization
                        .baseUri(OAUTH_AUTHORIZATION_ENDPOINT_PREFIX))
                .redirectionEndpoint(redirection -> redirection
                        .baseUri(OAUTH_REDIRECTION_ENDPOINT_PREFIX + WILDCARD_PATTERN))
                .successHandler(oAuthSuccessHandler);
    }

    private static DefaultOAuth2AuthorizationRequestResolver customOAuth2ZRequestResolver(
            final ClientRegistrationRepository clientRegistrationRepository) {
        final DefaultOAuth2AuthorizationRequestResolver requestResolver =
                new DefaultOAuth2AuthorizationRequestResolver(clientRegistrationRepository,
                        OAUTH_AUTHORIZATION_ENDPOINT_PREFIX);

        requestResolver.setAuthorizationRequestCustomizer(customizer ->
                customizer.attributes(attributeMap -> attributeMap.remove(OidcParameterNames.NONCE))
                        .parameters(params -> params.remove(OidcParameterNames.NONCE))
        );
        return requestResolver;
    }

}


