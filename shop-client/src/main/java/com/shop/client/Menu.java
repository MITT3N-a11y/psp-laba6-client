package com.shop.client;

import com.shop.enums.Operation;
import com.shop.models.Order;
import com.shop.models.Product;
import com.shop.models.User;
import com.shop.network.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Scanner;

public class Menu {
    private static final Logger logger = LogManager.getLogger(Menu.class);
    private final Client client;
    private final Scanner scanner = new Scanner(System.in);
    private User currentUser;

    public Menu(Client client) {
        this.client = client;
    }

    public void start() {
        System.out.println("Добро пожаловать в магазин!");
        while (true) {
            if (currentUser == null) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showAuthMenu() {
        System.out.println("\n1. Войти");
        System.out.println("2. Зарегистрироваться");
        System.out.println("0. Выйти из программы");
        System.out.print("Выбор: ");
        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> login();
            case "2" -> register();
            case "0" -> {
                client.disconnect();
                System.exit(0);
            }
            default -> System.out.println("Неверный выбор");
        }
    }

    private void showMainMenu() {
        System.out.println("\nВы вошли как: " + currentUser.getUsername() + " [" + currentUser.getRole() + "]");
        System.out.println("1. Посмотреть все товары");
        System.out.println("2. Сделать заказ");
        System.out.println("3. Мои заказы");
        if (currentUser.getRole().equals("ADMIN")) {
            System.out.println("4. Добавить товар");
            System.out.println("5. Обновить товар");
            System.out.println("6. Удалить товар");
            System.out.println("7. Все пользователи");
            System.out.println("8. Все заказы");
        }
        System.out.println("0. Выйти из аккаунта");
        System.out.print("Выбор: ");
        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> viewAllProducts();
            case "2" -> placeOrder();
            case "3" -> viewMyOrders();
            case "4" -> { if (isAdmin()) addProduct(); }
            case "5" -> { if (isAdmin()) updateProduct(); }
            case "6" -> { if (isAdmin()) deleteProduct(); }
            case "7" -> { if (isAdmin()) viewAllUsers(); }
            case "8" -> { if (isAdmin()) viewAllOrders(); }
            case "0" -> {
                currentUser = null;
                System.out.println("Вы вышли из аккаунта");
            }
            default -> System.out.println("Неверный выбор");
        }
    }

    private void login() {
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();
        try {
            User user = new User(0, username, password, null);
            Response response = client.sendRequest(Operation.LOGIN, user);
            if (response.isSuccess()) {
                currentUser = (User) response.getData();
                System.out.println("Вход выполнен успешно");
            } else {
                System.out.println("Ошибка: " + response.getMessage());
            }
        } catch (Exception e) {
            logger.error("Ошибка входа", e);
        }
    }

    private void register() {
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();
        try {
            User user = new User(0, username, password, "USER");
            Response response = client.sendRequest(Operation.REGISTER, user);
            System.out.println(response.isSuccess() ? "Регистрация прошла успешно" : "Ошибка: " + response.getMessage());
        } catch (Exception e) {
            logger.error("Ошибка регистрации", e);
        }
    }

    private void viewAllProducts() {
        try {
            Response response = client.sendRequest(Operation.GET_ALL_PRODUCTS, null);
            if (response.isSuccess()) {
                List<Product> products = (List<Product>) response.getData();
                if (products.isEmpty()) {
                    System.out.println("Товары отсутствуют");
                } else {
                    System.out.println("\n--- Список товаров ---");
                    products.forEach(p -> System.out.println(
                            "ID: " + p.getId() +
                                    " | " + p.getName() +
                                    " | Цена: " + p.getPrice() + " руб." +
                                    " | В наличии: " + p.getQuantity() + " шт."
                    ));
                }
            } else {
                System.out.println("Ошибка: " + response.getMessage());
            }
        } catch (Exception e) {
            logger.error("Ошибка при получении товаров", e);
        }
    }

    private void placeOrder() {
        viewAllProducts();
        try {
            System.out.print("Введите ID товара: ");
            int productId = Integer.parseInt(scanner.nextLine());
            System.out.print("Введите количество: ");
            int quantity = Integer.parseInt(scanner.nextLine());
            Order order = new Order(0, currentUser.getId(), productId, quantity, 0, null);
            Response response = client.sendRequest(Operation.CREATE_ORDER, order);
            System.out.println(response.isSuccess() ? "Заказ оформлен успешно" : "Ошибка: " + response.getMessage());
        } catch (Exception e) {
            logger.error("Ошибка при оформлении заказа", e);
        }
    }

    private void viewMyOrders() {
        try {
            Response response = client.sendRequest(Operation.GET_ORDERS_BY_USER, currentUser.getId());
            if (response.isSuccess()) {
                List<Order> orders = (List<Order>) response.getData();
                if (orders.isEmpty()) {
                    System.out.println("У вас нет заказов");
                } else {
                    System.out.println("\n--- Мои заказы ---");
                    orders.forEach(o -> System.out.println(
                            "ID заказа: " + o.getId() +
                                    " | Товар ID: " + o.getProductId() +
                                    " | Количество: " + o.getQuantity() + " шт." +
                                    " | Сумма: " + o.getTotalPrice() + " руб." +
                                    " | Дата: " + o.getCreatedAt()
                    ));
                }
            } else {
                System.out.println("Ошибка: " + response.getMessage());
            }
        } catch (Exception e) {
            logger.error("Ошибка при получении заказов", e);
        }
    }

    private void addProduct() {
        try {
            System.out.print("Название товара: ");
            String name = scanner.nextLine();
            System.out.print("Цена: ");
            double price = Double.parseDouble(scanner.nextLine());
            System.out.print("Количество: ");
            int quantity = Integer.parseInt(scanner.nextLine());
            Product product = new Product(0, name, price, quantity);
            Response response = client.sendRequest(Operation.CREATE_PRODUCT, product);
            System.out.println(response.isSuccess() ? "Товар добавлен" : "Ошибка: " + response.getMessage());
        } catch (Exception e) {
            logger.error("Ошибка при добавлении товара", e);
        }
    }

    private void updateProduct() {
        viewAllProducts();
        try {
            System.out.print("Введите ID товара: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Новое название: ");
            String name = scanner.nextLine();
            System.out.print("Новая цена: ");
            double price = Double.parseDouble(scanner.nextLine());
            System.out.print("Новое количество: ");
            int quantity = Integer.parseInt(scanner.nextLine());
            Product product = new Product(id, name, price, quantity);
            Response response = client.sendRequest(Operation.UPDATE_PRODUCT, product);
            System.out.println(response.isSuccess() ? "Товар обновлён" : "Ошибка: " + response.getMessage());
        } catch (Exception e) {
            logger.error("Ошибка при обновлении товара", e);
        }
    }

    private void deleteProduct() {
        viewAllProducts();
        try {
            System.out.print("Введите ID товара для удаления: ");
            int id = Integer.parseInt(scanner.nextLine());
            Response response = client.sendRequest(Operation.DELETE_PRODUCT, id);
            System.out.println(response.isSuccess() ? "Товар удалён" : "Ошибка: " + response.getMessage());
        } catch (Exception e) {
            logger.error("Ошибка при удалении товара", e);
        }
    }

    private void viewAllUsers() {
        try {
            Response response = client.sendRequest(Operation.GET_ALL_USERS, null);
            if (response.isSuccess()) {
                List<User> users = (List<User>) response.getData();
                System.out.println("\n--- Все пользователи ---");
                users.forEach(u -> System.out.println(
                        "ID: " + u.getId() +
                                " | " + u.getUsername() +
                                " | Роль: " + u.getRole()
                ));
            }
        } catch (Exception e) {
            logger.error("Ошибка при получении пользователей", e);
        }
    }

    private void viewAllOrders() {
        try {
            Response response = client.sendRequest(Operation.GET_ALL_ORDERS, null);
            if (response.isSuccess()) {
                List<Order> orders = (List<Order>) response.getData();
                if (orders.isEmpty()) {
                    System.out.println("Заказов нет");
                } else {
                    System.out.println("\n--- Все заказы ---");
                    orders.forEach(o -> System.out.println(
                            "ID заказа: " + o.getId() +
                                    " | Пользователь ID: " + o.getUserId() +
                                    " | Товар ID: " + o.getProductId() +
                                    " | Количество: " + o.getQuantity() + " шт." +
                                    " | Сумма: " + o.getTotalPrice() + " руб." +
                                    " | Дата: " + o.getCreatedAt()
                    ));
                }
            }
        } catch (Exception e) {
            logger.error("Ошибка при получении всех заказов", e);
        }
    }

    private boolean isAdmin() {
        if (!currentUser.getRole().equals("ADMIN")) {
            System.out.println("Доступ запрещён");
            return false;
        }
        return true;
    }
}