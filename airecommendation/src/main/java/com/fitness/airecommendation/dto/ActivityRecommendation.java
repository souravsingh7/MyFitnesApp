package com.fitness.airecommendation.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
@Data
@Builder
public class ActivityRecommendation {
    private String id;
    private String userId;
    private String activityId;
    private String recommendation;
    private List<String> improvements;
    private List<String> suggestion;
    private List<String> safety;

}
