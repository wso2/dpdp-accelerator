package org.wso2.dpdp.accelerator.event.notifications.endpoint.api;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.wso2.dpdp.accelerator.event.notifications.endpoint.api.v1.SubscriptionEndpoint;
import org.wso2.dpdp.accelerator.event.notifications.endpoint.api.v1.TopicEndpoint;
import org.wso2.dpdp.accelerator.event.notifications.endpoint.handler.SubscriptionHandler;
import org.wso2.dpdp.accelerator.event.notifications.endpoint.handler.TopicHandler;
import org.wso2.dpdp.accelerator.event.notifications.service.dto.SubscriptionDTO;
import org.wso2.dpdp.accelerator.event.notifications.service.dto.SubscriptionEventHistoryDTO;
import org.wso2.dpdp.accelerator.event.notifications.service.dto.TopicDTO;
import org.wso2.dpdp.accelerator.event.notifications.service.model.PaginatedResult;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class TopicAndSubscriptionEndpointTest {

    @Mock private TopicHandler topicHandler;
    @Mock private SubscriptionHandler subscriptionHandler;
    private TopicEndpoint topicEndpoint;
    private SubscriptionEndpoint subscriptionEndpoint;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        topicEndpoint = new TopicEndpoint(topicHandler, () -> "org-1");
        subscriptionEndpoint = new SubscriptionEndpoint(subscriptionHandler, () -> "org-1");
    }

    @Test
    public void topicOperationsForwardTenantAndReturnExpectedStatuses() {
        TopicDTO topic = new TopicDTO();
        PaginatedResult<TopicDTO> page = new PaginatedResult<>(Collections.singletonList(topic), 1);
        when(topicHandler.createTopic(eq("org-1"), any())).thenReturn(topic);
        when(topicHandler.listTopics("org-1", "active", "search", 20, 0, "name")).thenReturn(page);
        when(topicHandler.deleteTopic("org-1", "topic-1")).thenReturn(topic);

        assertEquals(topicEndpoint.createTopic(new org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.TopicCreateRequest().name(topic.getName())).getStatus(), 201);
        assertJsonEquals(topicEndpoint.listTopics("active", "search", 20, 0, "name").getEntity(), page);
        assertEquals(topicEndpoint.deleteTopic("topic-1").getStatus(), 200);
        verify(topicHandler).deleteTopic("org-1", "topic-1");

        TopicDTO deletedTopic = new TopicDTO("topic-2", "deleted-name", "desc", "deleted", "user");
        when(topicHandler.deleteTopic("org-1", "topic-2")).thenReturn(deletedTopic);
        when(topicHandler.listTopics("org-1", "deleted", null, 20, 0, null))
                .thenReturn(new PaginatedResult<>(Collections.singletonList(deletedTopic), 1));
        org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.Topic deleteBody =
                (org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.Topic)
                        topicEndpoint.deleteTopic("topic-2").getEntity();
        assertEquals(deleteBody.getStatus(),
                org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.TopicStatus.DEREGISTERED);
        org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.TopicPage listBody =
                (org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.TopicPage)
                        topicEndpoint.listTopics("deregistered", null, 20, 0, null).getEntity();
        assertEquals(listBody.getItems().get(0).getStatus(),
                org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.TopicStatus.DEREGISTERED);
    }

    @Test
    public void subscriptionOperationsForwardTenantAndReturnOk() {
        SubscriptionDTO subscription = new SubscriptionDTO();
        subscription.setName("sub-name");
        PaginatedResult<SubscriptionDTO> page = new PaginatedResult<>(Collections.singletonList(subscription), 1);
        SubscriptionEventHistoryDTO history = new SubscriptionEventHistoryDTO();
        history.setSubscriptionId("sub-1");
        when(subscriptionHandler.createSubscription(eq("org-1"), any())).thenReturn(subscription);
        when(subscriptionHandler.listSubscriptions("org-1", "active", "marketing", "search", 20, 0, "createdAt"))
                .thenReturn(page);
        when(subscriptionHandler.getSubscription("org-1", "sub-1")).thenReturn(subscription);
        when(subscriptionHandler.deleteSubscription("org-1", "sub-1")).thenReturn(subscription);
        when(subscriptionHandler.retryVerification("org-1", "sub-1")).thenReturn(subscription);
        when(subscriptionHandler.getSubscriptionEventHistory("org-1", "sub-1", "delivery-1")).thenReturn(history);
        when(subscriptionHandler.retryDelivery("org-1", "sub-1", "delivery-1")).thenReturn(history);

        assertEquals(subscriptionEndpoint.createSubscription(new org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.SubscriptionCreateRequest().name("sub-name").topic(subscription.getTopic())).getStatus(), 201);
        assertJsonEquals(subscriptionEndpoint.listSubscriptions("active", "marketing", "search", 20, 0, "createdAt").getEntity(), page);
        assertJsonEquals(subscriptionEndpoint.getSubscription("sub-1").getEntity(), subscription);
        assertJsonEquals(subscriptionEndpoint.deleteSubscription("sub-1").getEntity(), subscription);
        assertJsonEquals(subscriptionEndpoint.retryVerification("sub-1").getEntity(), subscription);
        com.fasterxml.jackson.databind.ObjectMapper historyJson = new com.fasterxml.jackson.databind.ObjectMapper();
        com.fasterxml.jackson.databind.node.ObjectNode historyExpected =
                (com.fasterxml.jackson.databind.node.ObjectNode) historyJson.valueToTree(history);
        org.testng.Assert.assertTrue(historyExpected.hasNonNull("subscriptionId"), "fixture must set a non-null subscriptionId");
        historyExpected.remove("subscriptionId");
        com.fasterxml.jackson.databind.JsonNode historyBody = historyJson.valueToTree(
                subscriptionEndpoint.getSubscriptionEventHistory("sub-1", "delivery-1").getEntity());
        assertEquals((Object) historyBody, (Object) historyExpected);
        org.testng.Assert.assertFalse(historyBody.has("subscriptionId"));
        javax.ws.rs.core.Response retry = subscriptionEndpoint.retryDelivery("sub-1", "delivery-1");
        assertEquals(retry.getStatus(), 202);
        assertEquals(retry.getEntity().getClass(),
                org.wso2.dpdp.accelerator.event.notifications.endpoint.v1.dto.DeliveryHistory.class);
        assertEquals((Object) historyJson.valueToTree(retry.getEntity()), (Object) historyExpected);
    }
    private static void assertJsonEquals(Object actual, Object expected) {
        com.fasterxml.jackson.databind.ObjectMapper json = new com.fasterxml.jackson.databind.ObjectMapper();
        assertEquals((Object) json.valueToTree(actual), (Object) json.valueToTree(expected));
        org.testng.Assert.assertTrue(actual.getClass().getPackage().getName().endsWith(".endpoint.v1.dto"));
    }
}
