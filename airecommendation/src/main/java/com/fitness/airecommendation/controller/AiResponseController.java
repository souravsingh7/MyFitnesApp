package com.fitness.airecommendation.controller;

import com.fitness.airecommendation.dto.ActivityRecommendation;
import com.fitness.airecommendation.service.AiResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recommendation")
public class AiResponseController {
    private final AiResponseService aiResponseService;


    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ActivityRecommendation>> getRecommendationByUserID(@PathVariable String userId){
        return ResponseEntity.ok(aiResponseService.getRecommendationByUserId(userId));

    }
    @GetMapping("/activity/{activityId}")
    public ResponseEntity<ActivityRecommendation> getRecommendationByActivityID(@PathVariable String activityId){
        return ResponseEntity.ok(aiResponseService.getRecommendationByActivityId(activityId));

    }

}
