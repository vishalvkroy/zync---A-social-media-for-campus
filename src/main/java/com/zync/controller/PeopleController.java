package com.zync.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zync.dto.*;
import com.zync.util.*;
import javafx.application.Platform;
import javafx.fxml.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class PeopleController implements Initializable {

    private final ApiClient apiClient;
    private final SessionState session;

    @FXML private VBox peopleContainer;
    @FXML private TextField searchField;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadUsers("");
        searchField.textProperty().addListener((obs, o, q) -> loadUsers(q.trim()));
    }

    @FXML
    public void search() { loadUsers(searchField.getText().trim()); }

    private void loadUsers(String query) {
        String path = "/api/users/search?q=" + (query == null ? "" : query);
        CompletableFuture.supplyAsync(() -> {
            try { return apiClient.get(path, new TypeReference<List<UserDTO>>() {}); }
            catch (Exception e) { return List.<UserDTO>of(); }
        }).thenAcceptAsync(users -> Platform.runLater(() -> {
            peopleContainer.getChildren().clear();
            if (users.isEmpty()) {
                Label empty = new Label("No users found.");
                empty.getStyleClass().add("post-meta");
                peopleContainer.getChildren().add(empty);
                return;
            }
            users.forEach(u -> peopleContainer.getChildren().add(buildUserCard(u)));
        }), Platform::runLater);
    }

    private HBox buildUserCard(UserDTO user) {
        HBox card = new HBox(14);
        card.getStyleClass().add("content-card");
        card.setPadding(new Insets(14, 16, 14, 16));
        card.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(user.getName().substring(0, 1).toUpperCase());
        avatar.getStyleClass().add("avatar-circle");

        VBox info = new VBox(4);
        Label name = new Label(user.getName());
        name.getStyleClass().add("post-author-name");

        String metaStr = "";
        if (user.getBranch() != null) metaStr += user.getBranch();
        if (user.getYear() != null) metaStr += (metaStr.isEmpty() ? "" : " · ") + "Year " + user.getYear();
        if (user.getReputation() != null && user.getReputation() > 0)
            metaStr += (metaStr.isEmpty() ? "" : " · ") + "⭐ " + user.getReputation();
        Label meta = new Label(metaStr);
        meta.getStyleClass().add("post-meta");

        if (user.getBio() != null && !user.getBio().isBlank()) {
            Label bio = new Label(user.getBio().length() > 80
                    ? user.getBio().substring(0, 80) + "…" : user.getBio());
            bio.getStyleClass().add("card-meta");
            bio.setWrapText(true);
            info.getChildren().addAll(name, meta, bio);
        } else {
            info.getChildren().addAll(name, meta);
        }

        if (user.getSkills() != null && !user.getSkills().isEmpty()) {
            HBox skills = new HBox(6);
            user.getSkills().stream().limit(4).forEach(s -> {
                Label chip = new Label(s);
                chip.getStyleClass().add("skill-chip");
                skills.getChildren().add(chip);
            });
            info.getChildren().add(skills);
        }

        HBox.setHgrow(info, Priority.ALWAYS);

        VBox actions = new VBox(6);
        actions.setAlignment(Pos.CENTER);

        boolean isMe = session.getCurrentUser() != null &&
                       session.getCurrentUser().getId().equals(user.getId());

        if (!isMe) {
            Button followBtn = new Button("Follow");
            followBtn.getStyleClass().add("btn-accent-sm");
            followBtn.setOnAction(e -> followUser(user.getId(), followBtn));

            Button msgBtn = new Button("Message");
            msgBtn.getStyleClass().add("btn-ghost");
            msgBtn.setOnAction(e -> startConversation(user));

            actions.getChildren().addAll(followBtn, msgBtn);
        }

        card.getChildren().addAll(avatar, info, actions);
        return card;
    }

    private void followUser(Long userId, Button btn) {
        btn.setDisable(true);
        CompletableFuture.supplyAsync(() -> {
            try { return apiClient.post("/api/social/follow/" + userId, null, String.class); }
            catch (Exception e) { return "ERROR"; }
        }).thenAcceptAsync(result -> Platform.runLater(() -> {
            btn.setDisable(false);
            if ("FOLLOWING".equals(result)) {
                btn.setText("Following ✓");
                btn.getStyleClass().setAll("btn-ghost");
            } else if ("REQUESTED".equals(result)) {
                btn.setText("Requested");
                btn.getStyleClass().setAll("btn-ghost");
            }
        }), Platform::runLater);
    }

    private void startConversation(UserDTO user) {
        StartConversationRequest req = new StartConversationRequest();
        req.setUserId(user.getId());
        CompletableFuture.supplyAsync(() -> {
            try { return apiClient.post("/api/v2/messages/conversations", req, ConversationSummaryDTO.class); }
            catch (Exception e) { return null; }
        });
    }
}
