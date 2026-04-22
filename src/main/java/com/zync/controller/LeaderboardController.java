package com.zync.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zync.dto.UserDTO;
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
public class LeaderboardController implements Initializable {

    private final ApiClient apiClient;

    @FXML private VBox leaderboardContainer;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.get("/api/users/leaderboard",
                        new TypeReference<List<UserDTO>>(){});
            } catch (Exception e) { return List.<UserDTO>of(); }
        }).thenAcceptAsync(users -> Platform.runLater(() -> {
            leaderboardContainer.getChildren().clear();
            for (int i = 0; i < users.size(); i++) {
                leaderboardContainer.getChildren().add(buildRow(i + 1, users.get(i)));
            }
        }), Platform::runLater);
    }

    private HBox buildRow(int rank, UserDTO user) {
        HBox row = new HBox(14);
        row.getStyleClass().add("post-card");
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setAlignment(Pos.CENTER_LEFT);

        // Rank medal
        String medal = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : "#" + rank;
        Label rankLabel = new Label(medal);
        rankLabel.getStyleClass().add("rank-label");
        rankLabel.setMinWidth(40);

        // Avatar
        Label avatar = new Label(user.getName().substring(0, 1).toUpperCase());
        avatar.getStyleClass().add("avatar-circle");

        // Name + branch
        VBox info = new VBox(2);
        Label name = new Label(user.getName());
        name.getStyleClass().add("post-author-name");
        String metaStr = user.getBranch() != null ? user.getBranch() : "";
        if (user.getYear() != null) metaStr += (metaStr.isEmpty() ? "" : " · ") + "Year " + user.getYear();
        Label meta = new Label(metaStr);
        meta.getStyleClass().add("post-meta");
        info.getChildren().addAll(name, meta);
        HBox.setHgrow(info, Priority.ALWAYS);

        // Reputation
        Label rep = new Label("⭐ " + user.getReputation() + " pts");
        rep.getStyleClass().add("rep-label");

        row.getChildren().addAll(rankLabel, avatar, info, rep);
        return row;
    }
}
