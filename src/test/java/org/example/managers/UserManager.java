package org.example.managers;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.clients.UserClient;
import org.example.core.APISpec;
import org.example.models.user.LoginRequestDto;
import org.example.models.user.RegisterRequestDto;
import org.example.models.user.TokenResponseDto;
import org.example.models.user.UserResponseDto;

public class UserManager {
    private final UserClient userClient = new UserClient();

    @Step("Регистрация нового пользователя: {name} ({email})")
    public UserResponseDto registerUser(String email, String password, String name) {
        return registerUser(email, password, name, 200, UserResponseDto.class);
    }

    @Step("Регистрация пользователя: {name} ({email}), ожидаемый статус: {expectedStatus}")
    public <T> T registerUser(String email, String password, String name, int expectedStatus, Class<T> responseType) {
        RegisterRequestDto requestBody = new RegisterRequestDto(email, password, name);
        return userClient.registerUser(requestBody)
                .then()
                .spec(APISpec.responseSpec(expectedStatus))
                .extract()
                .as(responseType);
    }

    @Step("Отправляем запрос для получения токена пользователя {email}")
    public TokenResponseDto getUserToken(String email, String password){
        LoginRequestDto responseBody = new LoginRequestDto(email, password);
        return userClient.getToken(responseBody)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(TokenResponseDto.class);
    }

    @Step("Отправка API запроса для получения профиля пользователя с ID: {userId}")
    public UserResponseDto getUserProfile(String userId){
        return userClient.getUser(userId)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(UserResponseDto.class);
    }

    @Step("Удаление пользователя с ID: {userId}")
    public Response deleteUser(String userId, String token){
        return userClient.deleteUser(userId, token)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .response();
    }

    @Step("Удаление пользователя с ID: {userId}")
    public <T> T deleteUser(String userId, String token,  int expectedStatus, Class<T> responseType){
        return userClient.deleteUser(userId, token)
                .then()
                .spec(APISpec.responseSpec(expectedStatus))
                .extract()
                .as(responseType);
    }
}
