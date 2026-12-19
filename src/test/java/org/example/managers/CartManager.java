package org.example.managers;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.example.clients.CartClient;
import org.example.core.APISpec;
import org.example.models.cart.CartResponseDto;
import org.example.models.cart.ErrorCartDto;

import java.util.Map;


public class CartManager {

    private final CartClient cartClient = new CartClient();

    @Step("Отправка API запроса для добавления товара пользователю в карзину")
    public CartResponseDto addItemInCart(String userId, String token, Map<String, Object> fields){
        return addItemInCart(userId, token, fields, 200, CartResponseDto.class);
    }

    @Step("Отправка API запроса для добавления товара пользователю в карзину")
    public <T> T addItemInCart(String userId, String token, Map<String, Object> fields, int expectedStatus, Class<T> responseType) {
        return cartClient.addItemInCart(userId, token, fields)
                .then()
                .spec(APISpec.responseSpec(expectedStatus))
                .extract()
                .as(responseType);
    }

    @Step("Отправка API запроса для получения товар пользователя добавленных в карзину")
    public CartResponseDto getCarts(String userId, String token) {
        return cartClient.getCarts(userId, token)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(CartResponseDto.class);
    }

    @Step("Отправка API запроса для удаления товара {productId} пользователя из корзины")
    public CartResponseDto deleteItem(String userId, String token, String productId){
        return cartClient.deleteItem(userId, token, productId)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(CartResponseDto.class);
    }

    @Step("Отправка API запроса для удаления всех товаров пользователя из корзины")
    public CartResponseDto deleteItems(String userId, String token){
        return cartClient.deleteItems(userId, token)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(CartResponseDto.class);
    }


    @Step("Отправка API запроса для добавления промокода к товарам")
    public ValidatableResponse addPromoInCart(String userId, String token, Map<String, Object> fields, int expectedStatus) {
        return cartClient.addPromoInCart(userId, token, fields)
                .then()
                .spec(APISpec.responseSpec(expectedStatus));
    }

    @Step("Отправка API запроса для удаления промокода из корзины")
    public CartResponseDto deletePromoInCart(String userId, String token) {
        return cartClient.deletePromoInCart(userId, token)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(CartResponseDto.class);
    }

    @Step("Отправка API запроса для добавления товара пользователю в карзину")
    public ErrorCartDto addItemWithoutToken(String userId, Map<String, Object> fields) {
        return cartClient.addItemWithoutToken(userId, fields)
                .then()
                .spec(APISpec.responseSpec(401))
                .extract()
                .as(ErrorCartDto.class);
    }
}
