package org.example.core;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

public class APISpec {
    public static RequestSpecification getRequestSpecBase() {
        return new RequestSpecBuilder()
                .setBaseUri("http://localhost:8081/v1")
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setRelaxedHTTPSValidation()
                .build();
    }

    public static RequestSpecification specUsers = new RequestSpecBuilder()
            .addRequestSpecification(getRequestSpecBase())
            .setBasePath("/users")
            .build();


    public static RequestSpecification specCatalog = new RequestSpecBuilder()
            .addRequestSpecification(getRequestSpecBase())
            .setBasePath("/products")
            .build();


    public static RequestSpecification specOrder = new RequestSpecBuilder()
            .addRequestSpecification(getRequestSpecBase())
            .setBasePath("/orders")
            .build();

    public static ResponseSpecification responseSpec(int statusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .log(LogDetail.ALL)
                .build();
    }
}
