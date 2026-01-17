package com.fitness.ActivityServices.controller;

import com.fitness.ActivityServices.dto.ActivityRequest;
import com.fitness.ActivityServices.dto.ActivityResponse;
import com.fitness.ActivityServices.service.ActivityService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/activities")
@AllArgsConstructor
public class ActivityController {
    private ActivityService activityService;

    @PostMapping("/trackActivity")
    public ResponseEntity<ActivityResponse> trackActivity(@RequestBody ActivityRequest activityRequest){
        return  ResponseEntity.ok(activityService.trackActivity(activityRequest));
    }
}
