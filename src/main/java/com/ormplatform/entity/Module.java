package com.ormplatform.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "modules")
public class Module {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "order_index")
    private Integer orderIndex;

    @OneToMany(mappedBy = "module", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lesson> lessons = new ArrayList<>();

    @OneToOne(mappedBy = "module", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Quiz quiz;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public List<Lesson> getLessons() { return lessons; }
    public void setLessons(List<Lesson> lessons) { this.lessons = lessons; }
    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Module)) return false;
        Module module = (Module) o;
        return id != null && java.util.Objects.equals(id, module.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Module{id=" + id + ", title='" + title + "'}";
    }

    public Module() {}
    public Module(Long id, Course course, String title, String description, Integer orderIndex) {
        this.id = id; this.course = course; this.title = title;
        this.description = description; this.orderIndex = orderIndex;
    }

    public static class ModuleBuilder {
        private Long id;
        private Course course;
        private String title;
        private String description;
        private Integer orderIndex;
        public ModuleBuilder id(Long id) { this.id = id; return this; }
        public ModuleBuilder course(Course course) { this.course = course; return this; }
        public ModuleBuilder title(String title) { this.title = title; return this; }
        public ModuleBuilder description(String description) { this.description = description; return this; }
        public ModuleBuilder orderIndex(Integer orderIndex) { this.orderIndex = orderIndex; return this; }
        public Module build() {
            Module module = new Module();
            module.setId(id); module.setCourse(course); module.setTitle(title);
            module.setDescription(description); module.setOrderIndex(orderIndex);
            return module;
        }
    }

    public static ModuleBuilder builder() {
        return new ModuleBuilder();
    }
}
