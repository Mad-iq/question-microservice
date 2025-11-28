package com.questions.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.questions.model.Question;
import com.questions.model.QuestionWrapper;
import com.questions.model.Response;
import com.questions.repository.QuestionRepo;

@Service
public class QuestionService {

    @Autowired
    QuestionRepo questionrepo;

    public ResponseEntity<List<Question>> getAllQuestions() {
        try {
            return new ResponseEntity<>(questionrepo.findAll(), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
        try {
            return new ResponseEntity<>(questionrepo.findByCategory(category), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<String> addQuestion(Question question) {
        questionrepo.save(question);
        return new ResponseEntity<>("success", HttpStatus.CREATED);
    }

    public ResponseEntity<List<String>> getQuestionsForQuiz(String categoryName, Integer numQuestions) {
        List<Question> randomQuestions =
                questionrepo.findRandomQuestionsByCategory(categoryName, numQuestions);

        List<String> ids = randomQuestions.stream().map(Question::getId).toList();

        return new ResponseEntity<>(ids, HttpStatus.OK);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(List<String> questionIds) {

        List<QuestionWrapper> wrappers = new ArrayList<>();

        for (String id : questionIds) {
            Question q = questionrepo.findById(id).orElse(null);
            if (q == null) continue;

            QuestionWrapper wrapper = new QuestionWrapper();
            wrapper.setId(q.getId());
            wrapper.setQuestionTitle(q.getQuestionTitle());
            wrapper.setOption1(q.getOption1());
            wrapper.setOption2(q.getOption2());
            wrapper.setOption3(q.getOption3());
            wrapper.setOption4(q.getOption4());

            wrappers.add(wrapper);
        }

        return new ResponseEntity<>(wrappers, HttpStatus.OK);
    }

    public ResponseEntity<Integer> getScore(List<Response> responses) {

        int score = 0;

        for (Response res : responses) {
            Question q = questionrepo.findById(res.getId()).orElse(null);
            if (q != null && q.getRightAnswer().equals(res.getResponse())) {
                score++;
            }
        }

        return new ResponseEntity<>(score, HttpStatus.OK);
    }
}
