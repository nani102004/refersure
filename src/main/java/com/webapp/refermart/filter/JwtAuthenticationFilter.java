package com.webapp.refermart.filter;

import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.service.JwtService;
import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.webapp.refermart.constant.CookieConstants.ACCESS_TOKEN_COOKIE_NAME;
import static com.webapp.refermart.constant.SecurityConstants.PUBLIC_ENDPOINT_PREFIX;
import static com.webapp.refermart.util.CookieUtil.getCookieValueFromRequest;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    final private JwtService jwtService;
    final private UserDetailsService userDetailsService;

    @Autowired
    public JwtAuthenticationFilter(final JwtService jwtService, final UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@Nonnull final HttpServletRequest request,
                                    @Nonnull final HttpServletResponse response,
                                    @Nonnull final FilterChain filterChain) throws ServletException, IOException {

        if (isUnauthenticatedEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String userName = null;
        try {
            final String jwtToken = getCookieValueFromRequest(request, ACCESS_TOKEN_COOKIE_NAME);
            if (jwtService.validateToken(jwtToken)) {
                userName = jwtService.extractUserId(jwtToken);
            }
            if (StringUtils.isNotBlank(userName) && authenticationMissingInContext()) {
                //TODO: Consider removing this and relying solely on the token
                final UserDetails userDetails = userDetailsService.loadUserByUsername(userName);

                if (validateUserDetails(userDetails, userName)) {
                    createAndSetAuthenticationInSecurityContext(request, jwtToken, userDetails);
                }
            }
        } catch (final Exception e) {
            log.error("An error occurred while authenticating user: {}", userName, e);
        }

        filterChain.doFilter(request, response);
    }

    private void createAndSetAuthenticationInSecurityContext(final HttpServletRequest request,
                                                             final String jwtToken,
                                                             final UserDetails userDetails) {
        final Set<UserRole> roles = jwtService.extractRoles(jwtToken);
        final List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.name()))
                .filter(role -> userDetails.getAuthorities().contains(role))
                .toList();
        final UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private boolean isUnauthenticatedEndpoint(final HttpServletRequest request) {
        final String path = request.getRequestURI();
        return path.startsWith(PUBLIC_ENDPOINT_PREFIX);
    }

    private boolean validateUserDetails(final UserDetails userDetails, final String userName) {
        return Objects.nonNull(userDetails) && StringUtils.equals(userDetails.getUsername(), userName);
    }

    private boolean authenticationMissingInContext() {
        return Objects.isNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
