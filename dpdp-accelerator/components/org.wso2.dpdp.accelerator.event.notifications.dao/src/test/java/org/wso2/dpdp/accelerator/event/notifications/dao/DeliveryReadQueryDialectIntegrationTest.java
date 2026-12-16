/*
 * Copyright (c) 2026, WSO2 LLC. (https://www.wso2.com).
 *
 * WSO2 LLC. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package org.wso2.dpdp.accelerator.event.notifications.dao;

import org.h2.tools.RunScript;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testng.SkipException;
import org.testng.annotations.Test;
import org.wso2.dpdp.accelerator.event.notifications.dao.impl.DeliveryDAOImpl;
import org.wso2.dpdp.accelerator.event.notifications.dao.impl.EventDAOImpl;
import org.wso2.dpdp.accelerator.event.notifications.dao.model.SubscriptionDeliverySummary;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;

/**
 * Runs the delivery-list and event-by-id reads against the shipped schema of every supported database, so a
 * query that only H2 accepts fails here rather than on a customer's MySQL or PostgreSQL server.
 */
public class DeliveryReadQueryDialectIntegrationTest {

    private static final String SCRIPT_DIR =
            "accelerators/dpdp-is/carbon-home/dbscripts/dpdp-accelerator/event-notification/";

    @Test
    public void h2ReadsCarryTopicAndDeliveryState() throws Exception {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:h2:mem:delivery_read_dialect_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
                Reader schema = Files.newBufferedReader(findScript("h2.sql"), StandardCharsets.UTF_8)) {
            RunScript.execute(connection, schema);
            seedAndVerify(connection);
        }
    }

    @Test(timeOut = 180000)
    public void mysqlReadsCarryTopicAndDeliveryState() throws Exception {
        requireDocker();
        try (MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0.36")) {
            mysql.start();
            String url = mysql.getJdbcUrl() + (mysql.getJdbcUrl().contains("?") ? "&" : "?")
                    + "allowMultiQueries=true";
            try (Connection connection = DriverManager.getConnection(url, mysql.getUsername(),
                    mysql.getPassword())) {
                runWholeScript(connection, "mysql.sql");
                seedAndVerify(connection);
            }
        }
    }

    @Test(timeOut = 180000)
    public void postgresReadsCarryTopicAndDeliveryState() throws Exception {
        requireDocker();
        try (PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.2-alpine")) {
            postgres.start();
            try (Connection connection = DriverManager.getConnection(postgres.getJdbcUrl(),
                    postgres.getUsername(), postgres.getPassword())) {
                // pgjdbc runs parameterless multi-statement text, including the script's $$ blocks, as one call.
                runWholeScript(connection, "postgresql.sql");
                seedAndVerify(connection);
            }
        }
    }

    private void seedAndVerify(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO TOPIC (TOPIC_ID, ORG_ID, NAME, STATUS, INITIATED_BY) "
                    + "VALUES ('topic-1', 'org-1', 'orders.updated', 'active', 'USER')");
            statement.executeUpdate(subscription("sub-w", "webhook"));
            statement.executeUpdate(subscription("sub-p", "poll"));
            for (String eventId : new String[] {"event-1", "event-2", "event-3"}) {
                statement.executeUpdate("INSERT INTO EVENT (EVENT_ID, ORG_ID, GROUP_ID, TOPIC_ID, PAYLOAD) "
                        + "VALUES ('" + eventId + "', 'org-1', 'group-1', 'topic-1', '{}')");
            }
            statement.executeUpdate(webhook("w-failed", "event-1", "failed", 4, "NULL"));
            statement.executeUpdate(webhook("w-retry", "event-2", "pending", 1,
                    "TIMESTAMP '2030-01-01 00:00:00'"));
            statement.executeUpdate(webhook("w-acked", "event-3", "completed", 1, "NULL"));
            statement.executeUpdate("INSERT INTO WEBHOOK_DELIVERY_ACK (ACK_ID, DELIVERY_ID, ORG_ID, COMPLETED_AT, "
                    + "COMPLETION_STATUS, COMPLETION_EVIDENCE) VALUES ('ack-1', 'w-acked', 'org-1', "
                    + "CURRENT_TIMESTAMP, 'partial', 'https://example.com/evidence')");
            statement.executeUpdate("INSERT INTO POLL_DELIVERY (DELIVERY_ID, ORG_ID, SUBSCRIPTION_ID, EVENT_ID, "
                    + "STATUS, ERROR_CODE, ERROR_DETAIL) VALUES ('p-err', 'org-1', 'sub-p', 'event-1', 'err', 'E1', "
                    + "'bad payload')");
        }

        assertEquals(new EventDAOImpl().getEventById(connection, "event-1", "org-1").get().getTopic(),
                "orders.updated");

        DeliveryDAOImpl deliveries = new DeliveryDAOImpl();
        int[] total = new int[1];
        Map<String, SubscriptionDeliverySummary> org = byId(
                deliveries.listOrgDeliveries(connection, "org-1", null, null, null, null, null, 10, 0, total));
        assertEquals(total[0], 4);
        assertEquals(org.keySet().size(), 4);
        verifyRows(org);

        Map<String, SubscriptionDeliverySummary> subscription = byId(
                deliveries.listSubscriptionDeliveries(connection, "org-1", "sub-w", 10, 0, total));
        assertEquals(total[0], 3);
        assertEquals(subscription.keySet().size(), 3);
        verifyRows(subscription);

        Map<String, SubscriptionDeliverySummary> event = byId(
                deliveries.listEventDeliveries(connection, "org-1", "event-1", 10, 0, total));
        assertEquals(total[0], 2);
        assertEquals(event.keySet().size(), 2);
        verifyRows(event);
    }

    private static void verifyRows(Map<String, SubscriptionDeliverySummary> rows) {
        for (SubscriptionDeliverySummary row : rows.values()) {
            assertEquals(row.getSubscriptionStatus(), "active", row.getDeliveryId());
        }
        SubscriptionDeliverySummary failed = rows.get("w-failed");
        if (failed != null) {
            assertEquals(failed.getAttemptCount(), 4);
            assertNull(failed.getNextRetryAt());
            assertNull(failed.getCompletionStatus());
            assertNull(failed.getCompletionEvidence());
            assertNull(failed.getErrorCode());
        }
        SubscriptionDeliverySummary retry = rows.get("w-retry");
        if (retry != null) {
            assertNotNull(retry.getNextRetryAt());
            assertNull(retry.getCompletionStatus());
        }
        SubscriptionDeliverySummary acked = rows.get("w-acked");
        if (acked != null) {
            assertEquals(acked.getCompletionStatus(), "partial");
            assertEquals(acked.getCompletionEvidence(), "https://example.com/evidence");
            assertNull(acked.getNextRetryAt());
        }
        SubscriptionDeliverySummary poll = rows.get("p-err");
        if (poll != null) {
            assertEquals(poll.getErrorCode(), "E1");
            assertEquals(poll.getErrorDetail(), "bad payload");
            assertEquals(poll.getAttemptCount(), 0);
            assertNull(poll.getNextRetryAt());
            assertNull(poll.getCompletionStatus());
        }
        assertFalse(rows.isEmpty());
    }

    private static Map<String, SubscriptionDeliverySummary> byId(List<SubscriptionDeliverySummary> rows) {
        Map<String, SubscriptionDeliverySummary> map = new HashMap<>();
        for (SubscriptionDeliverySummary row : rows) {
            map.put(row.getDeliveryId(), row);
        }
        return map;
    }

    private static String subscription(String id, String mode) {
        return "INSERT INTO SUBSCRIPTION (SUBSCRIPTION_ID, ORG_ID, GROUP_ID, NAME, STATUS, PURPOSE_FILTER_MODE, "
                + "DELIVERY_MODE, CALLBACK_URL, SHARED_SECRET) VALUES ('" + id + "', 'org-1', 'group-1', '" + id
                + "', 'active', 'all', '" + mode + "', 'https://example.com/cb', 'secret')";
    }

    private static String webhook(String id, String eventId, String status, int attempts, String nextRetryAt) {
        return "INSERT INTO WEBHOOK_DELIVERY (DELIVERY_ID, ORG_ID, SUBSCRIPTION_ID, EVENT_ID, STATUS, "
                + "ATTEMPT_COUNT, NEXT_RETRY_AT) VALUES ('" + id + "', 'org-1', 'sub-w', '" + eventId + "', '"
                + status + "', " + attempts + ", " + nextRetryAt + ")";
    }

    private static void runWholeScript(Connection connection, String script) throws Exception {
        String sql = new String(Files.readAllBytes(findScript(script)), StandardCharsets.UTF_8);
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static Path findScript(String name) {
        Path current = Paths.get("").toAbsolutePath();
        while (current != null) {
            Path candidate = current.resolve(SCRIPT_DIR + name);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Cannot find " + SCRIPT_DIR + name);
    }

    private static void requireDocker() {
        if (!DockerClientFactory.instance().isDockerAvailable()) {
            throw new SkipException("Docker is required for MySQL/PostgreSQL integration tests.");
        }
    }
}
