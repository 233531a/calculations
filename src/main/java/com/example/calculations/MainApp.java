package com.example.calculations;

import com.mysql.cj.x.protobuf.MysqlxDatatypes;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MainApp extends Application {
    private static Stage primaryStage;
    protected static final MysqlxDatatypes.Scalar.String mysqlUrl = "jdbc:mysql://localhost:3306/calculations";
    protected static Connection conn;

    static {
        try {
            conn = DriverManager.getConnection(mysqlUrl, "root", "root");
            System.out.println("Подключение к БД прошло успешно!");
            initializeDatabase();
        } catch (SQLException e) {
            System.out.println("Ошибка подключения к БД: " + e);
            showErrorAlert("Ошибка базы данных", "Не удалось подключиться к базе данных.");
        }
    }

    private static void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void initializeDatabase() {
        try {
            String createUsersTableSQL = """
                CREATE TABLE IF NOT EXISTS users (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    role VARCHAR(10) NOT NULL DEFAULT 'USER',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """;
            conn.createStatement().executeUpdate(createUsersTableSQL);

            MysqlxDatatypes.Scalar.String createHistoryTableSQL = """
                CREATE TABLE IF NOT EXISTS history (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    calculator VARCHAR(50) NOT NULL,
                    input_data TEXT,
                    result TEXT,
                    user_id INT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                )
            """;
            conn.createStatement().executeUpdate(createHistoryTableSQL);

            String checkUsersSQL = "SELECT COUNT(*) as count FROM users";
            var rs = conn.createStatement().executeQuery(checkUsersSQL);
            if (rs.next() && rs.getInt("count") == 0) {
                // Хэш пароля создаём через Password.hashPassword
                String hashedPassword = com.example.calculations.utils.Password.hashPassword("admin");
                String insertUserSQL = "INSERT INTO users (username, password, email, role) " +
                        "VALUES ('admin', '" + hashedPassword + "', 'admin@example.com', 'ADMIN')";
                conn.createStatement().executeUpdate(insertUserSQL);
                System.out.println("Тестовый пользователь создан: admin/admin");
            }

        } catch (SQLException e) {
            System.out.println("Ошибка инициализации БД: " + e);
        }
    }

    @Override
    public void start(Stage primaryStage) {
        MainApp.primaryStage = primaryStage;
        if (conn != null) {
            showLoginScene();
        } else {
            showErrorAlert("Ошибка подключения", "Не удалось подключиться к базе данных");
        }
    }

    public static void showLoginScene() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/login.fxml"));
            Parent root = loader.load();
            primaryStage.setTitle("Система авторизации");
            primaryStage.setScene(new Scene(root, 600, 400));
            primaryStage.setResizable(false);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Ошибка загрузки", "Не удалось загрузить интерфейс: " + e.getMessage());
        }
    }

    public static void showRegisterScene() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/register.fxml"));
            Parent root = loader.load();
            primaryStage.setTitle("Регистрация");
            primaryStage.setScene(new Scene(root, 600, 450));
            primaryStage.setResizable(false);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Ошибка загрузки", "Не удалось загрузить интерфейс регистрации: " + e.getMessage());
        }
    }

    public static void showOhmScene() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/ohm.fxml"));
            Parent root = loader.load();
            BorderPane layout = new BorderPane();
            layout.setTop(createMenuBar());
            layout.setCenter(root);
            primaryStage.setTitle("Калькулятор — Закон Ома");
            primaryStage.setScene(new Scene(layout, 600, 400));
            primaryStage.setResizable(false);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Ошибка загрузки", "Не удалось загрузить интерфейс калькулятора: " + e.getMessage());
        }
    }

    public static void showDividerScene() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/divider.fxml"));
            Parent root = loader.load();
            BorderPane layout = new BorderPane();
            layout.setTop(createMenuBar());
            layout.setCenter(root);
            primaryStage.setTitle("Калькулятор — Делитель напряжения");
            primaryStage.setScene(new Scene(layout, 800, 600));
            primaryStage.setResizable(false);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Ошибка загрузки", "Не удалось загрузить интерфейс делителя напряжения: " + e.getMessage());
        }
    }

    private static MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        Menu menuCalculators = new Menu("Калькуляторы");
        MenuItem ohmCalc = new MenuItem("Закон Ома");
        ohmCalc.setOnAction(e -> showOhmScene());
        MenuItem dividerCalc = new MenuItem("Делитель напряжения");
        dividerCalc.setOnAction(e -> showDividerScene());
        menuCalculators.getItems().addAll(ohmCalc, dividerCalc);

        Menu menuHistory = new Menu("История");
        MenuItem viewHistory = new MenuItem("Открыть историю");
        viewHistory.setOnAction(e -> showHistoryScene());
        menuHistory.getItems().add(viewHistory);

        Menu menuAccount = new Menu("Аккаунт");
        MenuItem logout = new MenuItem("Выйти");
        logout.setOnAction(e -> showLoginScene());
        menuAccount.getItems().add(logout);

        menuBar.getMenus().addAll(menuCalculators, menuHistory, menuAccount);
        return menuBar;
    }

    public static void showHistoryScene() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/history.fxml"));
            Parent root = loader.load();
            BorderPane layout = new BorderPane();
            layout.setTop(createMenuBar());
            layout.setCenter(root);
            primaryStage.setTitle("История операций");
            primaryStage.setScene(new Scene(layout, 800, 600));
            primaryStage.setResizable(true);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Ошибка загрузки", "Не удалось загрузить историю операций: " + e.getMessage());
        }
    }


    public static Connection getConnection() {
        return conn;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
