package org.example.core;

import io.restassured.specification.RequestSpecification;
import static io.restassured.RestAssured.given;

public class RestClient {

    protected RequestSpecification givenBase(){
        return given().spec(APISpec.getRequestSpecBase());
    }

    protected RequestSpecification givenLoginWithoutToken(){
        return given()
                .spec(APISpec.specUsers);
    }

    protected RequestSpecification givenLoginWithToken(String token){
        return given()
                .spec(APISpec.specUsers)
                .header("Authorization", "Bearer " + token);
    }

    protected RequestSpecification givenCatalog(){
        return given()
                .spec(APISpec.specCatalog);
    }

    protected RequestSpecification givenOrder(String token){
        return given()
                .spec(APISpec.specOrder)
                .header("Authorization", "Bearer " + token);
    }

}
