package com.quiz_application.quiz_application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.quiz_application.quiz_application.model.Question;
import com.quiz_application.quiz_application.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    private final ObjectMapper objectMapper= new ObjectMapper();

    public JsonNode createQuestion(JsonNode jsonNode) {

        ObjectNode response = objectMapper.createObjectNode();

        if(!jsonNode.isArray()){ // [{},{},{},{}]
            response.put("status","error");
            response.put("message","json request should be in array format");

            return response;
        }

        for(JsonNode quesNode:jsonNode){
            Question question = new Question();
            question.setQuestionTitle(quesNode.has("questionTitle")?quesNode.get("questionTitle").asText():null);
            question.setCategory(quesNode.has("category")?quesNode.get("category").asText():null);
            question.setOption1(quesNode.has("option1")?quesNode.get("option1").asText():null);
            question.setOption2(quesNode.has("option2")?quesNode.get("option2").asText():null);
            question.setOption3(quesNode.has("option3")?quesNode.get("option3").asText():null);
            question.setOption4(quesNode.has("option4")?quesNode.get("option4").asText():null);
            question.setRightAns(quesNode.has("rightAns")?quesNode.get("rightAns").asText():null);

            questionRepository.save(question);

        }

        response.put("status","success");
        response.put("message","Data saved successfully");

        return response;
    }

    public JsonNode getAllQuestion() {

        ObjectNode response = objectMapper.createObjectNode();

        List<Question> questionList = questionRepository.findAll();
        if(questionList.isEmpty()){
            response.put("status","error");
            response.put("message","No question found");
            return response;
        }

        ArrayNode arrayNode = objectMapper.createArrayNode();

        for(Question question:questionList){
            ObjectNode quesNode = objectMapper.createObjectNode();
            quesNode.put("questionId",question.getQuestionId());
            quesNode.put("category",question.getCategory());
            quesNode.put("questionTitle",question.getQuestionTitle());
            quesNode.put("option1",question.getOption1());
            quesNode.put("option2",question.getOption2());
            quesNode.put("option3",question.getOption3());
            quesNode.put("option4",question.getOption4());
            quesNode.put("rightAns",question.getRightAns());

            arrayNode.add(quesNode);
        }

        response.put("status","success");
        response.put("message","Data fetched successfully");
        response.set("Question",arrayNode);

        return response;
    }

    public JsonNode getAllQuestionByCategory(String category) {

        ObjectNode response = objectMapper.createObjectNode();

        List<Question>questionList = questionRepository.findAllByCategory(category);

        if(questionList.isEmpty()){
            response.put("status","error");
            response.put("message","No question is available for this category");
            return response;
        }

        ArrayNode arrayNode = objectMapper.createArrayNode();

        for(Question question:questionList){
            ObjectNode quesNode = objectMapper.createObjectNode();
            quesNode.put("questionId",question.getQuestionId());
            quesNode.put("category",question.getCategory());
            quesNode.put("questionTitle",question.getQuestionTitle());
            quesNode.put("option1",question.getOption1());
            quesNode.put("option2",question.getOption2());
            quesNode.put("option3",question.getOption3());
            quesNode.put("option4",question.getOption4());
            quesNode.put("rightAns",question.getRightAns());

            arrayNode.add(quesNode);
        }

        response.put("status","success");
        response.put("message","Data fetched successfully");
        response.set("Question",arrayNode);

        return response;

    }

    public JsonNode deleteQuestionByQuestionId(Integer questionId) {

        ObjectNode response = objectMapper.createObjectNode();

        Optional<Question> questionOptional = questionRepository.findById(questionId);

        if(questionOptional.isPresent()){
            Question question = questionOptional.get();
            questionRepository.delete(question);

            response.put("status","success");
            response.put("message","Data deleted successfully");
        }else{
            response.put("status","error");
            response.put("message","Question not found");
        }

        return response;
    }
}
