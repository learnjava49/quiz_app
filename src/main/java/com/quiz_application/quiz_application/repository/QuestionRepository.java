package com.quiz_application.quiz_application.repository;

import com.quiz_application.quiz_application.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question,Integer> {
    List<Question> findAllByCategory(String category);

    @Query(value = "SELECT * from question q where q.category=:category ORDER BY RAND() LIMIT :numQ ",nativeQuery = true)
    List<Question> findRandomQuestionByCategory(@Param("category") String category, @Param("numQ") Integer numQ);

    @Query(value = "SELECT q.question_id,q.right_ans from question q where q.question_id IN (:questionIdList)",nativeQuery = true)
    List<Object[]> findCorrectAnsByQuestionId(@Param("questionIdList") ArrayList<Integer> questionIdList);
}
