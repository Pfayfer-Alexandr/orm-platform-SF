package com.ormplatform.web;

import com.ormplatform.entity.AnswerOption;
import com.ormplatform.service.AnswerOptionService;
import com.ormplatform.web.dto.AnswerOptionDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/answer-options")
public class AnswerOptionController {

    private final AnswerOptionService answerOptionService;

    public AnswerOptionController(AnswerOptionService answerOptionService) {
        this.answerOptionService = answerOptionService;
    }

    @PostMapping
    public ResponseEntity<AnswerOptionDto> create(@RequestBody AnswerOptionCreateRequest request) {
        AnswerOption saved = answerOptionService.createAnswerOption(
                request.getQuestionId(), request.getText(), request.isCorrect());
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

