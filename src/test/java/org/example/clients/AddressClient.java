package org.example.clients;

import io.restassured.response.Response;
import org.example.core.RestClient;


import java.util.Map;
public class AddressClient extends RestClient {

    public Response postUserAddress(String userId, String token, Map<String, Object> fields) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .body(fields)
                .when()
                .post("/{user_id}/addresses");
    }

    public Response getAddress(String userId, String addressId, String token){
        return givenLoginWithToken(token)
                .pathParam("userId", userId)
                .pathParam("addressId", addressId)
                .when()
                .get("/{userId}/addresses/{addressId}");
    }


    public Response getAddresses(String userId, String token){
        return givenLoginWithToken(token)
                .pathParam("userId", userId)
                .when()
                .get("/{userId}/addresses");
    }

    public Response deleteAddress(String addressId, String userId, String token) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .pathParam("address_id", addressId)
                .when()
                .delete("/{user_id}/addresses/{address_id}");
    }

    public Response changeUserAddress(String addressId,String userId, String token, Map<String, Object> fields) {
        return givenLoginWithToken(token)
                .pathParam("user_id", userId)
                .pathParam("address_id", addressId)
                .body(fields)
                .when()
                .patch("/{user_id}/addresses/{address_id}");
    }

    public Response getPickupPoint(String pickupId, String token) {
        return givenBase()
                .header("Authorization", "Bearer " + token)
                .pathParam("pickup_point_id", pickupId)
                .when()
                .get("/pickup-points/{pickup_point_id}");
    }

    public Response getPickupPoints(String token) {
        return givenBase()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/pickup-points");
    }
}
