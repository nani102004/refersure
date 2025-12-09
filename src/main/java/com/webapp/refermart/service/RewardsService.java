package com.webapp.refermart.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.webapp.refermart.constant.TremendousConstants;
import com.webapp.refermart.controller.request.TremendousRewardRequest;
import com.webapp.refermart.dao.RewardsDAO;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.model.ddb.Rewards;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.model.dto.TremendousOrder;
import com.webapp.refermart.model.dto.TremendousResponseExtract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Service
public class RewardsService {

    private final WebClient tremendousWebClient;
    private final UserProfileService userProfileService;
    private final RewardsDAO rewardsDAO;
    private final String campaignId;


    @Autowired
    public RewardsService(WebClient tremendousWebClient,
                          UserProfileService userProfileService,
                          RewardsDAO rewardsDAO,
                          @Value("${app.tremendousApiCampaign}") String campaignId) {
        this.tremendousWebClient = tremendousWebClient;
        this.userProfileService = userProfileService;
        this.rewardsDAO = rewardsDAO;
        this.campaignId = campaignId;
    }


    public Mono<TremendousResponseExtract> sendReward(final TremendousRewardRequest tremendousRewardRequest) {
        Optional<UserProfile> optionalUserProfile = userProfileService.getUserProfileFromEmail(tremendousRewardRequest.getReferrerEmail());
        if (optionalUserProfile.isEmpty()) {
            throw new ServiceException("User not found");
        }

        UserProfile userProfile = optionalUserProfile.get();
        if (!userProfileService.userHasRole(userProfile, UserRole.REFERRER)) {
            throw new ServiceException("User is not referrer");
        }

        TremendousOrder request = TremendousOrder.builder()
                .payment(TremendousOrder.Payment.builder()
                        .fundingSourceId(TremendousConstants.FUNDING_SOURCE_ID)
                        .build())
                .reward(TremendousOrder.Reward.builder()
                        .value(new TremendousOrder.Reward.Value(tremendousRewardRequest.getAmount(), TremendousConstants.CURRENCY_CODE))
                        .delivery(new TremendousOrder.Reward.Delivery(TremendousConstants.REWARD_DELIVERY))
                        .recipient(new TremendousOrder.Reward.Recipient(userProfile.getName(), tremendousRewardRequest.getReferrerEmail()))
                        .campaignId(campaignId)
                        .build())
                .build();

        return tremendousWebClient.post()
                .uri("/orders")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(json -> {
                    JsonNode order = json.path("order");
                    JsonNode reward = order.path("rewards").get(0);

                    return new TremendousResponseExtract(
                            order.path("id").asText(),
                            reward.path("id").asText(),
                            reward.path("created_at").asText()
                    );
                })
                .doOnNext(response -> {
                    Rewards reward = Rewards.builder()
                            .orderId(response.getOrderId())
                            .rewardId(response.getRewardId())
                            .referrerId(userProfile.getUserId())
                            .amount(tremendousRewardRequest.getAmount())
                            .timestamp(response.getRewardCreatedAt())
                            .status("ORDER_CREATED")
                            .build();


                    rewardsDAO.create(reward);
                })
                .doOnError(error -> {
                    throw new ServiceException("Failed to process reward", error);
                });
    }


}

