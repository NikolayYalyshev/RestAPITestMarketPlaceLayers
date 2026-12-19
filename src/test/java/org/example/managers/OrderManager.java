package org.example.managers;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.example.clients.OrderClient;
import org.example.core.APISpec;
import org.example.models.order.OrderRootResponseDto;

import java.util.Map;

public class OrderManager {

    private final OrderClient orderClient = new OrderClient();

    @Step("Отправка запроса создания заказа пользователем")
    public ValidatableResponse addOrderUser(String token, Map<String, Object> fields, int recSpec){
        return orderClient.addOrderUser(token, fields)
                .then()
                .spec(APISpec.responseSpec(recSpec));
    }

    @Step("Отправка запроса получения всех заказов одного пользователя {userId}")
    public ValidatableResponse getUserOrders(String userId, String token, int recSpec) {
        return orderClient.getUserOrders(userId, token)
                .then()
                .spec(APISpec.responseSpec(recSpec));
    }

    @Step("Отправка запроса получения определенного заказа пользователя")
    public ValidatableResponse getUserOrderById(String orderId, String token, int recSpec) {
        return orderClient.getUserOrderById(orderId, token)
                .then()
                .spec(APISpec.responseSpec(recSpec));
    }

    @Step("Удаление заказа пользователя")
    public ValidatableResponse deleteOrderById(String orderId, String token, int recSpec) {
        return orderClient.deleteOrderById(orderId, token)
                .then()
                .spec(APISpec.responseSpec(recSpec));
    }

    @Step("Отправка запроса отмены заказа пользователем")
    public OrderRootResponseDto cancelOrderUser(String token, String orderId) {
        return orderClient.cancelOrderUser(token, orderId)
                .then()
                .log().all()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(OrderRootResponseDto.class);
    }

    @Step("Отправка запроса смены статуса заказа пользователем")
    public OrderRootResponseDto statusOrderUser(String token, String orderId, Map<String, Object> fields) {
        return orderClient.statusOrderUser(token, orderId, fields)
                .then()
                .log().all()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(OrderRootResponseDto.class);
    }
}
