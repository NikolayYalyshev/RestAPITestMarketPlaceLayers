package org.example.managers;

public class APIManager {
    private UserManager userManager;

    private CatalogManager catalogManager;

    private AddressManager addressManager;

    private CartManager cartManager;

    private OrderManager orderManager;

    public UserManager user() {
        if (userManager == null) {
            userManager = new UserManager();
        }
        return userManager;
    }

    public CatalogManager catalog() {
        if (catalogManager == null) {
            catalogManager = new CatalogManager();
        }
        return catalogManager;
    }

    public AddressManager address() {
        if (addressManager == null) {
            addressManager = new AddressManager();
        }
        return addressManager;
    }

    public CartManager cart() {
        if (cartManager == null) {
            cartManager = new CartManager();
        }
        return cartManager;
    }

    public OrderManager order() {
        if (orderManager == null) {
            orderManager = new OrderManager();
        }
        return orderManager;
    }

}
