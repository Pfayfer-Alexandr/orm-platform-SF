package com.ormplatform.service;

import com.ormplatform.entity.Profile;
import com.ormplatform.entity.User;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.exception.DuplicateProfileException;
import com.ormplatform.repository.ProfileRepository;
import com.ormplatform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProfileService {

    private static final Logger log = LoggerFactory.getLogger(ProfileService.class);

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileService(ProfileRepository profileRepository, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    public Profile getById(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Профиль не найден: id=" + id));
    }

    public Profile getByUser(Long userId) {
        return profileRepository.findByUser(userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: id=" + userId)))
                .orElseThrow(() -> new EntityNotFoundException("Профиль для пользователя не найден: userId=" + userId));
    }

    @Transactional
    public Profile createProfile(Long userId, String bio, String avatarUrl, String phone) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: id=" + userId));
        if (profileRepository.existsByUser(user)) {
            throw new DuplicateProfileException("Профиль для пользователя уже существует: userId=" + userId);
        }
        Profile profile = Profile.builder()
                .user(user)
                .bio(bio)
                .avatarUrl(avatarUrl)
                .phone(phone)
                .build();
        Profile saved = profileRepository.save(profile);
        log.info("Создан профиль: id={}, userId={}", saved.getId(), userId);
        return saved;
    }
}
