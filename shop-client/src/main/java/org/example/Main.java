package com.shop.client;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        Client client = new Client();
        try {
            client.connect();
            Menu menu = new Menu(client);
            menu.start();
        } catch (Exception e) {
            logger.error("Failed to start client", e);
        }
    }
}