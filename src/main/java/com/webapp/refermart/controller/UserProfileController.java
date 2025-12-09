package com.webapp.refermart.controller;

import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.userprofile.CreateUserProfileRequest;
import com.webapp.refermart.controller.request.userprofile.UpdateUserProfileRequest;
import com.webapp.refermart.controller.response.UserDTO;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static com.webapp.refermart.constant.SecurityConstants.USER_PROFILE_ENDPOINT_PREFIX;

@RestController
@RequestMapping(USER_PROFILE_ENDPOINT_PREFIX)
public class UserProfileController {

    private final UserProfileService userProfileService;

    @Autowired
    public UserProfileController(final UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @PostMapping("/save")
    public ResponseEntity<UserProfile> createUserProfile(
            @RequestBody @Valid final CreateUserProfileRequest createUserProfileRequest) {
        userProfileService.createUserProfile(createUserProfileRequest);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<UserDTO> getUserProfile() {
        final String userId = UserContextProvider.getUserIdOrException();
        return userProfileService.getUserProfileDTO(userId)
                .map(ResponseEntity::ok)
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/update/{userId}")
    public ResponseEntity<UserProfile> updateUserProfile(
            @PathVariable final String userId,
            @RequestBody @Valid final UpdateUserProfileRequest updateUserProfileRequest) {
        userProfileService.updateUserProfile(userId, updateUserProfileRequest);
        return new ResponseEntity<>(HttpStatus.OK);
    }

//    @DeleteMapping("/delete/{userId}")
//    public ResponseEntity<Void> deleteUserProfile(@PathVariable final String userId) {
//        userProfileService.deleteUserProfile(userId);
//        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
//    }
}