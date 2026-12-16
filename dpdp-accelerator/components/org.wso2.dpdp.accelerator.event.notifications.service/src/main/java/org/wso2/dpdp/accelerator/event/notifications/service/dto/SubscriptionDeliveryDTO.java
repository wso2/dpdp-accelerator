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

package org.wso2.dpdp.accelerator.event.notifications.service.dto;

/**
 * Data Transfer Object representing an event delivery item for a subscription.
 */
public class SubscriptionDeliveryDTO {

    private String deliveryId;
    private String eventId;
    private String subscriptionId;
    private String groupId;
    private String topic;
    private String currentStatus;
    private String deliveryMode;
    private long occurredAt;
    private Long nextRetryAt;
    private String completionStatus;
    private String completionEvidence;
    private boolean manualRetryAvailable;

    public SubscriptionDeliveryDTO() {
    }

    public SubscriptionDeliveryDTO(String deliveryId, String eventId, String topic, String currentStatus,
            String deliveryMode, long occurredAt) {
        this.deliveryId = deliveryId;
        this.eventId = eventId;
        this.topic = topic;
        this.currentStatus = currentStatus;
        this.deliveryMode = deliveryMode;
        this.occurredAt = occurredAt;
    }

    public SubscriptionDeliveryDTO(String deliveryId, String eventId, String subscriptionId, String topic,
            String currentStatus, String deliveryMode, long occurredAt) {
        this(deliveryId, eventId, subscriptionId, null, topic, currentStatus, deliveryMode, occurredAt);
    }

    public SubscriptionDeliveryDTO(String deliveryId, String eventId, String subscriptionId, String groupId,
            String topic, String currentStatus, String deliveryMode, long occurredAt) {
        this.deliveryId = deliveryId;
        this.eventId = eventId;
        this.subscriptionId = subscriptionId;
        this.groupId = groupId;
        this.topic = topic;
        this.currentStatus = currentStatus;
        this.deliveryMode = deliveryMode;
        this.occurredAt = occurredAt;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(String subscriptionId) {
        this.subscriptionId = subscriptionId;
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

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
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

    public long getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(long occurredAt) {
        this.occurredAt = occurredAt;
    }

    public Long getNextRetryAt() {
        return nextRetryAt;
    }

    public void setNextRetryAt(Long nextRetryAt) {
        this.nextRetryAt = nextRetryAt;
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

    public boolean isManualRetryAvailable() {
        return manualRetryAvailable;
    }

    public void setManualRetryAvailable(boolean manualRetryAvailable) {
        this.manualRetryAvailable = manualRetryAvailable;
    }
}
