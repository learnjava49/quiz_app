package com.quiz_application.quiz_application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.quiz_application.quiz_application.model.Question;
import com.quiz_application.quiz_application.model.Quiz;
import com.quiz_application.quiz_application.repository.QuestionRepository;
import com.quiz_application.quiz_application.repository.QuizRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QuizServices {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    final ObjectMapper objectMapper = new ObjectMapper();

    public JsonNode createQuiz(JsonNode jsonNode) {

        ObjectNode response = objectMapper.createObjectNode();

        // title, category, numQ
        if(!jsonNode.has("title") || !jsonNode.has("category") || !jsonNode.has("numQ")){
            response.put("status","error");
            response.put("message","in request title, category and numQ required");
            return response;
        }

        String title = jsonNode.get("title").asText();
        String category = jsonNode.get("category").asText();
        Integer numQ = jsonNode.get("numQ").asInt();

        // create random question based category and numQ from questions table;

        List<Question> questionList = questionRepository.findRandomQuestionByCategory(category,numQ);

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionList(questionList);

        quizRepository.save(quiz);

        response.put("status","success");
        response.put("message","quiz created");

        return response;
    }

    public JsonNode getAllQuestionByQuizId(Integer quizId) {

        ObjectNode response = objectMapper.createObjectNode();

        Optional<Quiz>optionalQuiz = quizRepository.findById(quizId);
        if(optionalQuiz.isPresent()){
            Quiz quiz = optionalQuiz.get();

            List<Question>questionList = quiz.getQuestionList();

            ArrayNode arrayNode = objectMapper.createArrayNode();

            for(Question question:questionList){
                ObjectNode quesNode = objectMapper.createObjectNode();
                quesNode.put("questionId",question.getQuestionId());
                quesNode.put("questionTitle",question.getQuestionTitle());
                quesNode.put("option1",question.getOption1());
                quesNode.put("option2",question.getOption2());
                quesNode.put("option3",question.getOption3());
                quesNode.put("option4",question.getOption4());

                arrayNode.add(quesNode);
            }

            response.put("status","success");
            response.put("message","all question fetched");
            response.put("quizId",quizId);
            response.put("title",quiz.getTitle());
            response.set("Questions",arrayNode);


        }else{
            response.put("status","error");
            response.put("message","Quiz not found with ID: "+quizId);
        }

        return response;
    }


    public JsonNode evaluateQuiz(JsonNode jsonNode) {

        ObjectNode response = objectMapper.createObjectNode();

        ArrayList<Integer>questionIdList = new ArrayList<>();
        Map<Integer,String>userResponseMap = new HashMap<>();

        // Iterating on node and collect questionId and ans provided by the user
        for(JsonNode node:jsonNode){
            if(node.hasNonNull("questionId") && node.hasNonNull("ans")){
                Integer questionId = node.get("questionId").asInt();
                String ans = node.get("ans").asText();
                questionIdList.add(questionId);
                userResponseMap.put(questionId,ans);
            }
        }

        // Call to question table and ask the correct ans based on the questionIdList

        List<Object []>quesList= questionRepository.findCorrectAnsByQuestionId(questionIdList);

        // creating another HashMap to store correctAns

        Map<Integer,String>correctAnsMap = new HashMap<>();

        for(Object [] questions:quesList){
            Integer questionId = (Integer) questions[0];
            String rightAns = (String) questions[1];
            correctAnsMap.put(questionId,rightAns);
        }

        Integer count=0;
        for(Map.Entry<Integer,String> entry: userResponseMap.entrySet()){
            String userResponse = entry.getValue();
            Integer questionId = entry.getKey();

            String correctAns = correctAnsMap.get(questionId);
            if(correctAns!=null && userResponse!=null && userResponse.equalsIgnoreCase(correctAns)){
                count++;
            }
        }

        response.put("status","success");
        response.put("totalQuestions",quesList.size());
        response.put("correctAns",count);
        response.put("wrongAns",quesList.size()- count);

        return response;
    }
}
