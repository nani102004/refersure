package com.webapp.refermart.service;

import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.util.AppCollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.webapp.refermart.constant.JwtConstants.STATELESS_PASSWORD;

@Service
public class UserProfileServiceImpl implements UserDetailsService {

    final private UserProfileService userProfileService;

    @Autowired
    public UserProfileServiceImpl(final UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    /**
     * Loads the user from the database based on userId. The spring interface method uses the name username but actually
     * this is the userId of the user.
     *
     * @param username - userId of the user
     * @return User object containing the user details - name, password (null), authorities
     */
    @Override
    public UserDetails loadUserByUsername(final String username) {
        final Optional<UserProfile> userProfileOptional = userProfileService.getUserProfile(username);
        return userProfileOptional.map(userProfile ->
                {
                    final List<SimpleGrantedAuthority> authorities =
                            AppCollectionUtils.nullSafeImmutableSet(userProfile.getUserRoles()).stream()
                                    .map(role -> new SimpleGrantedAuthority(role.name())).toList();

                    return new User(userProfile.getUserId(), STATELESS_PASSWORD, authorities);
                })
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

    }

}
