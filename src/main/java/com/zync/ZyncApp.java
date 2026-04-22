package com.zync;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Objects;

/**
 * Zync - Campus Social Network
 * Main entry point: launches Spring Boot backend, then opens JavaFX window.
 */
public class ZyncApp extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        // Start Spring Boot (embedded Tomcat on port 8080) in background
        springContext = new SpringApplicationBuilder(ZyncServer.class)
                .headless(false)
                .run();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/login.fxml")
        );
        // Let Spring inject into JavaFX controllers
        loader.setControllerFactory(springContext::getBean);

        Parent root = loader.load();
        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/css/zync.css")).toExternalForm()
        );

        primaryStage.setTitle("Zync — Campus Social Network");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        // Try to set app icon if exists
        try {
            primaryStage.getIcons().add(
                new Image(Objects.requireNonNull(getClass().getResourceAsStream("/static/icon.png")))
            );
        } catch (Exception ignored) {}

        primaryStage.show();
    }

    @Override
    public void stop() {
        springContext.close();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
