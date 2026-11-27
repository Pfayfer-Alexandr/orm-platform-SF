package com.ormplatform.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "lessons")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "video_url", length = 500)
    private String videoUrl;

    @Column(name = "order_index")
    private Integer orderIndex;

    @OneToMany(mappedBy = "lesson", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Assignment> assignments = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public List<Assignment> getAssignments() { return assignments; }
    public void setAssignments(List<Assignment> assignments) { this.assignments = assignments; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Lesson)) return false;
        Lesson lesson = (Lesson) o;
        return id != null && java.util.Objects.equals(id, lesson.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Lesson{id=" + id + ", title='" + title + "'}";
    }

    public Lesson() {}
    public Lesson(Long id, Module module, String title, String content, String videoUrl, Integer orderIndex) {
        this.id = id; this.module = module; this.title = title;
        this.content = content; this.videoUrl = videoUrl; this.orderIndex = orderIndex;
    }

    public static class LessonBuilder {
        private Long id;
        private Module module;
        private String title;
        private String content;
        private String videoUrl;
        private Integer orderIndex;
        public LessonBuilder id(Long id) { this.id = id; return this; }
        public LessonBuilder module(Module module) { this.module = module; return this; }
        public LessonBuilder title(String title) { this.title = title; return this; }
        public LessonBuilder content(String content) { this.content = content; return this; }
        public LessonBuilder videoUrl(String videoUrl) { this.videoUrl = videoUrl; return this; }
        public LessonBuilder orderIndex(Integer orderIndex) { this.orderIndex = orderIndex; return this; }
        public Lesson build() {
            Lesson lesson = new Lesson();
            lesson.setId(id); lesson.setModule(module); lesson.setTitle(title);
            lesson.setContent(content); lesson.setVideoUrl(videoUrl); lesson.setOrderIndex(orderIndex);
            return lesson;
        }
    }

    public static LessonBuilder builder() {
        return new LessonBuilder();
    }
}
