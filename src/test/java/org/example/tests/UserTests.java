package org.example.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.example.models.user.ErrorResponse;
import org.example.models.user.TokenResponseDto;
import org.example.models.user.UserResponseDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class UserTests extends BaseTest{

    @DisplayName("Успешное создание пользователя")
    @ParameterizedTest(name = "Создание пользователя {2}")
    @MethodSource("org.example.providers.UserProvider#providerUserFromRegister")
    public void testRegistrationUser(String mail, String pass, String userName) {
        UserResponseDto response = api.user().registerUser(mail, pass, userName);

        assertAll("Проверка полей профиля пользователя при создании",
                () -> assertNotNull(response.user(), "Вложенный объект 'user' не должен быть null"),
                () -> assertEquals(userName, response.user().name(), "Имя пользователя не совпадает"),
                () -> assertEquals("user", response.user().role(), "Дефолтная роль должна быть 'user'")
        );
    }

    @DisplayName("Успешная проверка получения токена пользователя")
    @ParameterizedTest(name = "Токен пользователя")
    @MethodSource("org.example.providers.UserProvider#providerGetUserToken")
    public void testGetTokenUser(String email, String password, String userName) throws IOException {
        UserResponseDto createUser = api.user().registerUser(email, password, userName);
        TokenResponseDto response = api.user().getUserToken(email, password);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode regPayload = mapper.readTree(Base64.getUrlDecoder().decode(createUser.accessToken().split("\\.")[1]));
        JsonNode loginPayload = mapper.readTree(Base64.getUrlDecoder().decode(response.accessToken().split("\\.")[1]));

        assertAll("Проверка токенов пользователя при создании и авторизации",
                () -> assertNotNull(createUser.accessToken(), "Токен при регистрации не должен быть null"),
                () -> assertNotNull(response.accessToken(), "Токен при авторизации не должен быть null"),
                () -> assertEquals(3, response.accessToken().split("\\.").length, "Неверный формат JWT"),
                () -> assertEquals(regPayload.get("sub").asText(), loginPayload.get("sub").asText(), "ID пользователя (sub) в токенах должен совпадать"),
                () -> assertEquals(regPayload.get("email").asText(), loginPayload.get("email").asText(), "Email в токенах должен совпадать"),
                () -> assertEquals(regPayload.get("role").asText(), loginPayload.get("role").asText(), "Роль в токенах должна совпадать")
        );
    }

    @DisplayName("Успешное получение пользоватля")
    @ParameterizedTest(name = "Получение профиля пользователя с ID: {0}")
    @MethodSource("org.example.providers.UserProvider#providerGetUserProfile")
    public void testGetPublicUserProfile(String email, String password, String userName) {
        UserResponseDto createUser = api.user().registerUser(email, password, userName);
        UserResponseDto response = api.user().getUserProfile(createUser.user().id());
        assertAll("Проверка полей профиля пользователя",
                () -> assertNotNull(response.user(), "Вложенный объект 'user' не должен быть null"),
                () -> assertEquals(userName, response.user().name(), "Имя пользователя не совпадает"),
                () -> assertEquals("user", response.user().role(), "Дефолтная роль должна быть 'user'")
        );
    }

    @DisplayName("Успешное удаление пользователя")
    @ParameterizedTest(name = "Удаление пользователя с email: {0}")
    @MethodSource("org.example.providers.UserProvider#providerDeleteUser")
    public void testCreateAndDeleteUser(String email, String password, String userName) {
        UserResponseDto createUser = api.user().registerUser(email, password, userName);
        TokenResponseDto getToken = api.user().getUserToken(email, password);
        Response deleteResponse = api.user().deleteUser(createUser.user().id(), getToken.accessToken());
        assertAll("Проверка успешного удаления пользователя",
                () -> assertEquals(200, deleteResponse.statusCode(), "Статус-код должен быть 200"),
                () -> assertEquals("{}", deleteResponse.getBody().asString().trim(), "Тело ответа должно быть пустым JSON")
        );
    }

    @DisplayName("Невалидные значения")
    @ParameterizedTest(name = "Создание пользователя с невалидными значениями с email: {0}")
    @MethodSource("org.example.providers.UserProvider#providerNegativeRegister")
    public void negativeRegisterUser(String email, String password, String userName){
        ErrorResponse response = api.user().registerUser(email, password, userName, 400, ErrorResponse.class);
        assertThat(response.message()).isEqualTo("proto: (line 1:10): invalid value for string field email: "+email+" \"");
    }

    @DisplayName("Невалидные значения")
    @ParameterizedTest(name = "Создание пользователя с невалидными значениями с email: {0}")
    @MethodSource("org.example.providers.UserProvider#providerNegativeEmptyValues")
    public void registerWithEmptyValues(String email, String password, String userName){
        ErrorResponse response = api.user().registerUser(email, password, userName, 400, ErrorResponse.class);
        assertThat(response.message()).isEqualTo("email и password обязательны");
    }

    @DisplayName("Невалидные значения")
    @ParameterizedTest(name = "Удаление пользователя по непренадлежащему токену: {0}")
    @MethodSource("org.example.providers.UserProvider#providerNegativeDeleteAnotherUser")
    public void negativeDeleteAnotherUser(String emailUserOne, String passUserOne, String nameUserOne,
                                          String emailUserTwo, String passUserTwo, String nameUserTwo){
        UserResponseDto userOne = api.user().registerUser(emailUserOne, passUserOne, nameUserOne);
        api.user().registerUser(emailUserTwo, passUserTwo, nameUserTwo);
        TokenResponseDto tokenUserTwo = api.user().getUserToken(emailUserTwo, passUserTwo);
        ErrorResponse response = api.user().deleteUser(userOne.user().id(), tokenUserTwo.accessToken(), 403, ErrorResponse.class);
        assertThat(response.message()).isEqualTo("user_id не совпадает с токеном");
    }


    //TODO create test deleteUserWithActiveOrder
}
