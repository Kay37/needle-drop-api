package org.yearup.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("profile")
@CrossOrigin

public class ProfileController {

    private ProfileService profileService;
    private UserService userService;

    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    //? isAuthenticated() lets in anyone who's logged in, with any role. You need an account to have a profile,
    //? and the API needs to know who's asking so that it can find the right one. Nobody can see or update a
    //? profile without logging in, and each person only gets their own.
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Profile getProfile(Principal principal) {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        Profile profile = profileService.getProfileByUserId(userId);
        return profile;
    }

    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public Profile updateProfile(Principal principal, @RequestBody Profile profile) {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        Profile updatedProfile = profileService.updateProfile(userId, profile);
        return updatedProfile;
    }

}
