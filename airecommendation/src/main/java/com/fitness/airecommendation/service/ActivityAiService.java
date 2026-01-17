package com.fitness.airecommendation.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.airecommendation.model.Activity;
import com.fitness.airecommendation.model.Recommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityAiService {

    private final GeminiService  geminiService;


    public Recommendation generateRecommendation(Activity activity){
        String prompt= createPromptForActivity(activity);
        String aiResponse= geminiService.getRecommendations(prompt);
        log.info("Response from ai is "+ aiResponse);
        return processAiResponse(aiResponse,activity);

    }

    private Recommendation processAiResponse(String aiResponse, Activity activity) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(aiResponse);

            JsonNode textNode = rootNode
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text");

            String jsonText = textNode.asText()
                    .replaceAll("```json", "")
                    .replaceAll("```JSON", "")
                    .replaceAll("```", "")
                    .trim();

            JsonNode analysisJson = mapper.readTree(jsonText);
            JsonNode analysisNode = analysisJson.path("analysis");

            StringBuilder fullAnalysis = new StringBuilder();
            addAnalysisSection(fullAnalysis, analysisNode, "overall", "Overall");
            addAnalysisSection(fullAnalysis, analysisNode, "pace", "Pace");
            addAnalysisSection(fullAnalysis, analysisNode, "heartRate", "Heart Rate");
            addAnalysisSection(fullAnalysis, analysisNode, "caloriesBurned", "Calories Burned");

            List<String> improvements =
                    extractImprovements(analysisJson.path("improvements"));

            List<String> suggestions =
                    extractSuggestions(analysisJson.path("suggestions"));

            List<String> safety =
                    extractSafety(analysisJson.path("safety"));

            return Recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .recommendation(fullAnalysis.toString())
                    .improvements(improvements)
                    .suggestion(suggestions)
                    .safety(safety)
                    .createdAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Error while processing AI response", e);
            return createDefaultRecommendation(activity);
        }
    }

    private Recommendation createDefaultRecommendation(Activity activity) {
        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .recommendation("Unable to generate detailed analysis")
                .improvements(Collections.singletonList("Continue with your routine"))
                .suggestion(Collections.singletonList("Consider consulting a fitness Consultants"))
                .safety(Arrays.asList("Always Warm up before exrecise", "Stay hydrated", "Listen to Your Body"))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafety(JsonNode safetyNode) {
        List<String> safetyList= new ArrayList<>();
        if(safetyNode.isArray())
            safetyNode.forEach(item ->safetyList.add(item.asText()));
        return safetyList.isEmpty() ? Collections.singletonList("No specific Safety provided"):safetyList;
    }

    private List<String> extractSuggestions(JsonNode suggestionsNode) {
        List<String> suggestions= new ArrayList<>();
        if(suggestionsNode.isArray())
            suggestionsNode.forEach(suggestion ->{
                String workout=suggestion.path("workout").asText();
                String description=suggestion.path("description").asText();
                suggestions.add(String.format("%s:%s",workout,description));
            });
        return suggestions.isEmpty() ? Collections.singletonList("No specific Suggestion provided"):suggestions;
    }

    private List<String> extractImprovements(JsonNode improvementsNode) {
        List<String> improvements= new ArrayList<>();
        if(improvementsNode.isArray())
            improvementsNode.forEach(improvment ->{
                String area=improvment.path("area").asText();
                String detail=improvment.path("recommendation").asText();
                improvements.add(String.format("%s:%s",area,detail));
            });
        return improvements.isEmpty() ? Collections.singletonList("No specific improvements provided"):improvements;

    }

    private void addAnalysisSection(StringBuilder fulAnalysis, JsonNode analysisNode, String key, String prefix) {
       if(!analysisNode.path(key).isMissingNode()){
           fulAnalysis.append((prefix))
                   .append(analysisNode.path(key));
       }
    }

    private String createPromptForActivity(Activity activity) {
        return String.format("""
        Analyze this fitness activity and provide a detailed recommendation in the following EXACT JSON format:

        {
          "analysis": {
            "overall": "Overall analysis here",
            "pace": "Pace analysis here",
            "heartRate": "Heart rate analysis here",
            "caloriesBurned": "Calories burned analysis here"
          },
          "improvements": [
            {
              "area": "Area name",
              "recommendation": "Detailed recommendation"
            }
          ],
          "suggestions": [
            {
              "workout": "Workout name",
              "description": "Detailed workout description"
            }
          ],
          "safety": [
            "Safety point 1",
            "Safety point 2"
          ]
        }

        Analyze this activity:

        Activity Type: %s  
        Duration: %d minutes  
        Calories Burned: %d  
        Additional Metrics: %s  

        IMPORTANT RULES:
        - Follow the EXACT JSON structure shown above
        - Do NOT add extra fields
        - Do NOT include explanations outside the JSON
        - Return ONLY valid JSON
        """,
                activity.getType(),
                activity.getDuration(),
                activity.getCaloriesBurned(),
                activity.getAdditionalMetrics()
        );
    }
}
