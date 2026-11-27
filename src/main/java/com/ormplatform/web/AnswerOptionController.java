package com.ormplatform.web;

import com.ormplatform.entity.AnswerOption;
import com.ormplatform.entity.Question;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.AnswerOptionRepository;
import com.ormplatform.repository.QuestionRepository;
import com.ormplatform.web.dto.AnswerOptionDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/answer-options")

public class AnswerOptionController {

    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;

    public AnswerOptionController(AnswerOptionRepository answerOptionRepository,
                                  QuestionRepository questionRepository) {
        this.answerOptionRepository = answerOptionRepository;
        this.questionRepository = questionRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<AnswerOptionDto> create(@RequestBody AnswerOptionCreateRequest request) {
        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new EntityNotFoundException("Вопрос не найден: id=" + request.getQuestionId()));
        AnswerOption answerOption = new AnswerOption(question, request.getText(), request.isCorrect());
        AnswerOption saved = answerOptionRepository.save(answerOption);
        AnswerOptionDto dto = new AnswerOptionDto();
        dto.setId(saved.getId());
        dto.setText(saved.getText());
        dto.setCorrect(saved.isCorrect());
        dto.setQuestionId(saved.getQuestion().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    public static class AnswerOptionCreateRequest {
        private Long questionId;
        private String text;
        private boolean isCorrect;
        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public boolean isCorrect() { return isCorrect; }
        public void setCorrect(boolean correct) { isCorrect = correct; }
    }
}
