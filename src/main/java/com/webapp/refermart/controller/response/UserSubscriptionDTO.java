package com.webapp.refermart.controller.response;

import com.webapp.refermart.model.ddb.SubscriptionPlan;
import com.webapp.refermart.model.ddb.UserSubscription;
import lombok.Builder;

@Builder
public record UserSubscriptionDTO(
    UserSubscription userSubscription,
    SubscriptionPlan subscriptionPlan
) {
}
