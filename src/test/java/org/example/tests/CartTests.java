package org.example.tests;

import io.qameta.allure.Feature;
import org.example.models.cart.CartItemDto;
import org.example.models.cart.CartResponseDto;
import org.example.models.cart.ErrorCartDto;
import org.example.models.catalog.CatalogResponseDto;
import org.example.models.user.TokenResponseDto;
import org.example.models.user.UserResponseDto;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class CartTests extends BaseTest{

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем наличие товаров в корзине пользователя {0}")
    @MethodSource("org.example.providers.CartProvider#providerAddItemsUserCart")
    public void addUserItemsInCart(String email,
                                   String pass, String nameUser, String productId, int quantity) {
        Map<String, Object> params = Map.of(
                "productId", productId,
                "quantity", quantity
        );

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), params);
        CartResponseDto response = api.cart().getCarts(createUser.user().id(), getToken.accessToken());

        assertThat(response).isNotNull();
        assertThat(response.items())
                .hasSize(1)
                .element(0).satisfies(item -> {
                    assertThat(item.productId()).isEqualTo(productId);
                    assertThat(item.quantity()).isEqualTo(quantity);
                });
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем удаление товара из корзины пользователя {0}")
    @MethodSource("org.example.providers.CartProvider#providerDeleteItemsUserCart")
    public void deleteItem(String email,
                           String pass, String nameUser, String productIdIphone, int quantityIphone, String productIdPods, int quantityPods) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> productAirPods = Map.of(
                "productId", productIdPods,
                "quantity", quantityPods
        );

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        CartResponseDto createCartIphone = api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productAirPods);

        CartResponseDto deleteIphone = api.cart().deleteItem(createUser.user().id(), getToken.accessToken(), createCartIphone.items().get(0).productId());
        assertThat(deleteIphone).isNotNull();

        assertThat(deleteIphone.items())
                .as("В корзине должен остаться только один товар")
                .hasSize(1);

        CartItemDto remainingItem = deleteIphone.items().get(0);
        assertThat(remainingItem.productId())
                .as("Оставшийся товар должен быть AirPods")
                .isEqualTo(productIdPods);

        assertThat(remainingItem.quantity())
                .as("Количество AirPods не должно измениться")
                .isEqualTo(quantityPods);

        assertThat(deleteIphone.items())
                .extracting(CartItemDto::productId)
                .as("iPhone должен быть полностью удален из корзины")
                .doesNotContain(productIdIphone);
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем удаление товаров из корзины пользователя {0}")
    @MethodSource("org.example.providers.CartProvider#providerDeleteItemsUserCart")
    public void deleteItems(String email,
                            String pass, String nameUser, String productIdIphone, int quantityIphone, String productIdPods, int quantityPods) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> productAirPods = Map.of(
                "productId", productIdPods,
                "quantity", quantityPods
        );

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productAirPods);

        CartResponseDto deleteAllProduct = api.cart().deleteItems(createUser.user().id(), getToken.accessToken());

        assertThat(deleteAllProduct.items())
                .as("После удаления последнего товара корзина должна быть пустой")
                .isEmpty();

        assertThat(deleteAllProduct.totalPriceCents())
                .as("Итоговая цена пустой корзины должна быть '0'")
                .isEqualTo("0");

        assertThat(deleteAllProduct.subtotalCents())
                .as("Subtotal пустой корзины должен быть '0'")
                .isEqualTo("0");
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем добавление промокода к товарам пользователя {0}")
    @MethodSource("org.example.providers.CartProvider#providerAddPromo")
    public void addPromocode(String email,
                             String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        CartResponseDto addPromocode = api.cart().addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, 200)
                .extract().as(CartResponseDto.class);

        assertThat(addPromocode).isNotNull();
        assertThat(addPromocode.items())
                .hasSize(1)
                .element(0).satisfies(item -> {
                    assertThat(item.productId()).isEqualTo(productIdIphone);
                    assertThat(item.quantity()).isEqualTo(quantityIphone);
                });

        assertThat(addPromocode.appliedPromocode())
                .as("В ответе должен быть зафиксирован промокод SAVE10")
                .isEqualTo("SAVE10");

        assertThat(addPromocode.comboDiscountApplied())
                .as("Флаг комбо-скидки должен быть false")
                .isFalse();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем удаление промокода с товаров для пользователя {0}")
    @MethodSource("org.example.providers.CartProvider#providerDeletePromo")
    public void deletePromocode(String email,
                                String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        api.cart().addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, 200);
        CartResponseDto response = api.cart().deletePromoInCart(createUser.user().id(), getToken.accessToken());

        assertThat(response).isNotNull();
        assertThat(response.items())
                .hasSize(1)
                .element(0).satisfies(item -> {
                    assertThat(item.productId()).isEqualTo(productIdIphone);
                    assertThat(item.quantity()).isEqualTo(quantityIphone);
                });

        assertThat(response.appliedPromocode())
                .as("Поле примененного промокода должно быть пустым")
                .isEmpty();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем что нельзя добавить товаров больше чем в корзине {0}")
    @MethodSource("org.example.providers.CartProvider#provideNotMoreItems")
    public void notPossibleAddMoreItems(String email,
                                        String pass, String nameUser, String productIdPods) {
        CatalogResponseDto getProduct = api.catalog().getProduct(productIdPods);
        Map<String, Object> productIphone = Map.of(
                "productId", productIdPods,
                "quantity", getProduct.product().stockQuantity() + 1
        );

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        CartResponseDto response = api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, 400, CartResponseDto.class);
        assertThat(response.items())
                .as("Сервер не должен возвращать успешный CartResponseDto при превышении лимита склада! Ожидалась ошибка 400.")
                .isNull();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем удаление промокода с товаров для пользователя {0}")
    @MethodSource("org.example.providers.CartProvider#providerCleanPromoWithDeleteItems")
    public void cleanPromoWithDeleteItems(String email,
                                          String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        api.cart().addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, 200);
        CartResponseDto deleteAllProduct = api.cart().deleteItems(createUser.user().id(), getToken.accessToken());
        assertThat(deleteAllProduct.appliedPromocode())
                .as("Промокод должен быть удален совместно с товаром")
                .isNull();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "проверяем добавление невалидного промокода {0}")
    @MethodSource("org.example.providers.CartProvider#providerAddInvalidPromo")
    public void addInvalidPromo(String email,
                                String pass, String nameUser, String productIdIphone, int quantityIphone, String invalidPromo) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", invalidPromo,
                "discount_type", "percent",
                "discout_value", "10"
        );

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        ErrorCartDto response = api.cart().addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, 404)
                .extract().as(ErrorCartDto.class);
        assertThat(response.message()).isEqualTo("промокод не найден");
        assertThat(response.details()).isEmpty();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка корректной суммы скидки {0}")
    @MethodSource("org.example.providers.CartProvider#providerFinalCost")
    public void verificationFinalCost(String email,
                                      String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        CartResponseDto addPromocode = api.cart().addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, 200)
                .extract().as(CartResponseDto.class);

        long subtotal = Long.parseLong(addPromocode.subtotalCents());
        long discount = Long.parseLong(addPromocode.discountCents());
        long totalPrice = Long.parseLong(addPromocode.totalPriceCents());

        assertThat(subtotal - discount)
                .withFailMessage("Итоговая сумма (%s) не равна разнице subtotal (%s) и discount (%s)", totalPrice, subtotal, discount)
                .isEqualTo(totalPrice);

        double discountPercent = Double.parseDouble(promo.get("discout_value").toString()) / 100.0;
        long expectedDiscount = (long) (subtotal * discountPercent);

        assertThat(discount)
                .withFailMessage("Сумма скидки (%s) не соответствует %s%% от subtotal (%s)", discount, promo.get("discout_value"), subtotal)
                .isEqualTo(expectedDiscount);

        assertThat(addPromocode.appliedPromocode())
                .isEqualTo(promo.get("code"));

        assertThat(addPromocode.items())
                .hasSize(1)
                .first()
                .satisfies(item -> {
                    org.assertj.core.api.Assertions.assertThat(item.productId()).isEqualTo(productIdIphone);
                    org.assertj.core.api.Assertions.assertThat(item.quantity()).isEqualTo(quantityIphone);
                });
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Работа с корзиной без токена пользователя {0}")
    @MethodSource("org.example.providers.CartProvider#providerWorkWithoutToken")
    public void workItemWithoutToken(String email,
                                     String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        ErrorCartDto response = api.cart().addItemWithoutToken(createUser.user().id(), productIphone);
        assertThat(response.message()).isEqualTo("требуется Authorization: Bearer <token>");
        assertThat(response.details()).isEmpty();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка корректной суммы скидки {0}")
    @MethodSource("org.example.providers.CartProvider#providerSomeoneElseUserId")
    public void someoneElseUserId(String email,
                                  String pass, String nameUser,
                                  String emailUserTwo,
                                  String passUserTwo, String nameUserUserTwo,
                                  String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        UserResponseDto createUserTwo = api.user().registerUser(emailUserTwo, passUserTwo, nameUserUserTwo);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        ErrorCartDto response = api.cart().addPromoInCart(createUserTwo.user().id(), getToken.accessToken(), promo, 403).extract()
                .as(ErrorCartDto.class);
        assertThat(response.message()).isEqualTo("user_id не совпадает с токеном");
        assertThat(response.details()).isEmpty();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка применения скидки по комбо товарам {0}")
    @MethodSource("org.example.providers.CartProvider#providerDiscountWithPromoAndComboItems")
    public void checkingComboProductsInCart(String email,
                                            String pass, String nameUser,
                                            String productIdIphone, int quantityIphone, String productIdNvidia, int quantityNvidia) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );

        Map<String, Object> productNvidia = Map.of(
                "productId", productIdNvidia,
                "quantity", quantityNvidia
        );
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);

        CartResponseDto responseBeforeApplyComboDiscount =
                api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, 200, CartResponseDto.class);

        assertFalse(
                responseBeforeApplyComboDiscount.comboDiscountApplied(),
                "Комбо-скидка не должна применяться, если в корзине только iPhone"
        );
        assertEquals(
                "0",
                responseBeforeApplyComboDiscount.discountCents(),
                "Сумма скидки должна быть равна 0"
        );

        CartResponseDto responseApplyComboDiscount =
                api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productNvidia, 200, CartResponseDto.class);

        org.junit.jupiter.api.Assertions.assertTrue(
                responseApplyComboDiscount.comboDiscountApplied(),
                "Комбо-скидка должна успешно примениться (флаг равен true)"
        );

        long subtotal = Long.parseLong(responseApplyComboDiscount.subtotalCents());
        long actualDiscount = Long.parseLong(responseApplyComboDiscount.discountCents());
        long actualTotalPrice = Long.parseLong(responseApplyComboDiscount.totalPriceCents());
        long expectedDiscount = Math.round(subtotal * 0.10);
        long expectedTotalPrice = subtotal - expectedDiscount;

        assertEquals(
                expectedDiscount,
                actualDiscount,
                "Сумма комбо-скидки (10%) рассчитана неверно"
        );
        assertEquals(
                expectedTotalPrice,
                actualTotalPrice,
                "Итоговая сумма после применения комбо-скидки рассчитана неверно"
        );
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка добавления товара не из комбо набора {0}")
    @MethodSource("org.example.providers.CartProvider#providerNotPartComboSet")
    public void checkingNotPartComboSet(String email,
                                        String pass, String nameUser,
                                        String productIdIpod, int quantityIphone, String productIdNvidia, int quantityNvidia) {
        Map<String, Object> productIpod = Map.of(
                "productId", productIdIpod,
                "quantity", quantityIphone
        );

        Map<String, Object> productNvidia = Map.of(
                "productId", productIdNvidia,
                "quantity", quantityNvidia
        );
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);

        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIpod);
        CartResponseDto responseApplyComboDiscount = api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productNvidia);
        assertFalse(
                responseApplyComboDiscount.comboDiscountApplied(),
                "Комбо-скидка НЕ должна примениться, так как в корзине iPad, а не iPhone"
        );

        assertEquals(
                "0",
                responseApplyComboDiscount.discountCents(),
                "Сумма скидки должна быть равна 0, так как условия комбо не выполнены"
        );

        assertEquals(
                responseApplyComboDiscount.subtotalCents(),
                responseApplyComboDiscount.totalPriceCents(),
                "Итоговая цена должна совпадать с сабтоталом (скидка отсутствует)"
        );
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка скидки с добавленным промокодом и комбо товарами {0}")
    @MethodSource("org.example.providers.CartProvider#providerComboProductsInCart")
    public void checkingDiscountWithPromoAndComboItems(String email,
                                                       String pass, String nameUser,
                                                       String productIdIphone, int quantityIphone, String productIdNvidia, int quantityNvidia) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );

        Map<String, Object> productNvidia = Map.of(
                "productId", productIdNvidia,
                "quantity", quantityNvidia
        );

        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);

        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), productNvidia);
        CartResponseDto addPromocode = api.cart().addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, 200).extract()
                .as(CartResponseDto.class);

        long subtotal = Long.parseLong(addPromocode.subtotalCents());
        long actualDiscount = Long.parseLong(addPromocode.discountCents());
        long actualTotalPrice = Long.parseLong(addPromocode.totalPriceCents());

        long expectedPromoDiscount = Math.round(subtotal * 0.10);
        long expectedTotalPrice = subtotal - expectedPromoDiscount;

        assertFalse(
                addPromocode.comboDiscountApplied(),
                "Флаг comboDiscountApplied должен быть false, так как промокод должен вытеснить комбо-скидку"
        );

        assertEquals(
                "SAVE10",
                addPromocode.appliedPromocode(),
                "В поле appliedPromocode должен быть указан код SAVE10"
        );

        assertEquals(
                expectedPromoDiscount,
                actualDiscount,
                "Сумма скидки рассчитана неверно. Похоже, скидки просуммировались (баг бэкенда)!"
        );

        assertEquals(
                expectedTotalPrice,
                actualTotalPrice,
                "Итоговая сумма в корзине рассчитана неверно"
        );

    }
}
