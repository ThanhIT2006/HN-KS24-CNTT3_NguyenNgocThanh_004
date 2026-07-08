package com.elearning.models.services;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.entities.Course;
import com.elearning.models.entities.Question;
import com.elearning.models.entities.User;
import com.elearning.models.repositories.CourseRepository;
import com.elearning.models.repositories.QuestionRepository;
import com.elearning.models.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Transactional
    public Question postQuestion(Long courseId, String title, String content) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User author = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(401, "User not authenticated"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(404, "Course not found"));

        Question question = new Question();
        question.setTitle(title);
        question.setContent(content);
        question.setCourse(course);
        question.setAuthor(author);
        question.setCreatedAt(LocalDateTime.now());

        return questionRepository.save(question);
    }
}
