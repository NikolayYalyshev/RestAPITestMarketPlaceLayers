package org.example.tests;

import io.qameta.allure.Feature;
import org.example.models.adress.AddressResponseDto;
import org.example.models.order.ErrorOrderDto;
import org.example.models.order.OrderDto;
import org.example.models.order.OrderRootResponseDto;
import org.example.models.order.OrdersCollectionResponseDto;
import org.example.models.user.TokenResponseDto;
import org.example.models.user.UserResponseDto;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class OrderTests extends BaseTest{

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка добавление заказа пользователю {0}")
    @MethodSource("org.example.providers.OrderProvider#provideAddOrder")
    public void addOrder(String email,
                         String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        ErrorOrderDto response = api.order().addOrderUser(getToken.accessToken(), body, 400).extract().as(ErrorOrderDto.class);
        assertThat(response.message()).isEqualTo("Заказ без товаров не может быть создан");
        assertThat(response.details()).isEmpty();
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка получения всех заказов пользователя {0}")
    @MethodSource("org.example.providers.OrderProvider#provideGetUserOrders")
    public void getUserOrders(String email,
                              String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        api.order().addOrderUser(getToken.accessToken(), body, 200);
        OrdersCollectionResponseDto response = api.order().getUserOrders(createUser.user().id(), getToken.accessToken(), 200)
                .extract().as(OrdersCollectionResponseDto.class);
        assertThat(response)
                .as("Объект коллекции заказов не должен быть null")
                .isNotNull();
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка получения заказа пользователя {0}")
    @MethodSource("org.example.providers.OrderProvider#provideGetOneOrder")
    public void getUserOrder(String email,
                             String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), body, 200)
                .extract().as(OrderRootResponseDto.class);
        OrderRootResponseDto response = api.order().getUserOrderById(addOrder.order().id(), getToken.accessToken(), 200).extract()
                .as(OrderRootResponseDto.class);
        assertThat(response).isNotNull();
        assertThat(response.order()).isNotNull();
        OrderDto order = response.order();
        assertThat(order.id())
                .as("ID заказа в ответе должен совпадать с запрашиваемым")
                .isEqualTo(addOrder.order().id());
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка удаления заказа пользователя {0}")
    @MethodSource("org.example.providers.OrderProvider#provideDeleteOrder")
    public void deleteUserOrder(String email,
                                String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), body, 200)
                .extract().as(OrderRootResponseDto.class);
        api.order().deleteOrderById(addOrder.order().id(), getToken.accessToken(), 200);
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка повторного удаления одного заказа пользователя {0}")
    @MethodSource("org.example.providers.OrderProvider#provideRepeatDeleteOrder")
    public void repeatDeleteUserOrder(String email,
                                      String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), body, 200)
                .extract().as(OrderRootResponseDto.class);
        api.order().deleteOrderById(addOrder.order().id(), getToken.accessToken(), 200);
        ErrorOrderDto response = api.order().deleteOrderById(addOrder.order().id(), getToken.accessToken(), 404)
                .extract().as(ErrorOrderDto.class);
        assertEquals(5, response.code(), "код ошибки должен быть равен 5 (NotFound)"
        );

        assertEquals(
                "заказ не найден", response.message(), "Сообщение об ошибке должно быть 'заказ не найден'"
        );

        assertTrue(
                response.details() == null || response.details().isEmpty(), "Список details должен быть пустым"
        );
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка просмотра удаленого заказа пользователя {0}")
    @MethodSource("org.example.providers.OrderProvider#provideReceivingRemoteOrder")
    public void receivingRemoteOrder(String email,
                                     String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), body, 200)
                .extract().as(OrderRootResponseDto.class);
        api.order().deleteOrderById(addOrder.order().id(), getToken.accessToken(), 200);
        ErrorOrderDto response = api.order().getUserOrderById(addOrder.order().id(), getToken.accessToken(), 404)
                .extract().as(ErrorOrderDto.class);
        assertEquals(
                5,
                response.code(),
                "Код ошибки должен быть равен 5 (NotFound) при попытке просмотра удаленного заказа"
        );
        assertEquals(
                "заказ не найден",
                response.message(),
                "Сообщение об ошибке должно быть 'заказ не найден'"
        );
        assertTrue(
                response.details() == null || response.details().isEmpty(),
                "Список details должен быть пустым"
        );
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка отмены заказа пользователя {0}")
    @MethodSource("org.example.providers.OrderProvider#provideCancelOrder")
    public void cancelUserOrder(String email,
                                String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), body, 200)
                .extract().as(OrderRootResponseDto.class);
        OrderRootResponseDto response = api.order().cancelOrderUser(getToken.accessToken(), addOrder.order().id());
        assertEquals(addOrder.order().id(), response.order().id(),
                "ID заказа в ответе должен совпадать с ID отменяемого заказа");
        assertEquals("ORDER_STATUS_CANCELLED", response.order().status(),
                "Статус заказа должен измениться на CANCELLED");
        assertEquals(createUser.user().id(), response.order().userId(),
                "ID пользователя в заказе не должен измениться после отмены");
        assertNotNull(response.order().createdAt(),
                "Дата обновления заказа должна быть заполнена");
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка смены статуса заказа пользователя {0}")
    @MethodSource("org.example.providers.OrderProvider#provideStatusOrder")
    public void changeStatusUserOrder(String email,
                                      String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> body = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_PICKUP",
                "pickup_point_id", "660e8400-e29b-41d4-a716-446655440001"
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), body, 200)
                .extract().as(OrderRootResponseDto.class);
        Map<String, Object> changeStatus = Map.of(
                "fromStatus", addOrder.order().status(),
                "toStatus", "ORDER_STATUS_PAID"
        );
        OrderRootResponseDto response = api.order().statusOrderUser(getToken.accessToken(), addOrder.order().id(), changeStatus);
        assertThat(response).as("Ответ сервера не должен быть null").isNotNull();
        assertThat(response.order()).as("Объект order в ответе не должен быть null").isNotNull();

        var orderDto = response.order();
        assertThat(orderDto.status())
                .as("Статус заказа должен измениться на ORDER_STATUS_PAID")
                .isEqualTo("ORDER_STATUS_PAID");

        assertThat(orderDto.id())
                .as("ID заказа в ответе должен совпадать с созданным ранее")
                .isEqualTo(addOrder.order().id());
        assertThat(orderDto.userId())
                .as("ID пользователя в заказе должен совпадать с зарегистрированным")
                .isEqualTo(createUser.user().id());

        assertThat(orderDto.items())
                .as("Список товаров не должен измениться (в данном кейсе пустой)")
                .isEmpty();
        assertThat(orderDto.totalAmountCents())
                .as("Итоговая сумма в центах не должна измениться")
                .isEqualTo("0");
        assertThat(orderDto.deliveryFeeCents())
                .as("Стоимость доставки в центах не должна измениться")
                .isEqualTo("0");

        assertThat(orderDto.deliveryMethod())
                .as("Метод доставки должен остаться DELIVERY_METHOD_PICKUP")
                .isEqualTo("DELIVERY_METHOD_PICKUP");

        assertThat(orderDto.deliveryInfo())
                .as("Блок информации о доставке не должен быть null")
                .isNotNull();

        var deliveryInfo = orderDto.deliveryInfo();
        assertThat(deliveryInfo.city()).as("Город доставки должен быть Москва").isEqualTo("Москва");
        assertThat(deliveryInfo.pickupCode()).as("Код пункта выдачи должен быть MSK-001").isEqualTo("MSK-001");
        assertThat(deliveryInfo.pickupAddress()).as("Адрес пункта выдачи должен совпадать").isEqualTo("Москва, ул. Тверская, 12");
        assertThat(deliveryInfo.workHours()).as("Часы работы пункта выдачи должны совпадать").isEqualTo("10:00–22:00");

        assertThat(orderDto.createdAt())
                .as("Дата создания заказа не должна перезаписываться при смене статуса")
                .isEqualTo(addOrder.order().createdAt());
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка запроса на проверку отсуствующих заказов {0}")
    @MethodSource("org.example.providers.OrderProvider#providerCheckingMissingOrders")
    public void checkingMissingOrders(String email,
                                      String pass, String nameUser) {
        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);

        ErrorOrderDto response = api.order().getUserOrders(createUser.user().id(), getToken.accessToken(), 400)
                .extract().as(ErrorOrderDto.class);
        org.assertj.core.api.Assertions.assertThat(response)
                .withFailMessage("Ответ от сервера пустой")
                .isNotNull();
        org.assertj.core.api.Assertions.assertThat(response.code())
                .withFailMessage("Ожидался внутренний код ошибки 400, но пришел %s", response.code())
                .isEqualTo(400);
        org.assertj.core.api.Assertions.assertThat(response.message())
                .withFailMessage("Текст сообщения об ошибке не совпадает")
                .isEqualTo("заказы не найдены");
        org.assertj.core.api.Assertions.assertThat(response.details())
                .isEmpty();
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка платной курьерской доставки {0}")
    @MethodSource("org.example.providers.OrderProvider#providerPaidCourierDelivery")
    public void checkingPaidCourierDelivery(String email,
                                            String pass, String nameUser) {

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> addAddress = Map.of(
                "title", "Квартира",
                "city", "Жуки",
                "street", "Ленина",
                "building", "71",
                "apartment", "1",
                "recipientName", nameUser,
                "phone", "89001000192",
                "isDefault", true,
                "createdAt", "2026-12-05T00:49:20Z"
        );
        AddressResponseDto addressUser = api.address().postUserAddress(createUser.user().id(), getToken.accessToken(), addAddress);

        Map<String, Object> product = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440001",
                "quantity", 2
        );
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), product);
        Map<String, Object> bodyOrder = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_COURIER",
                "address_id", addressUser.address().id()
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), bodyOrder, 200)
                .extract().as(OrderRootResponseDto.class);

        OrderDto orderInfo = addOrder.order();
        long actualDeliveryFee = Long.parseLong(orderInfo.deliveryFeeCents());
        long actualTotalAmount = Long.parseLong(orderInfo.totalAmountCents());
        long computedSubtotal = orderInfo.items().stream()
                .mapToLong(item -> Long.parseLong(item.priceCents()) * item.quantity())
                .sum();
        long expectedTotalAmount = computedSubtotal + 29900;

        assertEquals(
                "DELIVERY_METHOD_COURIER",
                orderInfo.deliveryMethod(),
                "Метод доставки в заказе должен быть DELIVERY_METHOD_COURIER"
        );

        assertEquals(
                29900,
                actualDeliveryFee,
                "Стоимость курьерской доставки для данного сабтотала должна составлять 29900 центов"
        );

        assertEquals(
                expectedTotalAmount,
                actualTotalAmount,
                "Итоговая сумма заказа (totalAmountCents) рассчитана неверно"
        );

        assertFalse(
                orderInfo.deliveryInfo().addressLine().isEmpty(),
                "Поле addressLine в информации о доставке не должно быть пустым"
        );
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка платной курьерской доставки {0}")
    @MethodSource("org.example.providers.OrderProvider#providerFreeCourierDelivery")
    public void checkingFreeCourierDelivery(String email,
                                            String pass, String nameUser) {

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);
        Map<String, Object> addAddress = Map.of(
                "title", "Квартира",
                "city", "Жуки",
                "street", "Ленина",
                "building", "71",
                "apartment", "1",
                "recipientName", nameUser,
                "phone", "89001000192",
                "isDefault", true,
                "createdAt", "2026-12-05T00:49:20Z"
        );
        AddressResponseDto addressUser = api.address().postUserAddress(createUser.user().id(), getToken.accessToken(), addAddress);

        Map<String, Object> product = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440006",
                "quantity", 2
        );
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), product);
        Map<String, Object> bodyOrder = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_COURIER",
                "address_id", addressUser.address().id()
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), bodyOrder, 200)
                .extract().as(OrderRootResponseDto.class);

        OrderDto orderInfo = addOrder.order();
        long actualDeliveryFee = Long.parseLong(orderInfo.deliveryFeeCents());
        long actualTotalAmount = Long.parseLong(orderInfo.totalAmountCents());
        long computedSubtotal = orderInfo.items().stream()
                .mapToLong(item -> Long.parseLong(item.priceCents()) * item.quantity())
                .sum();

        assertTrue(computedSubtotal >= 500000, "Тест настроен неверно: сабтотал товаров (" + computedSubtotal + ") меньше 500000 центов"
        );

        assertEquals(0, actualDeliveryFee, "При сабтотале ≥ 500000 центов курьерская доставка должна быть бесплатной (0 центов)"
        );

        assertEquals(computedSubtotal, actualTotalAmount, "Итоговая сумма заказа (totalAmountCents) должна быть равна сабтоталу товаров, так как доставка бесплатна"
        );
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка возможности создать заказ без адреса доставки {0}")
    @MethodSource("org.example.providers.OrderProvider#providerCourierDeliveryWithoutAddress")
    public void courierDeliveryWithoutAddress(String email,
                                              String pass, String nameUser) {

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);

        Map<String, Object> product = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440006",
                "quantity", 1
        );
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), product);
        Map<String, Object> bodyOrder = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_COURIER"

        );
        ErrorOrderDto response = api.order().addOrderUser(getToken.accessToken(), bodyOrder, 400)
                .extract().as(ErrorOrderDto.class);

        assertEquals(3, response.code(), "Код ошибки должен быть равен 3 (InvalidArgument)"
        );

        assertEquals("address_id обязателен для курьерской доставки", response.message(), "Текст сообщения об ошибке не совпадает с ожидаемым"
        );

        assertTrue(response.details() == null || response.details().isEmpty(), "Список details должен быть пустым"
        );
    }

    @Feature("Работа с заказами")
    @ParameterizedTest(name = "Проверка платной курьерской доставки {0}")
    @MethodSource("org.example.providers.OrderProvider#providerfreeShippingWhenDiscount")
    public void freeShippingWhenDiscountIsApplied(String email,
                                                  String pass, String nameUser) {

        UserResponseDto createUser = api.user().registerUser(email, pass, nameUser);
        TokenResponseDto getToken = api.user().getUserToken(email, pass);

        Map<String, Object> addAddress = Map.of(
                "title", "Квартира",
                "city", "Жуки",
                "street", "Ленина",
                "building", "71",
                "apartment", "1",
                "recipientName", nameUser,
                "phone", "89001000192",
                "isDefault", true,
                "createdAt", "2026-12-05T00:49:20Z"
        );
        AddressResponseDto addressUser = api.address().postUserAddress(createUser.user().id(), getToken.accessToken(), addAddress);

        Map<String, Object> product = Map.of(
                "productId", "550e8400-e29b-41d4-a716-446655440019",
                "quantity", 3
        );
        api.cart().addItemInCart(createUser.user().id(), getToken.accessToken(), product);

        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        api.cart().addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, 200);

        Map<String, Object> bodyOrder = Map.of(
                "user_id", createUser.user().id(),
                "delivery_method", "DELIVERY_METHOD_COURIER",
                "address_id", addressUser.address().id()
        );
        OrderRootResponseDto addOrder = api.order().addOrderUser(getToken.accessToken(), bodyOrder, 200)
                .extract().as(OrderRootResponseDto.class);

        OrderDto orderInfo = addOrder.order();
        long actualDeliveryFee = Long.parseLong(orderInfo.deliveryFeeCents());
        long actualTotalAmount = Long.parseLong(orderInfo.totalAmountCents());
        long computedSubtotal = orderInfo.items().stream()
                .mapToLong(item -> Long.parseLong(item.priceCents()) * item.quantity())
                .sum();

        assertTrue(computedSubtotal >= 500000, "Тест настроен неверно: сабтотал товаров (" + computedSubtotal + ") меньше 500000 центов"
        );

        assertEquals(0, actualDeliveryFee, "Доставка должна быть бесплатной, так как сабтотал товаров (" + computedSubtotal + ") ≥ 500000 центов"
        );

        assertEquals(computedSubtotal, actualTotalAmount, "Итоговая сумма заказа должна быть равна сабтоталу товаров. Промокод из корзины не должен переноситься на заказ!"
        );

        assertEquals("DELIVERY_METHOD_COURIER", orderInfo.deliveryMethod(), "Метод доставки в заказе должен быть DELIVERY_METHOD_COURIER"
        );
    }
}
