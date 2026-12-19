package org.example.tests;

import io.qameta.allure.Feature;
import org.example.models.catalog.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatalogTests extends BaseTest{

    @DisplayName("Товар успешно получен")
    @ParameterizedTest(name = "Получение товара с ID: {0}")
    @MethodSource("org.example.providers.CatalogProvider#providerCatalog")
    public void testGetProduct(String productId, String brand) {
        CatalogResponseDto responseDto = api.catalog().getProduct(productId);
        assertAll("Проверка полей товаров",
                () -> assertEquals(productId, responseDto.product().id(), "ID продукта несовпадает"),
                () -> assertNotNull(responseDto.product(), "Вложенный объект 'product' не должен быть null"),
                () -> assertEquals(brand, responseDto.product().brand(), "Бренд не совпадает")
        );
    }

    @DisplayName("Ошибка: такого товара нет")
    @ParameterizedTest(name = "Получение товара с ID: {0}")
    @MethodSource("org.example.providers.CatalogProvider#providerErrorCatalog")
    public void testGetInvalidProduct(String productId){
        ErrorCatalogDto responseDto = api.catalog().getProduct(productId, 404, ErrorCatalogDto.class);
        assertAll("Проверка полей товаров",
                () -> assertNotNull(responseDto.code(), "ID ошибки не пустой"),
                () -> assertTrue(
                        responseDto.message().contains(productId),
                        String.format("Сообщение об ошибке '%s' не содержит ID товара '%s'", responseDto.message(), productId)
                )
        );
    }

    @Feature("По запросу получаем все продукты")
    @DisplayName("Запрос без параметров")
    @Test
    void shouldGetProductsWithDefaultPagination() {
        Map<String, Object> noParams = Map.of();
        ProductWithParamResponseDto response = api.catalog().getProductWithParam(noParams);
        assertEquals(20, response.products().size());
    }

    @DisplayName("Фильтрация товара")
    @ParameterizedTest(name = "Запрос c параметром : {0}")
    @MethodSource("org.example.providers.CatalogProvider#providerCatalogWithParamBrand")
    void shouldGetProductsWithSomeParameters(String brand, int pageSize) {
        Map<String, Object> partialParams = Map.of(
                "brand", brand,
                "page_size", pageSize
        );
        ProductWithParamResponseDto response = api.catalog().getProductWithParam(partialParams);
        response.products().forEach(product ->
                assertThat(product.brand()).isEqualTo(brand)
        );
    }

    @DisplayName("Фильтрация товара")
    @ParameterizedTest(name = "Запрос со всеми параметрами")
    @MethodSource("org.example.providers.CatalogProvider#providerCatalogWithAllParam")
    void shouldGetProductsWithAllPossibleParameters(int pageSize, String brand, int minPriceCents, int maxPriceCents,
                                                    String q, String sort) {
        Map<String, Object> allParams = Map.of(
                "page_size", pageSize,
                "brand", brand,
                "min_price_cents", minPriceCents,
                "max_price_cents", maxPriceCents,
                "q", q,
                "sort", sort
        );
        ProductWithParamResponseDto response = api.catalog().getProductWithParam(allParams);
        assertThat(response.products()).isNotEmpty();
    }

    @DisplayName("Категория успешно получена")
    @ParameterizedTest(name = "Получение категории с ID: {0}")
    @MethodSource("org.example.providers.CatalogProvider#providerCategory")
    public void testGetCategory(String categoryId, String name) {
        CategoryResponseDto responseDto = api.catalog().getCategory(categoryId);

        assertAll("Проверка полей катеории",
                () -> assertEquals(categoryId, responseDto.category().id(), "ID продукта несовпадает"),
                () -> assertNotNull(responseDto.category(), "Вложенный объект 'category' не должен быть null"),
                () -> assertEquals(name, responseDto.category().name(), "Название категории не совпадает")
        );
    }

    @Feature("Категория успешно получена")
    @DisplayName("Получение списка категорий")
    @Test
    public void testGetCategory() {
        CategoriesResponseDto response = api.catalog().getCategories();
        assertEquals(6, response.categories().size());
    }

    @DisplayName("Фильтрация товара")
    @ParameterizedTest(name = "Проверяем что сущетвует токен следующей страницы для: {0}")
    @MethodSource("org.example.providers.CatalogProvider#providerCatalogWithParamBrand")
    void shouldHasNextPageToken(String brand, int pageSize) {
        Map<String, Object> partialParams = Map.of(
                "brand", brand,
                "page_size", pageSize
        );
        ProductWithParamResponseDto response = api.catalog().getProductWithParam(partialParams);

        assertThat(response.nextPageToken())
                .as("Токен следующей страницы не должен быть пустым, так как товаров больше, чем размер страницы")
                .isNotBlank();

        assertThat(response.totalCount())
                .as("Общее количество товаров должно быть 15")
                .isEqualTo(15);

        assertThat(response.nextPageToken())
                .matches("^[a-zA-Z0-9+/]+={0,2}$");

        Map<String, Object> nextParams = Map.of(
                "brand", brand,
                "page_size", pageSize,
                "page_token", response.nextPageToken() // Передаем полученный токен
        );

        ProductWithParamResponseDto nextResponse = api.catalog().getProductWithParam(nextParams);

        assertThat(nextResponse.products())
                .hasSize(5);

        assertThat(nextResponse.nextPageToken())
                .as("На последней странице токен должен быть null или пустой")
                .isNullOrEmpty();
    }
}
