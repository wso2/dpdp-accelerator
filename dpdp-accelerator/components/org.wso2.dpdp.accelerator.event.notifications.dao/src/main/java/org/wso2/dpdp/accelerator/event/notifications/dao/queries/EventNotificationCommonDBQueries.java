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

package org.wso2.dpdp.accelerator.event.notifications.dao.queries;

import org.wso2.dpdp.accelerator.event.notifications.common.enums.DeliveryMode;
import org.wso2.dpdp.accelerator.event.notifications.common.enums.DeliveryStatus;
import org.wso2.dpdp.accelerator.event.notifications.common.enums.Initiator;
import org.wso2.dpdp.accelerator.event.notifications.common.enums.PollStatus;
import org.wso2.dpdp.accelerator.event.notifications.common.enums.SubscriptionStatus;
import org.wso2.dpdp.accelerator.event.notifications.common.enums.TopicStatus;

import java.util.Collections;

/**
 * Common ANSI SQL queries base provider for DPDP Event Notification Framework.
 */
public class EventNotificationCommonDBQueries {

    protected static final String SQL_TOPIC_ACTIVE = "'" + TopicStatus.ACTIVE.getValue() + "'";
    protected static final String SQL_INITIATOR_SYSTEM = "'" + Initiator.SYSTEM.getValue() + "'";
    protected static final String SQL_SUBSCRIPTION_ACTIVE = "'" + SubscriptionStatus.ACTIVE.getValue() + "'";
    protected static final String SQL_SUBSCRIPTION_PENDING = "'" + SubscriptionStatus.PENDING.getValue() + "'";
    protected static final String SQL_SUBSCRIPTION_STALE = "'" + SubscriptionStatus.STALE.getValue() + "'";
    protected static final String SQL_SUBSCRIPTION_DELETED = "'" + SubscriptionStatus.DELETED.getValue() + "'";
    protected static final String SQL_DELIVERY_PENDING = "'" + DeliveryStatus.PENDING.getValue() + "'";
    protected static final String SQL_DELIVERY_IN_FLIGHT = "'" + DeliveryStatus.IN_FLIGHT.getValue() + "'";
    protected static final String SQL_DELIVERY_FAILED = "'" + DeliveryStatus.FAILED.getValue() + "'";
    protected static final String SQL_DELIVERY_DELIVERED = "'" + DeliveryStatus.DELIVERED.getValue() + "'";
    protected static final String SQL_DELIVERY_COMPLETED = "'" + DeliveryStatus.COMPLETED.getValue() + "'";
    protected static final String SQL_POLL_PENDING = "'" + PollStatus.PENDING.getValue() + "'";
    protected static final String SQL_POLL_ACKNOWLEDGED = "'" + PollStatus.ACKNOWLEDGED.getValue() + "'";
    protected static final String SQL_WEBHOOK_MODE = "'" + DeliveryMode.WEBHOOK.getValue() + "'";
    protected static final String SQL_POLL_MODE = "'" + DeliveryMode.POLL.getValue() + "'";

    // TOPIC Queries
    public String getAddTopicQuery() {
        return "INSERT INTO TOPIC (TOPIC_ID, ORG_ID, NAME, DESCRIPTION, STATUS, INITIATED_BY) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
    }

    public String getGetTopicByIdQuery() {
        return "SELECT TOPIC_ID, ORG_ID, NAME, DESCRIPTION, STATUS, INITIATED_BY " +
                "FROM TOPIC WHERE TOPIC_ID = ? AND ORG_ID = ?";
    }

    public String getGetTopicByOrgAndNameQuery() {
        return "SELECT TOPIC_ID, ORG_ID, NAME, DESCRIPTION, STATUS, INITIATED_BY " +
                "FROM TOPIC WHERE ORG_ID = ? AND LOWER(NAME) = LOWER(?) AND LOWER(STATUS) = " + SQL_TOPIC_ACTIVE;
    }

    public String getActiveTopicByOrgAndNameForUpdateQuery() {
        return getGetTopicByOrgAndNameQuery() + " FOR UPDATE";
    }

    public String getUpdateTopicStatusQuery() {
        return "UPDATE TOPIC SET STATUS = ? WHERE TOPIC_ID = ? AND ORG_ID = ?";
    }

    public String getUpdateTopicStatusGuardedQuery() {
        return "UPDATE TOPIC SET STATUS = ? WHERE TOPIC_ID = ? AND ORG_ID = ? AND STATUS = ?";
    }

    /**
     * Acquires a row-level write lock on an active TOPIC row identified by TOPIC_ID (?) and ORG_ID (?).
     * Returns 0 updated rows (and therefore causes the caller to throw) when the topic is not active.
     * The no-op touch (STATUS = STATUS) is sufficient to serialize concurrent DDL without changing data.
     */
    public String getLockTopicForSubscriptionQuery() {
        return "UPDATE TOPIC SET STATUS = STATUS WHERE TOPIC_ID = ? AND ORG_ID = ? AND LOWER(STATUS) = " + SQL_TOPIC_ACTIVE;
    }

    public String getTopicsByIdsQuery(int count) {
        return "SELECT TOPIC_ID, ORG_ID, NAME, DESCRIPTION, STATUS, INITIATED_BY FROM TOPIC "
                + "WHERE ORG_ID = ? AND TOPIC_ID IN ("
                + String.join(",", Collections.nCopies(count, "?")) + ")";
    }

    public String getTopicsByOrgAndNamesQuery(int count) {
        return "SELECT TOPIC_ID, ORG_ID, NAME, DESCRIPTION, STATUS, INITIATED_BY FROM TOPIC "
                + "WHERE ORG_ID = ? AND LOWER(STATUS) = " + SQL_TOPIC_ACTIVE
                + " AND LOWER(NAME) IN (" + String.join(",", Collections.nCopies(count, "?")) + ")";
    }

    public String getFindUserTopicsMatchingDefaultNamesQuery(int count) {
        return "SELECT TOPIC_ID, ORG_ID, NAME, DESCRIPTION, STATUS, INITIATED_BY FROM TOPIC "
                + "WHERE LOWER(STATUS) = " + SQL_TOPIC_ACTIVE
                + " AND LOWER(INITIATED_BY) <> " + SQL_INITIATOR_SYSTEM
                + " AND LOWER(NAME) IN (" + String.join(",", Collections.nCopies(count, "?")) + ")";
    }

    public String getPromoteUserTopicsToSystemQuery(int count) {
        return "UPDATE TOPIC SET INITIATED_BY = " + SQL_INITIATOR_SYSTEM
                + " WHERE LOWER(STATUS) = " + SQL_TOPIC_ACTIVE
                + " AND LOWER(INITIATED_BY) <> " + SQL_INITIATOR_SYSTEM
                + " AND LOWER(NAME) IN (" + String.join(",", Collections.nCopies(count, "?")) + ")";
    }

    public String getFindOrgsWithCompleteSystemTopicsQuery(int count) {
        return "SELECT ORG_ID FROM TOPIC GROUP BY ORG_ID "
                + "HAVING COUNT(DISTINCT CASE WHEN LOWER(STATUS) = " + SQL_TOPIC_ACTIVE
                + " AND LOWER(INITIATED_BY) = " + SQL_INITIATOR_SYSTEM
                + " AND LOWER(NAME) IN (" + String.join(",", Collections.nCopies(count, "?"))
                + ") THEN LOWER(NAME) END) >= ?";
    }

    // SUBSCRIPTION Queries
    public String getAddSubscriptionQuery() {
        return "INSERT INTO SUBSCRIPTION (SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, PURPOSE_FILTER_MODE, " +
                "PURPOSE_SET_HASH, DELIVERY_MODE, CALLBACK_URL, SHARED_SECRET, STATUS, CREATED_AT, UPDATED_AT) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
    }

    public String getActiveSubscriptionByOrgAndNameQuery() {
        return "SELECT SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, STATUS FROM SUBSCRIPTION "
                + "WHERE ORG_ID = ? AND LOWER(NAME) = LOWER(?) AND STATUS <> " + SQL_SUBSCRIPTION_DELETED;
    }

    public String getAddSubscriptionTopicQuery() {
        return "INSERT INTO SUBSCRIPTION_TOPIC (ORG_ID, SUBSCRIPTION_ID, TOPIC_ID) VALUES (?, ?, ?)";
    }

    public String getSubscriptionTopicsByIdsQuery(int count) {
        return "SELECT st.ORG_ID, st.SUBSCRIPTION_ID, t.TOPIC_ID, t.NAME FROM SUBSCRIPTION_TOPIC st "
                + "JOIN TOPIC t ON t.TOPIC_ID = st.TOPIC_ID AND t.ORG_ID = st.ORG_ID "
                + "WHERE st.SUBSCRIPTION_ID IN (" + String.join(",", Collections.nCopies(count, "?"))
                + ") ORDER BY st.SUBSCRIPTION_ID, t.TOPIC_ID";
    }

    public String getAddSubscriptionPurposesQuery() {
        return "INSERT INTO SUBSCRIPTION_PURPOSE (SUBSCRIPTION_ID, ORG_ID, PURPOSE_NAME) VALUES (?, ?, ?)";
    }

    public String getGetSubscriptionByIdQuery() {
        return "SELECT SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, PURPOSE_FILTER_MODE, PURPOSE_SET_HASH, DELIVERY_MODE, "
                +
                "CALLBACK_URL, SHARED_SECRET, STATUS, CREATED_AT, UPDATED_AT " +
                "FROM SUBSCRIPTION WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ?";
    }

    public String getLockSubscriptionsForTopicsQuery(int count) {
        return "SELECT SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, PURPOSE_FILTER_MODE, PURPOSE_SET_HASH, DELIVERY_MODE, "
                + "CALLBACK_URL, SHARED_SECRET, STATUS, CREATED_AT, UPDATED_AT "
                + "FROM SUBSCRIPTION s WHERE ORG_ID = ? AND GROUP_ID = ? AND EXISTS (SELECT 1 FROM SUBSCRIPTION_TOPIC st "
                + "WHERE st.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND st.ORG_ID = s.ORG_ID AND st.TOPIC_ID IN ("
                + String.join(",", Collections.nCopies(count, "?")) + ")) "
                + "AND STATUS IN (" + SQL_SUBSCRIPTION_ACTIVE + ", " + SQL_SUBSCRIPTION_PENDING + ", "
                + SQL_SUBSCRIPTION_STALE + ") ORDER BY SUBSCRIPTION_ID FOR UPDATE";
    }

    public String getGetTopicStatusForSubscriptionQuery() {
        return "SELECT STATUS FROM TOPIC WHERE TOPIC_ID = ? AND ORG_ID = ?";
    }

    public String getUpdateSubscriptionStatusQuery() {
        return "UPDATE SUBSCRIPTION SET STATUS = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ?";
    }

    public String getUpdateSubscriptionStatusGuardedQuery() {
        return "UPDATE SUBSCRIPTION SET STATUS = ?, UPDATED_AT = CURRENT_TIMESTAMP WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ? AND STATUS = ?";
    }

    /**
     * Atomically soft-deletes a subscription if it has no pending or in-flight
     * deliveries.
     * <p>
     * <b>Parameter binding order (caller must bind all five in sequence):</b>
     * <ol>
     * <li>SUBSCRIPTION_ID (main WHERE)</li>
     * <li>ORG_ID</li>
     * <li>STATUS (expected current status guard)</li>
     * <li>SUBSCRIPTION_ID (NOT EXISTS WEBHOOK_DELIVERY sub-query)</li>
     * <li>SUBSCRIPTION_ID (NOT EXISTS POLL_DELIVERY sub-query)</li>
     * </ol>
     */
    public String getDeleteSubscriptionAtomicQuery() {
        return "UPDATE SUBSCRIPTION SET STATUS = " + SQL_SUBSCRIPTION_DELETED + ", UPDATED_AT = CURRENT_TIMESTAMP " +
                "WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ? AND STATUS = ? " +
                "AND NOT EXISTS (SELECT 1 FROM WEBHOOK_DELIVERY WHERE SUBSCRIPTION_ID = ? AND STATUS IN ("
                + SQL_DELIVERY_PENDING + ", " + SQL_DELIVERY_IN_FLIGHT + ")) "
                +
                "AND NOT EXISTS (SELECT 1 FROM POLL_DELIVERY WHERE SUBSCRIPTION_ID = ? AND STATUS = "
                + SQL_POLL_PENDING + ")";
    }

    public String getLockSubscriptionForDeleteQuery() {
        return "UPDATE SUBSCRIPTION SET UPDATED_AT = UPDATED_AT " +
                "WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ? AND STATUS = ?";
    }

    public String getLockSubscriptionForVerificationQuery() {
        return "UPDATE SUBSCRIPTION SET UPDATED_AT = UPDATED_AT " +
                "WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ? AND STATUS = ? AND DELIVERY_MODE = "
                + SQL_WEBHOOK_MODE;
    }

    /**
     * Returns all subscriptions for an org/topic that are in a live state
     * (active, pending, stale). Used by duplicate-check logic so that a second
     * overlapping subscription cannot be created while the first is still pending
     * webhook verification or has a stale verification.
     */
    public String getGetLiveSubscriptionsByOrgAndTopicQuery() {
        return "SELECT SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, PURPOSE_FILTER_MODE, PURPOSE_SET_HASH, DELIVERY_MODE, "
                +
                "CALLBACK_URL, SHARED_SECRET, STATUS, CREATED_AT, UPDATED_AT " +
                "FROM SUBSCRIPTION s WHERE ORG_ID = ? AND EXISTS (SELECT 1 FROM SUBSCRIPTION_TOPIC st WHERE st.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND st.ORG_ID = s.ORG_ID AND st.TOPIC_ID = ?) " +
                "AND STATUS IN (" + SQL_SUBSCRIPTION_ACTIVE + ", " + SQL_SUBSCRIPTION_PENDING + ", "
                + SQL_SUBSCRIPTION_STALE + ")";
    }

    public String getGetLiveSubscriptionsByOrgAndTopicsQuery(int count) {
        return "SELECT SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, PURPOSE_FILTER_MODE, PURPOSE_SET_HASH, DELIVERY_MODE, "
                + "CALLBACK_URL, SHARED_SECRET, STATUS, CREATED_AT, UPDATED_AT "
                + "FROM SUBSCRIPTION s WHERE ORG_ID = ? AND EXISTS (SELECT 1 FROM SUBSCRIPTION_TOPIC st "
                + "WHERE st.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND st.ORG_ID = s.ORG_ID AND st.TOPIC_ID IN ("
                + String.join(",", Collections.nCopies(count, "?")) + ")) "
                + "AND STATUS IN (" + SQL_SUBSCRIPTION_ACTIVE + ", " + SQL_SUBSCRIPTION_PENDING + ", "
                + SQL_SUBSCRIPTION_STALE + ")";
    }

    public String getActiveSubscriptionsForFanOutQuery() {
        return "SELECT SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, PURPOSE_FILTER_MODE, PURPOSE_SET_HASH, " +
                "DELIVERY_MODE, CALLBACK_URL, SHARED_SECRET, STATUS, CREATED_AT, UPDATED_AT " +
                "FROM SUBSCRIPTION s WHERE ORG_ID = ? AND EXISTS (SELECT 1 FROM SUBSCRIPTION_TOPIC st WHERE st.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND st.ORG_ID = s.ORG_ID AND st.TOPIC_ID = ?) AND STATUS = " + SQL_SUBSCRIPTION_ACTIVE +
                " ORDER BY SUBSCRIPTION_ID FOR UPDATE";
    }

    public String getCountActiveSubscriptionsForTopicQuery() {
        return "SELECT COUNT(*) FROM SUBSCRIPTION s WHERE ORG_ID = ? AND EXISTS (SELECT 1 FROM SUBSCRIPTION_TOPIC st WHERE st.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND st.ORG_ID = s.ORG_ID AND st.TOPIC_ID = ?) " +
                "AND STATUS IN (" + SQL_SUBSCRIPTION_ACTIVE + ", " + SQL_SUBSCRIPTION_PENDING + ", "
                + SQL_SUBSCRIPTION_STALE + ")";
    }

    public String getPurposesBySubscriptionIdAndOrgQuery() {
        return "SELECT PURPOSE_NAME FROM SUBSCRIPTION_PURPOSE WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ?";
    }

    public String getGetSubscriptionPurposesByIdsTemplate() {
        return "SELECT SUBSCRIPTION_ID, PURPOSE_NAME FROM SUBSCRIPTION_PURPOSE WHERE ORG_ID = ? AND SUBSCRIPTION_ID IN (%s)";
    }

    public String getHasPendingOrInFlightDeliveriesForSubscriptionQuery() {
        return "SELECT 1 FROM WEBHOOK_DELIVERY WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ? AND STATUS IN (?, ?) "
                +
                "UNION ALL " +
                "SELECT 1 FROM POLL_DELIVERY WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ? AND STATUS = ?";
    }

    // WEBHOOK_DELIVERY Queries
    public String getAddWebhookDeliveryQuery() {
        return "INSERT INTO WEBHOOK_DELIVERY (DELIVERY_ID, ORG_ID, SUBSCRIPTION_ID, EVENT_ID, STATUS, ATTEMPT_COUNT, " +
                "NEXT_RETRY_AT, CREATED_AT, UPDATED_AT, DELIVERED_AT) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    public String getGetWebhookDeliveryByIdAndOrgQuery() {
        return "SELECT DELIVERY_ID, ORG_ID, SUBSCRIPTION_ID, EVENT_ID, STATUS, ATTEMPT_COUNT, NEXT_RETRY_AT, " +
                "CREATED_AT, UPDATED_AT, DELIVERED_AT " +
                "FROM WEBHOOK_DELIVERY " +
                "WHERE DELIVERY_ID = ? AND ORG_ID = ?";
    }

    public String getUpdateWebhookDeliveryStatusQuery() {
        return "UPDATE WEBHOOK_DELIVERY SET STATUS = ?, ATTEMPT_COUNT = ?, NEXT_RETRY_AT = ?, DELIVERED_AT = ?, " +
                "UPDATED_AT = CURRENT_TIMESTAMP WHERE DELIVERY_ID = ? AND STATUS = " + SQL_DELIVERY_IN_FLIGHT;
    }

    public String getReleaseWebhookDeliveryQuery() {
        return "UPDATE WEBHOOK_DELIVERY SET STATUS = " + SQL_DELIVERY_PENDING + ", ATTEMPT_COUNT = ?, NEXT_RETRY_AT = ?, " +
                "UPDATED_AT = CURRENT_TIMESTAMP WHERE DELIVERY_ID = ? AND STATUS = " + SQL_DELIVERY_IN_FLIGHT;
    }

    public String getMarkWebhookDeliveryCompletedQuery() {
        return "UPDATE WEBHOOK_DELIVERY SET STATUS = " + SQL_DELIVERY_COMPLETED + ", UPDATED_AT = CURRENT_TIMESTAMP " +
                "WHERE DELIVERY_ID = ? AND ORG_ID = ? AND STATUS = " + SQL_DELIVERY_DELIVERED;
    }

    // EVENT Queries
    public String getAddEventQuery() {
        return "INSERT INTO EVENT (EVENT_ID, ORG_ID, GROUP_ID, TOPIC_ID, PAYLOAD, CREATED_AT) " +
                "SELECT ?, ?, ?, ?, ?, ? FROM TOPIC " +
                "WHERE TOPIC_ID = ? AND ORG_ID = ? AND STATUS = " + SQL_TOPIC_ACTIVE;
    }

    public String getGetEventByIdQuery() {
        return "SELECT e.EVENT_ID, e.ORG_ID, e.GROUP_ID, e.TOPIC_ID, t.NAME AS TOPIC_NAME, e.PAYLOAD, e.CREATED_AT "
                + "FROM EVENT e LEFT JOIN TOPIC t ON t.TOPIC_ID = e.TOPIC_ID AND t.ORG_ID = e.ORG_ID "
                + "WHERE e.EVENT_ID = ? AND e.ORG_ID = ?";
    }

    public String getAddEventPurposeQuery() {
        return "INSERT INTO EVENT_PURPOSE (EVENT_ID, ORG_ID, PURPOSE_NAME) VALUES (?, ?, ?)";
    }

    public String getGetEventPurposesByOrgQuery() {
        return "SELECT PURPOSE_NAME FROM EVENT_PURPOSE WHERE EVENT_ID = ? AND ORG_ID = ?";
    }

    public String getHasActiveEventsForTopicQuery() {
        return "SELECT 1 FROM EVENT WHERE ORG_ID = ? AND TOPIC_ID = ? LIMIT 1";
    }

    /**
     * Base SELECT for paginated event search/list. The service/builder appends an
     * optional
     * search WHERE clause and the pagination clause; no dialect override is needed.
     */
    public String getListEventsBaseQuery() {
        return "SELECT e.EVENT_ID, e.ORG_ID, e.GROUP_ID, e.TOPIC_ID, t.NAME AS TOPIC_NAME, e.PAYLOAD, e.CREATED_AT, " +
                "((SELECT COUNT(*) FROM WEBHOOK_DELIVERY wd WHERE wd.EVENT_ID = e.EVENT_ID AND wd.ORG_ID = e.ORG_ID) + " +
                "(SELECT COUNT(*) FROM POLL_DELIVERY pd WHERE pd.EVENT_ID = e.EVENT_ID AND pd.ORG_ID = e.ORG_ID)) AS DELIVERIES_COUNT " +
                "FROM EVENT e " +
                "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID " +
                "WHERE e.ORG_ID = ?";
    }

    public String getCountEventsBaseQuery() {
        return "SELECT COUNT(*) FROM EVENT e " +
                "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID " +
                "WHERE e.ORG_ID = ?";
    }

    /**
     * Returns the database-specific expression used for case-insensitive event
     * payload searches.
     */
    public String getEventPayloadSearchExpression() {
        return "LOWER(e.PAYLOAD)";
    }

    public String getGetPurposesByEventIdsTemplate() {
        return "SELECT EVENT_ID, PURPOSE_NAME FROM EVENT_PURPOSE WHERE ORG_ID = ? AND EVENT_ID IN (%s)";
    }

    // The dispatch context pulls the public topic name so the
    // worker
    // can stamp every webhook payload with the topic that fired without an extra
    // DAO call.
    // INNER JOIN on TOPIC is safe because EVENT.TOPIC_ID is NOT NULL (enforced at
    // insert);
    // rows whose EVENT was deleted are still returned with PAYLOAD=NULL, which the
    // worker
    // already filters out via isDeliverable(...).
    private static final String DISPATCH_SELECT = "SELECT d.DELIVERY_ID, d.ORG_ID, d.SUBSCRIPTION_ID, d.EVENT_ID, d.STATUS, " +
            "d.ATTEMPT_COUNT, d.NEXT_RETRY_AT, d.CREATED_AT, d.UPDATED_AT, d.DELIVERED_AT, " +
            "s.GROUP_ID, s.CALLBACK_URL, s.SHARED_SECRET, e.PAYLOAD, " +
            "t.NAME AS TOPIC_NAME ";

    public String getGetPendingWebhookDispatchContextsQuery() {
        return DISPATCH_SELECT +
                "FROM WEBHOOK_DELIVERY d " +
                "JOIN SUBSCRIPTION s ON d.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND d.ORG_ID = s.ORG_ID " +
                "LEFT JOIN EVENT e ON d.EVENT_ID = e.EVENT_ID AND d.ORG_ID = e.ORG_ID " +
                "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID " +
                "WHERE d.STATUS = " + SQL_DELIVERY_PENDING + " AND s.STATUS = " + SQL_SUBSCRIPTION_ACTIVE
                + " AND (d.NEXT_RETRY_AT IS NULL OR d.NEXT_RETRY_AT <= CURRENT_TIMESTAMP) "
                +
                "ORDER BY d.CREATED_AT ASC LIMIT ?";
    }

    public String getGetStuckInFlightWebhookDispatchContextsQuery() {
        return DISPATCH_SELECT +
                "FROM WEBHOOK_DELIVERY d " +
                "JOIN SUBSCRIPTION s ON d.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND d.ORG_ID = s.ORG_ID " +
                "LEFT JOIN EVENT e ON d.EVENT_ID = e.EVENT_ID AND d.ORG_ID = e.ORG_ID " +
                "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID " +
                "WHERE d.STATUS = " + SQL_DELIVERY_IN_FLIGHT + " AND s.STATUS = " + SQL_SUBSCRIPTION_ACTIVE
                + " AND d.UPDATED_AT <= ? " +
                "ORDER BY d.UPDATED_AT ASC LIMIT ?";
    }

    public String getGetWebhookDeliveryDispatchContextQuery() {
        return DISPATCH_SELECT +
                "FROM WEBHOOK_DELIVERY d " +
                "JOIN SUBSCRIPTION s ON d.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND d.ORG_ID = s.ORG_ID " +
                "LEFT JOIN EVENT e ON d.EVENT_ID = e.EVENT_ID AND d.ORG_ID = e.ORG_ID " +
                "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID " +
                "WHERE d.DELIVERY_ID = ? AND d.SUBSCRIPTION_ID = ? AND d.ORG_ID = ? " +
                "AND s.STATUS = " + SQL_SUBSCRIPTION_ACTIVE;
    }

    public String getPrepareManualRetryQuery() {
        return "UPDATE WEBHOOK_DELIVERY SET STATUS = " + SQL_DELIVERY_PENDING +
                ", NEXT_RETRY_AT = CURRENT_TIMESTAMP, UPDATED_AT = CURRENT_TIMESTAMP " +
                "WHERE DELIVERY_ID = ? AND SUBSCRIPTION_ID = ? AND STATUS = " + SQL_DELIVERY_FAILED +
                " AND ATTEMPT_COUNT > ? " +
                "AND EXISTS (SELECT 1 FROM SUBSCRIPTION s WHERE s.SUBSCRIPTION_ID = WEBHOOK_DELIVERY.SUBSCRIPTION_ID " +
                "AND s.ORG_ID = ? AND s.ORG_ID = WEBHOOK_DELIVERY.ORG_ID AND s.STATUS = " + SQL_SUBSCRIPTION_ACTIVE + ")";
    }

    // WEBHOOK_DELIVERY_ACK Queries
    public String getAddWebhookDeliveryAckQuery() {
        return "INSERT INTO WEBHOOK_DELIVERY_ACK (ACK_ID, DELIVERY_ID, ORG_ID, COMPLETED_AT, COMPLETION_STATUS, COMPLETION_EVIDENCE) "
                +
                "VALUES (?, ?, ?, ?, ?, ?)";
    }

    public String getGetWebhookDeliveryAckByDeliveryIdQuery() {
        return "SELECT ACK_ID, DELIVERY_ID, ORG_ID, COMPLETED_AT, COMPLETION_STATUS, COMPLETION_EVIDENCE " +
                "FROM WEBHOOK_DELIVERY_ACK WHERE DELIVERY_ID = ? AND ORG_ID = ?";
    }

    // WEBHOOK_DELIVERY_AUDIT Queries
    public String getAddWebhookDeliveryAuditQuery() {
        return "INSERT INTO WEBHOOK_DELIVERY_AUDIT (AUDIT_ID, EVENT_ID, DELIVERY_ID, ORG_ID, RESPONSE_CODE, CREATED_AT, ATTEMPT_AT) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
    }

    public String getGetWebhookDeliveryAuditsByDeliveryIdQuery() {
        return "SELECT AUDIT_ID, EVENT_ID, DELIVERY_ID, ORG_ID, RESPONSE_CODE, CREATED_AT, ATTEMPT_AT " +
                "FROM WEBHOOK_DELIVERY_AUDIT WHERE DELIVERY_ID = ? AND ORG_ID = ? ORDER BY ATTEMPT_AT ASC";
    }

    // POLL_DELIVERY Queries
    public String getAddPollDeliveryQuery() {
        return "INSERT INTO POLL_DELIVERY (DELIVERY_ID, ORG_ID, SUBSCRIPTION_ID, EVENT_ID, STATUS, ERROR_CODE, ERROR_DETAIL, " +
                "CREATED_AT, COMPLETED_AT) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    public String getGetPollDeliveryByIdAndOrgQuery() {
        return "SELECT DELIVERY_ID, ORG_ID, SUBSCRIPTION_ID, EVENT_ID, STATUS, ERROR_CODE, ERROR_DETAIL, CREATED_AT, COMPLETED_AT " +
                "FROM POLL_DELIVERY " +
                "WHERE DELIVERY_ID = ? AND ORG_ID = ?";
    }

    public String getGetPendingPollDeliveriesBySubscriptionQuery() {
        return "SELECT p.DELIVERY_ID, p.ORG_ID, p.SUBSCRIPTION_ID, p.EVENT_ID, p.STATUS, p.ERROR_CODE, p.ERROR_DETAIL, " +
                "p.CREATED_AT, p.COMPLETED_AT FROM POLL_DELIVERY p " +
                "JOIN SUBSCRIPTION s ON p.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND p.ORG_ID = s.ORG_ID " +
                "WHERE s.ORG_ID = ? AND s.GROUP_ID = ? AND s.SUBSCRIPTION_ID = ? " +
                "AND s.DELIVERY_MODE = " + SQL_POLL_MODE + " AND s.STATUS = " + SQL_SUBSCRIPTION_ACTIVE +
                " AND p.STATUS = " + SQL_POLL_PENDING + " ORDER BY p.CREATED_AT ASC LIMIT ?";
    }

    public String getGetPendingSubscriptionsForRecoveryQuery() {
        return "SELECT SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, PURPOSE_FILTER_MODE, PURPOSE_SET_HASH, DELIVERY_MODE, "
                +
                "CALLBACK_URL, SHARED_SECRET, STATUS, CREATED_AT, UPDATED_AT " +
                "FROM SUBSCRIPTION WHERE STATUS = " + SQL_SUBSCRIPTION_PENDING + " AND DELIVERY_MODE = "
                + SQL_WEBHOOK_MODE + " AND UPDATED_AT <= ?";
    }

    /**
     * Updates a poll delivery status directly by delivery ID.
     * <p>
     * <b>For internal background worker use only.</b> Delivery IDs are UUIDs
     * generated
     * internally and are never user-supplied. No ORG_ID scoping is applied at the
     * query
     * level; tenant isolation is enforced upstream when the delivery context is
     * fetched.
     */
    public String getUpdatePollDeliveryStatusQuery() {
        return "UPDATE POLL_DELIVERY SET STATUS = ?, COMPLETED_AT = ? WHERE DELIVERY_ID = ?";
    }

    public String getUpdatePollDeliveryStatusByDeliveryAndSubscriptionQuery() {
        return "UPDATE POLL_DELIVERY SET STATUS = ?, ERROR_CODE = ?, ERROR_DETAIL = ?, " +
                "COMPLETED_AT = CURRENT_TIMESTAMP WHERE DELIVERY_ID = ? AND STATUS = " + SQL_POLL_PENDING +
                " AND SUBSCRIPTION_ID IN (SELECT SUBSCRIPTION_ID FROM SUBSCRIPTION " +
                "WHERE SUBSCRIPTION_ID = ? AND ORG_ID = ? AND GROUP_ID = ? AND DELIVERY_MODE = " +
                SQL_POLL_MODE + ")";
    }

    /**
     * Atomically claims a poll delivery row by flipping STATUS from 'pending' to
     * 'acknowledged'.
     * <p>
     * <b>For internal background worker use only.</b> No ORG_ID scoping — see
     * {@link #getUpdatePollDeliveryStatusQuery()} for rationale.
     */
    public String getClaimPollDeliveryQuery() {
        return "UPDATE POLL_DELIVERY SET STATUS = " + SQL_POLL_ACKNOWLEDGED + ", COMPLETED_AT = CURRENT_TIMESTAMP " +
                "WHERE DELIVERY_ID = ? AND STATUS = " + SQL_POLL_PENDING;
    }

    /**
     * Atomically claims a pending webhook delivery row by flipping STATUS from
     * {@code 'pending'} to {@code 'in_flight'}.
     * <p>
     * <b>For internal background worker use only.</b> No ORG_ID scoping — the
     * background
     * delivery worker operates across all tenants by design.
     * <p>
     * The {@code STATUS = 'pending'} guard ensures exactly-one-worker semantics: a
     * second
     * concurrent worker calling this method for the same row will find STATUS
     * already
     * {@code 'in_flight'} and the UPDATE will affect 0 rows, so it correctly
     * returns false.
     */
    public String getClaimWebhookDeliveryQuery() {
        return "UPDATE WEBHOOK_DELIVERY SET STATUS = " + SQL_DELIVERY_IN_FLIGHT + ", UPDATED_AT = CURRENT_TIMESTAMP " +
                "WHERE DELIVERY_ID = ? AND STATUS = " + SQL_DELIVERY_PENDING
                + " AND (NEXT_RETRY_AT IS NULL OR NEXT_RETRY_AT <= CURRENT_TIMESTAMP)";
    }

    /**
     * Atomically reclaims a <em>stuck</em> in-flight webhook delivery row whose
     * {@code UPDATED_AT} is older than the supplied cutoff timestamp.
     * <p>
     * A stuck row is one whose worker crashed (or was interrupted) after calling
     * {@link #getClaimWebhookDeliveryQuery()} but before releasing the row. This
     * guard
     * uses {@code UPDATED_AT <= ?} rather than {@code STATUS = 'in_flight'} alone
     * so that
     * a row whose timestamp was just refreshed by an <em>active</em> worker is
     * never
     * double-claimed.
     */
    public String getClaimStuckWebhookDeliveryQuery() {
        return "UPDATE WEBHOOK_DELIVERY SET STATUS = " + SQL_DELIVERY_IN_FLIGHT + ", UPDATED_AT = CURRENT_TIMESTAMP " +
                "WHERE DELIVERY_ID = ? AND STATUS = " + SQL_DELIVERY_IN_FLIGHT + " AND UPDATED_AT <= ?";
    }

    public String getUpdatePollDeliveryStatusGuardedQuery() {
        return "UPDATE POLL_DELIVERY SET STATUS = ?, COMPLETED_AT = ? WHERE DELIVERY_ID = ? AND STATUS = ?";
    }

    // ORG_DELIVERY Queries (UNION BASE)
    public String getGetOrgDeliveriesUnionBaseQuery() {
        return "SELECT d.DELIVERY_ID, d.EVENT_ID, d.SUBSCRIPTION_ID, e.GROUP_ID AS GROUP_ID, t.NAME AS TOPIC_NAME, d.STATUS AS CURRENT_STATUS, '"
                + DeliveryMode.WEBHOOK.getValue() + "' AS DELIVERY_MODE, "
                + "e.CREATED_AT AS OCCURRED_AT, d.CREATED_AT AS DELIVERY_CREATED_AT, e.PAYLOAD AS PAYLOAD, "
                + "d.NEXT_RETRY_AT AS NEXT_RETRY_AT, d.ATTEMPT_COUNT AS ATTEMPT_COUNT, s.STATUS AS SUBSCRIPTION_STATUS, "
                + "a.COMPLETION_STATUS AS COMPLETION_STATUS, a.COMPLETION_EVIDENCE AS COMPLETION_EVIDENCE, "
                + "NULL AS ERROR_CODE, NULL AS ERROR_DETAIL " +
                "FROM WEBHOOK_DELIVERY d " +
                "JOIN EVENT e ON d.EVENT_ID = e.EVENT_ID AND d.ORG_ID = e.ORG_ID " +
                "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID " +
                "JOIN SUBSCRIPTION s ON d.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND d.ORG_ID = s.ORG_ID " +
                "LEFT JOIN WEBHOOK_DELIVERY_ACK a ON a.DELIVERY_ID = d.DELIVERY_ID AND a.ORG_ID = d.ORG_ID " +
                "WHERE d.ORG_ID = ? " +
                "UNION ALL " +
                "SELECT p.DELIVERY_ID, p.EVENT_ID, p.SUBSCRIPTION_ID, e.GROUP_ID AS GROUP_ID, t.NAME AS TOPIC_NAME, p.STATUS AS CURRENT_STATUS, '"
                + DeliveryMode.POLL.getValue() + "' AS DELIVERY_MODE, "
                + "e.CREATED_AT AS OCCURRED_AT, p.CREATED_AT AS DELIVERY_CREATED_AT, e.PAYLOAD AS PAYLOAD, "
                + "NULL AS NEXT_RETRY_AT, 0 AS ATTEMPT_COUNT, s.STATUS AS SUBSCRIPTION_STATUS, "
                + "NULL AS COMPLETION_STATUS, NULL AS COMPLETION_EVIDENCE, "
                + "p.ERROR_CODE AS ERROR_CODE, p.ERROR_DETAIL AS ERROR_DETAIL " +
                "FROM POLL_DELIVERY p " +
                "JOIN EVENT e ON p.EVENT_ID = e.EVENT_ID AND p.ORG_ID = e.ORG_ID " +
                "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID " +
                "JOIN SUBSCRIPTION s ON p.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND p.ORG_ID = s.ORG_ID " +
                "WHERE p.ORG_ID = ?";
    }

    public String getGetSubscriptionDeliveriesUnionBaseQuery() {
        return "SELECT d.DELIVERY_ID, d.EVENT_ID, d.SUBSCRIPTION_ID, e.GROUP_ID AS GROUP_ID, t.NAME AS TOPIC_NAME, d.STATUS AS CURRENT_STATUS, '"
                + DeliveryMode.WEBHOOK.getValue() + "' AS DELIVERY_MODE, "
                + "e.CREATED_AT AS OCCURRED_AT, d.CREATED_AT AS DELIVERY_CREATED_AT, e.PAYLOAD, "
                + "d.NEXT_RETRY_AT AS NEXT_RETRY_AT, d.ATTEMPT_COUNT AS ATTEMPT_COUNT, s.STATUS AS SUBSCRIPTION_STATUS, "
                + "a.COMPLETION_STATUS AS COMPLETION_STATUS, a.COMPLETION_EVIDENCE AS COMPLETION_EVIDENCE, "
                + "NULL AS ERROR_CODE, NULL AS ERROR_DETAIL "
                + "FROM WEBHOOK_DELIVERY d "
                + "JOIN EVENT e ON d.EVENT_ID = e.EVENT_ID AND d.ORG_ID = e.ORG_ID "
                + "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID "
                + "JOIN SUBSCRIPTION s ON d.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND d.ORG_ID = s.ORG_ID "
                + "LEFT JOIN WEBHOOK_DELIVERY_ACK a ON a.DELIVERY_ID = d.DELIVERY_ID AND a.ORG_ID = d.ORG_ID "
                + "WHERE d.SUBSCRIPTION_ID = ? AND d.ORG_ID = ? "
                + "UNION ALL "
                + "SELECT p.DELIVERY_ID, p.EVENT_ID, p.SUBSCRIPTION_ID, e.GROUP_ID AS GROUP_ID, t.NAME AS TOPIC_NAME, p.STATUS AS CURRENT_STATUS, '"
                + DeliveryMode.POLL.getValue() + "' AS DELIVERY_MODE, "
                + "e.CREATED_AT AS OCCURRED_AT, p.CREATED_AT AS DELIVERY_CREATED_AT, e.PAYLOAD, "
                + "NULL AS NEXT_RETRY_AT, 0 AS ATTEMPT_COUNT, s.STATUS AS SUBSCRIPTION_STATUS, "
                + "NULL AS COMPLETION_STATUS, NULL AS COMPLETION_EVIDENCE, "
                + "p.ERROR_CODE AS ERROR_CODE, p.ERROR_DETAIL AS ERROR_DETAIL "
                + "FROM POLL_DELIVERY p "
                + "JOIN EVENT e ON p.EVENT_ID = e.EVENT_ID AND p.ORG_ID = e.ORG_ID "
                + "JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID "
                + "JOIN SUBSCRIPTION s ON p.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND p.ORG_ID = s.ORG_ID "
                + "WHERE p.SUBSCRIPTION_ID = ? AND p.ORG_ID = ?";
    }

    public String getGetSubscriptionDeliveryByIdQuery() {
        return "SELECT d.DELIVERY_ID, d.EVENT_ID, d.SUBSCRIPTION_ID, e.GROUP_ID AS GROUP_ID, t.NAME AS TOPIC_NAME, d.STATUS AS CURRENT_STATUS, '"
                + DeliveryMode.WEBHOOK.getValue() + "' AS DELIVERY_MODE, "
                + "e.CREATED_AT AS OCCURRED_AT, d.CREATED_AT AS DELIVERY_CREATED_AT, e.PAYLOAD AS PAYLOAD "
                + "FROM WEBHOOK_DELIVERY d JOIN EVENT e ON d.EVENT_ID = e.EVENT_ID AND d.ORG_ID = e.ORG_ID JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID JOIN SUBSCRIPTION s ON d.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND d.ORG_ID = s.ORG_ID WHERE d.SUBSCRIPTION_ID = ? AND d.DELIVERY_ID = ? AND d.ORG_ID = ? "
                + "UNION ALL "
                + "SELECT p.DELIVERY_ID, p.EVENT_ID, p.SUBSCRIPTION_ID, e.GROUP_ID AS GROUP_ID, t.NAME AS TOPIC_NAME, p.STATUS AS CURRENT_STATUS, '"
                + DeliveryMode.POLL.getValue() + "' AS DELIVERY_MODE, "
                + "e.CREATED_AT AS OCCURRED_AT, p.CREATED_AT AS DELIVERY_CREATED_AT, e.PAYLOAD AS PAYLOAD "
                + "FROM POLL_DELIVERY p JOIN EVENT e ON p.EVENT_ID = e.EVENT_ID AND p.ORG_ID = e.ORG_ID JOIN TOPIC t ON e.TOPIC_ID = t.TOPIC_ID JOIN SUBSCRIPTION s ON p.SUBSCRIPTION_ID = s.SUBSCRIPTION_ID AND p.ORG_ID = s.ORG_ID WHERE p.SUBSCRIPTION_ID = ? AND p.DELIVERY_ID = ? AND p.ORG_ID = ?";
    }

    public String getGetOrgDeliveryByIdQuery() {
        return "SELECT * FROM (" + getGetOrgDeliveriesUnionBaseQuery() + ") AS u WHERE DELIVERY_ID = ?";
    }

    public String getPaginationClause(String orderByColumn) {
        if (orderByColumn != null && !orderByColumn.matches("^[a-zA-Z0-9_.,\\s]+$")) {
            throw new IllegalArgumentException("Invalid sort column: " + orderByColumn);
        }
        return " ORDER BY " + orderByColumn + " LIMIT ? OFFSET ?";
    }
}
