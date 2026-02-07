package com.fitness.activityservice.service;

import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.exception.ActivityNotFoundException;
import com.fitness.activityservice.exception.UserNotFoundException;
import com.fitness.activityservice.helper.Mapper;
import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final UserValidationService userValidationService;
    private final RabbitTemplate rabbitTemplate;
    @Value("${rabbitmq.exchange.name}")
    private String exchange;
    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    public ActivityResponse trackActivity(ActivityRequest request) {
        boolean isValidUser = userValidationService.validateUser(request.getUserId());
        if(!isValidUser){
            throw new UserNotFoundException("Invalid User !! : ID : "+ request.getUserId());
        }
        Activity activity = Activity.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .caloriesBurned(request.getCaloriesBurned())
                .additionalMetrics(request.getAdditionalMetrics())
                .duration(request.getDuration())
                .startTime(request.getStartTime())
                .build();
        activityRepository.save(activity);

        //publish to message queue
        try{
            rabbitTemplate.convertAndSend(exchange,routingKey,activity);
        }catch (Exception e){
            log.error("Failed to publish activity to messaging queue : ",e);
        }

        return Mapper.mapToResponse(activity);
    }


    public List<ActivityResponse> getUserActivities(String userId) {
        //find user id and return 400 if no user found
        if (activityRepository.findByUserId(userId)==null) {
            throw new UserNotFoundException("User Not Found !! ID : "+ userId);
        }
        return activityRepository.findByUserId(userId).stream()
                .map(Mapper::mapToResponse)
                .toList();
    }

    public ActivityResponse getActivity(String activityId) {
        return activityRepository.findById(activityId).map(Mapper::mapToResponse)
                .orElseThrow(()->new ActivityNotFoundException("No activity found with id "+ activityId));
    }
}
