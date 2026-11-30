package com.ormplatform.service;

import com.ormplatform.entity.Category;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Категория не найдена: id=" + id));
    }

    @Transactional
    public Category createCategory(String name, String description) {
        if (categoryRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Категория с таким именем уже существует: " + name);
        }
        Category category = Category.builder().name(name).description(description).build();
        Category saved = categoryRepository.save(category);
        log.info("Создана категория: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = getById(id);
        categoryRepository.delete(category);
        log.info("Удалена категория: id={}", id);
    }
}
