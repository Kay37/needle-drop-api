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

    public Profile create(Profile profile) {
        return profileRepository.save(profile);
    }

    public Profile getProfileByUserId(int userId) {
        return profileRepository.findById(userId).orElse(null);
    }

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
