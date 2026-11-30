package com.ormplatform.service;

import com.ormplatform.entity.Tag;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.TagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TagService {

    private static final Logger log = LoggerFactory.getLogger(TagService.class);

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public List<Tag> getAll() {
        return tagRepository.findAll();
    }

    public Tag getById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Тег не найден: id=" + id));
    }

    @Transactional
    public Tag createTag(String name) {
        if (tagRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Тег с таким именем уже существует: " + name);
        }
        Tag tag = Tag.builder().name(name).build();
        Tag saved = tagRepository.save(tag);
        log.info("Создан тег: id={}, name={}", saved.getId(), name);
        return saved;
    }

    @Transactional
    public void deleteTag(Long id) {
        Tag tag = getById(id);
        tagRepository.delete(tag);
        log.info("Удалён тег: id={}", id);
    }
}
