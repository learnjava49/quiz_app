package com.quiz_application.quiz_application.controller;


import com.fasterxml.jackson.databind.JsonNode;
import com.quiz_application.quiz_application.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @PostMapping("/create")
    public JsonNode createQuestion(@RequestBody JsonNode jsonNode){
        return questionService.createQuestion(jsonNode);
    }

    @GetMapping("/getAll")
    public JsonNode getAllQuestion(){
        return questionService.getAllQuestion();
    }

    @GetMapping("/{category}")
    public JsonNode getAllQuestionByCategory(@PathVariable String category){
        return questionService.getAllQuestionByCategory(category);
    }

    @DeleteMapping("/{questionId}")
    public JsonNode deleteQuestionByQuestionId(@PathVariable Integer questionId){
        return questionService.deleteQuestionByQuestionId(questionId);
    }

}
