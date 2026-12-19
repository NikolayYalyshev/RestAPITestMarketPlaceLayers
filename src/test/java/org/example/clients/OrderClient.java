package org.example.clients;

import io.restassured.response.Response;
import org.example.core.RestClient;

import java.util.Map;
public class OrderClient extends RestClient {

    public Response addOrderUser(String token, Map<String, Object> fields) {
        return givenOrder(token)
                .body(fields)
                .when()
                .post("");
    }

    public Response getUserOrders(String userId, String token) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .when()
                .get("{user_id}/orders");
    }

    public Response getUserOrderById(String orderId, String token) {
        return givenOrder(token)
                .pathParam("order_id", orderId)
                .when()
                .get("{order_id}");
    }

    public Response deleteOrderById(String orderId, String token) {
        return givenOrder(token)
                .pathParam("order_id", orderId)
                .when()
                .delete("{order_id}");
    }

    public Response cancelOrderUser(String token, String orderId) {
        return givenOrder(token)
                .pathParam("order_id", orderId)
                .when()
                .post("{order_id}/cancel");
    }


    public Response statusOrderUser(String token, String orderId, Map<String, Object> fields) {
        return givenOrder(token)
                .pathParam("order_id", orderId)
                .body(fields)
                .when()
                .post("{order_id}/status");
    }
}
