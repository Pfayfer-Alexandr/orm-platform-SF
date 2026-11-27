package com.ormplatform.service;

import com.ormplatform.entity.User;
import com.ormplatform.entity.Profile;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.UserRepository;
import com.ormplatform.repository.ProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;

    public UserService(UserRepository userRepository, ProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: id=" + id));
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: email=" + email));
    }

    public Iterable<User> getAll() {
        return userRepository.findAll();
    }

    public Iterable<User> getByRole(User.Role role) {
        return userRepository.findByRole(role);
    }

    @Transactional
    public User createUser(String name, String email, User.Role role) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с таким email уже зарегистрирован: " + email);
        }
        User user = User.builder()
                .name(name)
                .email(email)
                .role(role)
                .build();
        User saved = userRepository.save(user);
        log.info("Создан пользователь: id={}, email={}, role={}", saved.getId(), saved.getEmail(), saved.getRole());
        return saved;
    }

    @Transactional
    public Profile createProfile(Long userId, String bio, String avatarUrl) {
        User user = getById(userId);
        Profile profile = Profile.builder()
                .user(user)
                .bio(bio)
                .avatarUrl(avatarUrl)
                .build();
        return profileRepository.save(profile);
    }
}
