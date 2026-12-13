package com.fixittogether.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixittogether.dto.AnswerDto;
import com.fixittogether.dto.AnswerRequest;
import com.fixittogether.dto.QuestionDetailDto;
import com.fixittogether.dto.QuestionDto;
import com.fixittogether.dto.QuestionRequest;
import com.fixittogether.entity.Answer;
import com.fixittogether.entity.Category;
import com.fixittogether.entity.Question;
import com.fixittogether.entity.User;
import com.fixittogether.exception.ApiException;
import com.fixittogether.repository.AnswerRepository;
import com.fixittogether.repository.CategoryRepository;
import com.fixittogether.repository.QuestionRepository;
import com.fixittogether.repository.UserRepository;

// Rules for questions and answers
@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public QuestionService(QuestionRepository questionRepository,
                           AnswerRepository answerRepository,
                           CategoryRepository categoryRepository,
                           UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> findAll(String search, Long categoryId) {
        String text = (search == null) ? "" : search.trim();

        List<Question> questions = (categoryId == null)
                ? questionRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(text)
                : questionRepository.findByTitleContainingIgnoreCaseAndCategoryIdOrderByCreatedAtDesc(text, categoryId);

        return questions.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public QuestionDetailDto findById(Long id) {
        Question question = getQuestion(id);
        List<AnswerDto> answers = answerRepository.findByQuestionIdOrderByCreatedAtAsc(id).stream()
                .map(this::toAnswerDto)
                .toList();
        return new QuestionDetailDto(toDto(question), answers);
    }

    @Transactional
    public QuestionDto create(QuestionRequest request, String email) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Category does not exist"));

        Question question = new Question();
        question.setUser(getUser(email));
        question.setCategory(category);
        question.setTitle(request.title().trim());
        question.setDescription(request.description().trim());

        return toDto(questionRepository.save(question));
    }

    @Transactional
    public AnswerDto addAnswer(Long questionId, AnswerRequest request, String email) {
        Answer answer = new Answer();
        answer.setQuestion(getQuestion(questionId));
        answer.setUser(getUser(email));
        answer.setBody(request.body().trim());

        return toAnswerDto(answerRepository.save(answer));
    }

    // ----- helpers -----

    private Question getQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found"));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please login again"));
    }

    private QuestionDto toDto(Question q) {
        return new QuestionDto(
                q.getId(), q.getTitle(), q.getDescription(),
                q.getCategory().getId(), q.getCategory().getName(),
                q.getUser().getFullName(), q.getUser().getUsername(),
                q.getCreatedAt(),
                answerRepository.countByQuestionId(q.getId()));
    }

    private AnswerDto toAnswerDto(Answer a) {
        return new AnswerDto(a.getId(), a.getBody(),
                a.getUser().getFullName(), a.getUser().getUsername(), a.getCreatedAt());
    }
}
