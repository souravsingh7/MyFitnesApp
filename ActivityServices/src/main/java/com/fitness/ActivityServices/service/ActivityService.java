package com.fitness.ActivityServices.service;

import com.fitness.ActivityServices.dto.ActivityRequest;
import com.fitness.ActivityServices.dto.ActivityResponse;
import com.fitness.ActivityServices.model.Activity;
import com.fitness.ActivityServices.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository   activityRepository;
    private final ValiateUserService   valiateUserService;
    private final KafkaTemplate <String,Activity>kafkaTemplate;

    @Value("${kafka.topic.name}")
    public String topicName;

    public ActivityResponse trackActivity(ActivityRequest activityRequest) {
        boolean isValidUser=valiateUserService.validateUser(activityRequest.getUserId());
        if(!isValidUser)
            throw  new RuntimeException("Invalid User "+ activityRequest.getUserId());

        Activity activity=Activity.builder()
                .userId(activityRequest.getUserId())
                .type(activityRequest.getType())
                .duration(activityRequest.getDuration())
                .caloriesBurned(activityRequest.getCaloriesBurned())
                .additionalMetrics(activityRequest.getAdditionalMetrics())
                .startTime(activityRequest.getStartTime())
                .build();
        Activity savedActivity= activityRepository.save(activity);
        try {
            kafkaTemplate.send(topicName, savedActivity.getUserId(), savedActivity);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return  mapToResponse(savedActivity);
    }

    private ActivityResponse mapToResponse(Activity savedActivity) {
        ActivityResponse activityResponse=new ActivityResponse();
        activityResponse.setId(savedActivity.getId());
        activityResponse.setUserId(savedActivity.getUserId());
        activityResponse.setType(savedActivity.getType());
        activityResponse.setDuration(savedActivity.getDuration());
        activityResponse.setCaloriesBurned(savedActivity.getCaloriesBurned());
        activityResponse.setAdditionalMetrics(savedActivity.getAdditionalMetrics());
        activityResponse.setStartTime(savedActivity.getStartTime());
        activityResponse.setUpdatedAt(savedActivity.getUpdatedAt());
        activityResponse.setCreatedAt(savedActivity.getCreatedAt());

        return activityResponse;
    }
}
