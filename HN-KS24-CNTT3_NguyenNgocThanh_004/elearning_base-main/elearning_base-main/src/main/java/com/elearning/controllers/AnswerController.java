package com.elearning.controllers;

import com.elearning.advice.ApiResponse;
import com.elearning.models.dto.AnswerRequest;
import com.elearning.models.entities.Answer;
import com.elearning.models.services.AnswerService;
import com.elearning.models.services.VoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/answers")
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerService answerService;
    private final VoteService voteService;

    @PostMapping
    public ResponseEntity<ApiResponse<Answer>> postAnswer(@RequestBody AnswerRequest request) {
        Answer answer = answerService.postAnswer(
                request.getQuestionId(),
                request.getContent()
        );
        return ResponseEntity.ok(ApiResponse.success(answer, "Answer posted successfully"));
    }

    @PostMapping("/{answerId}/vote")
    public ResponseEntity<ApiResponse<Answer>> voteAnswer(
            @PathVariable Long answerId,
            @RequestParam String voteType) {
        Answer answer = voteService.voteAnswer(answerId, voteType);
        return ResponseEntity.ok(ApiResponse.success(answer, "Vote submitted successfully"));
    }
}
