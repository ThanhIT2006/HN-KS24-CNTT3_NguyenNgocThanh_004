package com.elearning.models.services;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.entities.Answer;
import com.elearning.models.entities.User;
import com.elearning.models.entities.VoteHistory;
import com.elearning.models.repositories.AnswerRepository;
import com.elearning.models.repositories.UserRepository;
import com.elearning.models.repositories.VoteHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VoteService {
    private final VoteHistoryRepository voteHistoryRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;

    @Transactional
    public Answer voteAnswer(Long answerId, String voteTypeStr) {
        // Validate vote type
        if (!"UPVOTE".equalsIgnoreCase(voteTypeStr) && !"DOWNVOTE".equalsIgnoreCase(voteTypeStr)) {
            throw new BusinessException(400, "Loại vote không hợp lệ (chỉ chấp nhận UPVOTE hoặc DOWNVOTE)");
        }
        
        String voteType = voteTypeStr.toUpperCase();

        // Get current authenticated user
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User voter = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(401, "User not authenticated"));

        // Get target answer
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new BusinessException(404, "Answer not found"));

        User author = answer.getAuthor();
        if (author == null) {
            throw new BusinessException(404, "Tác giả của câu trả lời không tồn tại");
        }

        // Prevent self-voting
        if (voter.getId().equals(author.getId())) {
            throw new BusinessException(400, "Bạn không thể tự bình chọn cho câu trả lời của chính mình");
        }

        Optional<VoteHistory> existingVoteOpt = voteHistoryRepository.findByUserIdAndAnswerId(voter.getId(), answerId);

        if (existingVoteOpt.isPresent()) {
            VoteHistory existingVote = existingVoteOpt.get();
            if (existingVote.getVoteType().equals(voteType)) {
                // User is voting the same type again -> Cancel vote
                voteHistoryRepository.delete(existingVote);
                
                if ("UPVOTE".equals(voteType)) {
                    answer.setVoteCount(answer.getVoteCount() - 1);
                    author.setReputationPoints(author.getReputationPoints() - 5);
                } else {
                    answer.setVoteCount(answer.getVoteCount() + 1);
                    author.setReputationPoints(author.getReputationPoints() + 2);
                }
            } else {
                // User is changing their vote (e.g. UPVOTE to DOWNVOTE or vice versa)
                existingVote.setVoteType(voteType);
                existingVote.setVotedAt(LocalDateTime.now());
                voteHistoryRepository.save(existingVote);

                if ("UPVOTE".equals(voteType)) {
                    answer.setVoteCount(answer.getVoteCount() + 2);
                    author.setReputationPoints(author.getReputationPoints() + 7); // +2 (rollback downvote) + 5 (upvote)
                } else {
                    answer.setVoteCount(answer.getVoteCount() - 2);
                    author.setReputationPoints(author.getReputationPoints() - 7); // -5 (rollback upvote) - 2 (downvote)
                }
            }
        } else {
            // First time voting
            VoteHistory vote = new VoteHistory();
            vote.setUser(voter);
            vote.setAnswer(answer);
            vote.setVoteType(voteType);
            vote.setVotedAt(LocalDateTime.now());
            voteHistoryRepository.save(vote);

            if ("UPVOTE".equals(voteType)) {
                answer.setVoteCount(answer.getVoteCount() + 1);
                author.setReputationPoints(author.getReputationPoints() + 5);
            } else {
                answer.setVoteCount(answer.getVoteCount() - 1);
                author.setReputationPoints(author.getReputationPoints() - 2);
            }
        }

        // Save the updated entities
        userRepository.save(author);
        return answerRepository.save(answer);
    }
}
