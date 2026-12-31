package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService {
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    //? This runs when someone signs up. It saves a blank profile with their new user id, which the database
    //? assigned with auto increment. updateProfile needs a saved profile to exist first, so without this,
    //? a new customer couldn't fill in their name and address.
    public Profile create(Profile profile) {
        return profileRepository.save(profile);
    }

    public Profile getProfileByUserId(int userId) {
        return profileRepository.findById(userId).orElse(null);
    }

    //? WHAT: This updates the logged in person's own profile.
    //? HOW: The user id comes from the login token. getProfileByUserId uses findById, which comes from
    //? JpaRepository, to get the profile that's already saved in the database. Then each new value is copied
    //? onto it, one line at a time, and save() updates that row.
    //? WHY: save() picks the row by the id inside the object it's given. I save the profile from the database
    //? instead of the one that was passed in, so if someone adds a different user id to the JSON, it's ignored.
    //? If I saved what was passed in, they could overwrite someone else's profile.
    public Profile updateProfile(int userId, Profile changes) {
        Profile savedProfile = getProfileByUserId(userId);
        savedProfile.setFirstName(changes.getFirstName());
        savedProfile.setLastName(changes.getLastName());
        savedProfile.setPhone(changes.getPhone());
        savedProfile.setEmail(changes.getEmail());
        savedProfile.setAddress(changes.getAddress());
        savedProfile.setCity(changes.getCity());
        savedProfile.setState(changes.getState());
        savedProfile.setZip(changes.getZip());
        return profileRepository.save(savedProfile);
    }

}
