package org.example.managers;

import io.qameta.allure.Step;
import org.example.clients.CatalogClient;
import org.example.core.APISpec;
import org.example.models.catalog.CatalogResponseDto;
import org.example.models.catalog.CategoriesResponseDto;
import org.example.models.catalog.CategoryResponseDto;
import org.example.models.catalog.ProductWithParamResponseDto;

import java.util.Map;

public class CatalogManager {

    private final CatalogClient catalogClient = new CatalogClient();

    @Step("Отправка API запроса для получения товара с ID: {productId}")
    public CatalogResponseDto getProduct(String productId) {
        return getProduct(productId, 200, CatalogResponseDto.class);
    }

    @Step("Получение товара с ID: {productId}, ожидаемый статус: {expectedStatus}")
    public <T> T getProduct(String productId, int expectedStatus, Class<T> responseType) {
        return catalogClient.getProduct(productId)
                .then()
                .spec(APISpec.responseSpec(expectedStatus))
                .extract()
                .as(responseType);
    }

    @Step("Отправка запроса с параметрами")
    public ProductWithParamResponseDto getProductWithParam(Map<String, Object> queryParams){
        return catalogClient.getProductWithParam(queryParams)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(ProductWithParamResponseDto.class);
    }

    @Step("Отправка API запроса для получения категории с ID: {productId}")
    public CategoryResponseDto getCategory(String categoryId){
        return catalogClient.getCategory(categoryId)
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(CategoryResponseDto.class);
    }

    @Step("Отправка API запроса для получения категорий ")
    public CategoriesResponseDto getCategories(){
        return catalogClient.getCategories()
                .then()
                .spec(APISpec.responseSpec(200))
                .extract()
                .as(CategoriesResponseDto.class);
    }
}
