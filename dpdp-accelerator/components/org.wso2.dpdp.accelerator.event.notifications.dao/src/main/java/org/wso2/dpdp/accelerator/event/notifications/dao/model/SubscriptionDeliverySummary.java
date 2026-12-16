/**
 * Copyright (c) 2026, WSO2 LLC. (https://www.wso2.com).
 * <p>
 * WSO2 LLC. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 *     http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package org.wso2.dpdp.accelerator.event.notifications.dao.model;

import java.sql.Timestamp;

public class SubscriptionDeliverySummary {

    private String deliveryId;
    private String eventId;
    private String subscriptionId;
    private String groupId;
    private String topicName;
    private String currentStatus;
    private String deliveryMode;
    private Timestamp occurredAt;
    private Timestamp createdAt;
    private String payload;
    private Timestamp nextRetryAt;
    private int attemptCount;
    private String subscriptionStatus;
    private String completionStatus;
    private String completionEvidence;
    private String errorCode;
    private String errorDetail;

    public SubscriptionDeliverySummary() {
    }

    public SubscriptionDeliverySummary(String deliveryId, String eventId, String subscriptionId,
                                       String topicName, String currentStatus, String deliveryMode,
                                       Timestamp occurredAt, Timestamp createdAt, String payload) {
        this(deliveryId, eventId, subscriptionId, null, topicName, currentStatus, deliveryMode, occurredAt, createdAt, payload);
    }

    public SubscriptionDeliverySummary(String deliveryId, String eventId, String subscriptionId,
                                       String groupId, String topicName, String currentStatus,
                                       String deliveryMode, Timestamp occurredAt, Timestamp createdAt,
                                       String payload) {
        this.deliveryId = deliveryId;
        this.eventId = eventId;
        this.subscriptionId = subscriptionId;
        this.groupId = groupId;
        this.topicName = topicName;
        this.currentStatus = currentStatus;
        this.deliveryMode = deliveryMode;
        this.occurredAt = occurredAt;
        this.createdAt = createdAt;
        this.payload = payload;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(String deliveryId) {
        this.deliveryId = deliveryId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(String subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getDeliveryMode() {
        return deliveryMode;
    }

    public void setDeliveryMode(String deliveryMode) {
        this.deliveryMode = deliveryMode;
    }

    public Timestamp getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Timestamp occurredAt) {
        this.occurredAt = occurredAt;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public Timestamp getNextRetryAt() {
        return nextRetryAt;
    }

    public void setNextRetryAt(Timestamp nextRetryAt) {
        this.nextRetryAt = nextRetryAt;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(int attemptCount) {
        this.attemptCount = attemptCount;
    }

    public String getSubscriptionStatus() {
        return subscriptionStatus;
    }

    public void setSubscriptionStatus(String subscriptionStatus) {
        this.subscriptionStatus = subscriptionStatus;
    }

    public String getCompletionStatus() {
        return completionStatus;
    }

    public void setCompletionStatus(String completionStatus) {
        this.completionStatus = completionStatus;
    }

    public String getCompletionEvidence() {
        return completionEvidence;
    }

    public void setCompletionEvidence(String completionEvidence) {
        this.completionEvidence = completionEvidence;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }
}
