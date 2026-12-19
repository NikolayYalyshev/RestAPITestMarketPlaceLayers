package org.example.clients;

import io.restassured.response.Response;
import org.example.core.RestClient;
import org.example.models.user.LoginRequestDto;
import org.example.models.user.RegisterRequestDto;



public class UserClient extends RestClient {

    public Response registerUser(RegisterRequestDto body) {
        return givenLoginWithoutToken()
                .body(body)
                .when()
                .post("register");
    }

    public Response getToken(LoginRequestDto body){
        return givenLoginWithoutToken()
                .body(body)
                .when()
                .post("login");
    }

    public Response getUser(String userId) {
        return givenLoginWithoutToken()                // Базовые настройки (URL, JSON заголовки)
                .pathParam("user_id", userId)  // Подстановка ID в URL
                .when()
                .get("{user_id}");
    }

    public Response deleteUser(String userId, String token) {
        return givenLoginWithToken(token)
                .pathParam("id", userId)
                .when()
                .delete("{id}");
    }
}
