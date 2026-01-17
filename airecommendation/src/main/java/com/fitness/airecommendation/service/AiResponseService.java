package com.fitness.airecommendation.service;

import com.fitness.airecommendation.dto.ActivityRecommendation;
import com.fitness.airecommendation.model.Recommendation;
import com.fitness.airecommendation.repository.AiResponserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AiResponseService {
    private final AiResponserRepo aiResponserRepo;



    public List<ActivityRecommendation> getRecommendationByUserId(String userId) {
        List<ActivityRecommendation> recommendationList= new ArrayList<>();
        try{
            recommendationList= aiResponserRepo.findByUserId(userId)
                .stream()
                .map(recommendation -> ActivityRecommendation.builder()
                        .id(recommendation.getId())
                        .activityId(recommendation.getActivityId())
                        .userId(recommendation.getUserId())
                        .recommendation(recommendation.getRecommendation())
                        .improvements(recommendation.getImprovements())
                        .safety(recommendation.getSafety())
                        .suggestion(recommendation.getSuggestion())
                        .build())
                .toList();
        }catch(Exception e){
            e.printStackTrace();
        }
        return recommendationList;
    }


    public ActivityRecommendation getRecommendationByActivityId(String activityId) {

        Recommendation recommendation= aiResponserRepo.findByActivityId(activityId).orElseThrow(()-> new RuntimeException("No Recommendation Find For the given activityID " + activityId));
        return  ActivityRecommendation.builder()
                .activityId(recommendation.getActivityId())
                .id(recommendation.getId())
                .userId(recommendation.getUserId())
                .recommendation(recommendation.getRecommendation())
                .improvements(recommendation.getImprovements())
                .safety(recommendation.getSafety())
                .suggestion(recommendation.getSuggestion()).build();
    }
}
