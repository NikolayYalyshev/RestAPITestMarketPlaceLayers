package org.example.managers;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.example.clients.AddressClient;
import org.example.core.APISpec;
import org.example.models.adress.AddressResponseDto;
import org.example.models.adress.AddressesResponseDto;
import org.example.models.adress.PickupPointResponseDto;
import org.example.models.adress.PickupPointsListResponseDto;

import java.util.Map;

public class AddressManager {

    private final AddressClient addressClient = new AddressClient();

    @Step("Отправляем запрос для добавления нового адреса пользователя")
    public AddressResponseDto postUserAddress(String userId, String token, Map<String, Object> fields){
        return addressClient.postUserAddress(userId, token, fields)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(AddressResponseDto.class);
    }

    @Step("Выплняем запрос на поиск определнного адреса пользователя по ID {addressId}")
    public AddressResponseDto getAddress(String userId, String addressId, String token){
        return getAddress(userId, addressId, token, 200, AddressResponseDto.class);
    }

    @Step("Выплняем запрос на поиск определнного адреса пользователя по ID {addressId}")
    public <T> T getAddress(String userId, String addressId, String token, int expectedStatus, Class<T> responseType) {
        return addressClient.getAddress(userId, addressId, token)
                .then()
                .spec(APISpec.responseSpec(expectedStatus))
                .extract()
                .as(responseType);
    }

    @Step("Выплняем запрос на поиск адресов пользователя")
    public AddressesResponseDto getAddresses(String userId, String token){
        return addressClient.getAddresses(userId, token)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(AddressesResponseDto.class);
    }

    @Step("Удаление адреса пользователя с ID: {userId}")
    public ValidatableResponse deleteAddress(String addressId, String userId, String token){
        return addressClient.deleteAddress(addressId, userId, token)
                .then();
    }

    @Step("Отправляем PATCH запрос для частичного обновления адреса")
    public AddressResponseDto changeUserAddress(String addressId,String userId, String token, Map<String, Object> fields){
        return addressClient.changeUserAddress(addressId, userId, token, fields)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract().as(AddressResponseDto.class);
    }

    @Step("Отправляем GET запрос для  получения информации об одном пункте выдачи с id {pickupId}")
    public PickupPointResponseDto getPickupPoint(String pickupId, String token) {
        return addressClient.getPickupPoint(pickupId, token)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract().as(PickupPointResponseDto.class);
    }

    @Step("Отправляем GET запрос для  получения пунктов выдачи")
    public PickupPointsListResponseDto getPickupPoints(String token) {
        return addressClient.getPickupPoints(token)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract().as(PickupPointsListResponseDto.class);
    }
}
