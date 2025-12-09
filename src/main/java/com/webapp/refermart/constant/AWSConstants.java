package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.regions.Region;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AWSConstants {

    public static final Region AWS_REGION = Region.AP_SOUTH_1;

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class EventBridgeConstants {
        public static final String EVENT_SOURCE = "com.refermart.application";
        public static final String EVENT_BUS_NAME = "refersure-event-bus";
        public static final String GROUP_NAME = "refersure-sla-check-group";
        public static final String REFERRER_SLA_CHECK_DETAIL_TYPE = "ReferrerSLACheck";
        //"RuleArn": "arn:aws:events:ap-south-1:879381264358:rule/refersure-event-bus/referrer-sla-check
        public static final int SLA_CHECK_DELAY_DAYS = 2;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class SQSConstants {
        public static final String PENDING_QUEUE_URL ="https://sqs.ap-south-1.amazonaws.com/879381264358/pending-referrer-assignment-queue";
        //public static final String PENDING_QUEUE_URL = "pending-referrer-assignment-queue";
        //public static final String DLQ_URL = "referrer-assignment-dlq";
        public static final String DLQ_URL = "https://sqs.ap-south-1.amazonaws.com/879381264358/referrer-assignment-dlq";
        public static final String QUEUE_ARN_PREFIX = "arn:aws:sqs:" + AWS_REGION + ":";
        // ARN for DLQ: arn:aws:sqs:ap-south-1:879381264358:referrer-assignment-dlq
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class TriggerTypes {
        public static final String SLA_BREACHED = "SLA_BREACHED";
        public static final String ASSIGNMENT_CRON = "ASSIGNMENT_CRON";
    }
}