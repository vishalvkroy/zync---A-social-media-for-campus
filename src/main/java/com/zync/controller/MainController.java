package com.zync.controller;

import com.zync.util.SessionState;
import javafx.application.Platform;
import javafx.fxml.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class MainController implements Initializable {

    private final SessionState session;
    private final ApplicationContext ctx;

    @FXML private StackPane contentArea;
    @FXML private Label sidebarName, sidebarBranch, sidebarAvatar;
    @FXML private Button navFeed, navHackathons, navEvents, navMessages, navPeople, navLeaderboard, navProfile;

    private Button activeNav;

    @Override
    public void initialize(java.net.URL url, java.util.ResourceBundle rb) {
        // Populate sidebar with user info
        if (session.getCurrentUser() != null) {
            sidebarName.setText(session.getCurrentUser().getName());
            String meta = "";
            if (session.getCurrentUser().getBranch() != null) meta += session.getCurrentUser().getBranch();
            if (session.getCurrentUser().getYear() != null)   meta += " · Year " + session.getCurrentUser().getYear();
            sidebarBranch.setText(meta);
            String initial = session.getCurrentUser().getName().substring(0, 1).toUpperCase();
            sidebarAvatar.setText(initial);
        }
        activeNav = navFeed;
        showFeed();
    }

    @FXML public void showFeed()        { navigateTo("feed.fxml",        navFeed); }
    @FXML public void showHackathons()  { navigateTo("hackathons.fxml",  navHackathons); }
    @FXML public void showEvents()      { navigateTo("events.fxml",      navEvents); }
    @FXML public void showMessages()    { navigateTo("messages.fxml",    navMessages); }
    @FXML public void showPeople()      { navigateTo("people.fxml",      navPeople); }
    @FXML public void showLeaderboard() { navigateTo("leaderboard.fxml", navLeaderboard); }
    @FXML public void showProfile()      { navigateTo("profile.fxml",     navProfile); }

    private void navigateTo(String fxmlFile, Button btn) {
        try {
            if (activeNav != null) activeNav.getStyleClass().remove("nav-active");
            btn.getStyleClass().add("nav-active");
            activeNav = btn;

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
            loader.setControllerFactory(ctx::getBean);
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void signOut() {
        session.clear();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();
            Scene scene = new Scene(root, 1200, 750);
            scene.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource("/css/zync.css")).toExternalForm());
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
