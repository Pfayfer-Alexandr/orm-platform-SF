package com.ormplatform.web;

import com.ormplatform.entity.Tag;
import com.ormplatform.service.TagService;
import com.ormplatform.web.dto.TagDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tags")

public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public ResponseEntity<List<TagDto>> getAll() {
        List<TagDto> dtos = ((List<Tag>) tagService.getAll()).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(tagService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<TagDto> create(@RequestBody TagCreateRequest request) {
        Tag tag = tagService.createTag(request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(tag));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }

    private TagDto toDto(Tag tag) {
        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        return dto;
    }

    public static class TagCreateRequest {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
