package org.example.clients;

import io.restassured.response.Response;
import org.example.core.RestClient;

import java.util.Map;


public class CatalogClient extends RestClient{

    public Response getProduct(String productId) {
        return givenCatalog()
                .pathParam("product_id", productId)
                .when()
                .get("{product_id}");
    }

    public Response getProductWithParam(Map<String, Object> queryParams) {
        return givenCatalog()
                .queryParams(queryParams)
                .when()
                .get();
    }

    public Response getCategory(String categoryId){
        return givenBase()
                .pathParam("category_id", categoryId)
                .when()
                .get("/categories/{category_id}");
    }

    public Response getCategories(){
        return givenBase()
                .when()
                .get("/categories");
    }
}
