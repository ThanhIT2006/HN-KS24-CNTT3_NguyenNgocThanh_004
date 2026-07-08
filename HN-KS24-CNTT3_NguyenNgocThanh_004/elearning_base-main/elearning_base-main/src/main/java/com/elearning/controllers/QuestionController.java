package com.elearning.controllers;

import com.elearning.advice.ApiResponse;
import com.elearning.models.dto.QuestionRequest;
import com.elearning.models.entities.Question;
import com.elearning.models.services.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping
    public ResponseEntity<ApiResponse<Question>> postQuestion(@RequestBody QuestionRequest request) {
        Question question = questionService.postQuestion(
                request.getCourseId(),
                request.getTitle(),
                request.getContent()
        );
        return ResponseEntity.ok(ApiResponse.success(question, "Question posted successfully"));
    }
}
