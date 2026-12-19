package org.example.tests;

import org.example.managers.APIManager;
import org.junit.jupiter.api.BeforeEach;

public class BaseTest {
    protected APIManager api;

    @BeforeEach
    public void setUp() {
        api = new APIManager();
    }
}
