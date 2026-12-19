package org.example.clients;

import io.restassured.response.Response;
import org.example.core.RestClient;


import java.util.Map;
public class CartClient extends RestClient {

    public Response addItemInCart(String userId, String token, Map<String, Object> fields) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .body(fields)
                .when()
                .post("{user_id}/cart/items");
    }

    public Response getCarts(String userId, String token) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .when()
                .get("{user_id}/cart");
    }


    public Response deleteItem(String userId, String token, String productId) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .pathParam("product_id", productId)
                .when()
                .delete("{user_id}/cart/items/{product_id}");
    }

    public Response deleteItems(String userId, String token) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .when()
                .delete("{user_id}/cart");
    }


    public Response addPromoInCart(String userId, String token, Map<String, Object> fields) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .body(fields)
                .when()
                .post("{user_id}/cart/promocode");
    }


    public Response deletePromoInCart(String userId, String token) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .when()
                .delete("{user_id}/cart/promocode");
    }


    public Response addItemWithoutToken(String userId, Map<String, Object> fields) {
        return givenLoginWithoutToken()
                .pathParam("user_id", userId)
                .body(fields)
                .when()
                .post("{user_id}/cart/items");
    }
}
