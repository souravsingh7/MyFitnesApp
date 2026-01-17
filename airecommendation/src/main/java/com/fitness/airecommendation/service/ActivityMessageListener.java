package com.fitness.airecommendation.service;

import com.fitness.airecommendation.model.Activity;
import com.fitness.airecommendation.model.Recommendation;
import com.fitness.airecommendation.repository.AiResponserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {
    private final ActivityAiService  activityAiService;
    private final AiResponserRepo aiResponserRepo;

    @KafkaListener(topics = "${kafka.topic.name}", groupId = "airecommendation-group")
    public void ProcessActivity(Activity activity){
        log.info("Hi from kafka Message Broker  :" + activity.getUserId());
       Recommendation recommendation= activityAiService.generateRecommendation(activity);
        aiResponserRepo.save(recommendation);
        log.info("Recommendation Safed Succesfully");
    }

}
