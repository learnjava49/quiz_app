package com.quiz_application.quiz_application.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.quiz_application.quiz_application.service.QuizServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/quiz")
public class QuizController {

    @Autowired
    private QuizServices quizServices;

    @PostMapping("/create")
    public JsonNode createQuiz(@RequestBody JsonNode jsonNode){
        return quizServices.createQuiz(jsonNode);
    }

    @GetMapping("/{quizId}")
    public JsonNode getAllQuestionByQuizId(@PathVariable Integer quizId){
        return quizServices.getAllQuestionByQuizId(quizId);
    }


    @PostMapping("/result")
    public JsonNode evaluateQuiz(@RequestBody JsonNode jsonNode){
        return quizServices.evaluateQuiz(jsonNode);
    }

}
