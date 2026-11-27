package com.ormplatform.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "profiles")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "phone", length = 30)
    private String phone;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Profile)) return false;
        Profile profile = (Profile) o;
        return id != null && java.util.Objects.equals(id, profile.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Profile{id=" + id + ", bio='" + bio + "'}";
    }

    public Profile() {}
    public Profile(Long id, User user, String bio, String avatarUrl, String phone) {
        this.id = id; this.user = user; this.bio = bio; this.avatarUrl = avatarUrl; this.phone = phone;
    }

    public static class ProfileBuilder {
        private Long id;
        private User user;
        private String bio;
        private String avatarUrl;
        private String phone;
        public ProfileBuilder id(Long id) { this.id = id; return this; }
        public ProfileBuilder user(User user) { this.user = user; return this; }
        public ProfileBuilder bio(String bio) { this.bio = bio; return this; }
        public ProfileBuilder avatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; return this; }
        public ProfileBuilder phone(String phone) { this.phone = phone; return this; }
        public Profile build() {
            Profile profile = new Profile();
            profile.setId(id); profile.setUser(user); profile.setBio(bio);
            profile.setAvatarUrl(avatarUrl); profile.setPhone(phone);
            return profile;
        }
    }

    public static ProfileBuilder builder() {
        return new ProfileBuilder();
    }
}
