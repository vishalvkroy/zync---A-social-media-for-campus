package com.zync.controller;

import com.zync.dto.*;
import com.zync.util.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class LoginController {

    private final ApiClient apiClient;
    private final SessionState session;
    private final ApplicationContext ctx;

    @FXML private VBox loginForm, registerForm;
    @FXML private Button loginTabBtn, registerTabBtn;
    @FXML private TextField loginEmail, regName, regEmail, regBranch, regYear;
    @FXML private PasswordField loginPassword, regPassword;
    @FXML private Label loginError, regError, authTitle, authSubtitle;

    @FXML
    public void showLogin() {
        loginForm.setVisible(true);     loginForm.setManaged(true);
        registerForm.setVisible(false); registerForm.setManaged(false);
        loginTabBtn.getStyleClass().add("tab-active");
        registerTabBtn.getStyleClass().remove("tab-active");
        authTitle.setText("Welcome back 👋");
        authSubtitle.setText("Sign in to your campus account");
    }

    @FXML
    public void showRegister() {
        registerForm.setVisible(true);  registerForm.setManaged(true);
        loginForm.setVisible(false);    loginForm.setManaged(false);
        registerTabBtn.getStyleClass().add("tab-active");
        loginTabBtn.getStyleClass().remove("tab-active");
        authTitle.setText("Join Zync 🚀");
        authSubtitle.setText("Create your campus account");
    }

    @FXML
    public void handleLogin() {
        String email = loginEmail.getText().trim();
        String pass  = loginPassword.getText();
        if (email.isEmpty() || pass.isEmpty()) {
            showError(loginError, "Please fill in all fields");
            return;
        }
        hideError(loginError);

        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(pass);

        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.post("/api/auth/login", req, AuthResponse.class);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }
        }).thenAcceptAsync(auth -> {
            session.setToken(auth.getToken());
            session.setCurrentUser(auth.getUser());
            Platform.runLater(this::openMainWindow);
        }, Platform::runLater).exceptionally(ex -> {
            Platform.runLater(() -> showError(loginError, "Invalid email or password"));
            return null;
        });
    }

    @FXML
    public void handleRegister() {
        String name  = regName.getText().trim();
        String email = regEmail.getText().trim();
        String pass  = regPassword.getText();
        String branch = regBranch.getText().trim();
        String yearStr = regYear.getText().trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            showError(regError, "Name, email and password are required");
            return;
        }
        hideError(regError);

        RegisterRequest req = new RegisterRequest();
        req.setName(name);
        req.setEmail(email);
        req.setPassword(pass);
        req.setBranch(branch.isEmpty() ? null : branch);
        if (!yearStr.isEmpty()) {
            try { req.setYear(Integer.parseInt(yearStr)); }
            catch (NumberFormatException e) { showError(regError, "Year must be a number"); return; }
        }

        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.post("/api/auth/register", req, AuthResponse.class);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }
        }).thenAcceptAsync(auth -> {
            session.setToken(auth.getToken());
            session.setCurrentUser(auth.getUser());
            Platform.runLater(this::openMainWindow);
        }, Platform::runLater).exceptionally(ex -> {
            Platform.runLater(() -> showError(regError, "Registration failed. Email may already be in use."));
            return null;
        });
    }

    private void openMainWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/main.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();
            Scene scene = new Scene(root, 1200, 750);
            scene.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource("/css/zync.css")).toExternalForm());
            Stage stage = (Stage) loginEmail.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showError(Label label, String msg) {
        label.setText(msg);
        label.setVisible(true);
        label.setManaged(true);
    }

    private void hideError(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }
}
