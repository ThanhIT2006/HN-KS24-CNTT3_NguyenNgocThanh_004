package com.elearning.models.services;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.entities.Answer;
import com.elearning.models.entities.Question;
import com.elearning.models.entities.User;
import com.elearning.models.repositories.AnswerRepository;
import com.elearning.models.repositories.QuestionRepository;
import com.elearning.models.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AnswerService {
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    @Transactional
    public Answer postAnswer(Long questionId, String content) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User author = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(401, "User not authenticated"));

        // Penalty rule check
        if (author.getReputationPoints() < 0) {
            throw new BusinessException(403, "Tài khoản của bạn đã bị tước quyền trả lời do điểm uy tín quá thấp (hiện tại: " + author.getReputationPoints() + " điểm). Vui lòng cải thiện uy tín bằng các hoạt động tích cực khác.");
        }

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new BusinessException(404, "Question not found"));

        Answer answer = new Answer();
        answer.setContent(content);
        answer.setQuestion(question);
        answer.setAuthor(author);
        answer.setVoteCount(0);
        answer.setCreatedAt(LocalDateTime.now());

        return answerRepository.save(answer);
    }
}
