package com.zync.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
public class HackathonsController implements Initializable {

    private final ApiClient apiClient;
    private final SessionState session;

    @FXML private VBox hackathonContainer;
    @FXML private TextField skillFilter;
    @FXML private Button loadMoreBtn;

    private int currentPage = 0;
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadRequests(0, true);
        skillFilter.setOnAction(e -> filterBySkill());
    }

    @FXML
    public void loadMore() {
        currentPage++;
        loadRequests(currentPage, false);
    }

    @FXML
    public void showCreateDialog() {
        Dialog<CreateHackathonRequest> dialog = new Dialog<>();
        dialog.setTitle("Post Hackathon Request");
        dialog.setHeaderText("Find your dream team");

        ButtonType postBtn = new ButtonType("Post", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(postBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField titleField    = new TextField(); titleField.setPromptText("Title");
        TextField hackNameField = new TextField(); hackNameField.setPromptText("Hackathon name");
        TextField skillsField   = new TextField(); skillsField.setPromptText("Required skills (comma-separated)");
        TextField durationField = new TextField(); durationField.setPromptText("Duration (e.g. 48 hours)");
        Spinner<Integer> slots  = new Spinner<>(1, 6, 2);
        TextArea descField      = new TextArea(); descField.setPromptText("Description"); descField.setPrefRowCount(3);

        grid.addRow(0, new Label("Title:"),       titleField);
        grid.addRow(1, new Label("Hackathon:"),   hackNameField);
        grid.addRow(2, new Label("Skills:"),      skillsField);
        grid.addRow(3, new Label("Duration:"),    durationField);
        grid.addRow(4, new Label("Slots:"),       slots);
        grid.addRow(5, new Label("Description:"), descField);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn == postBtn) {
                CreateHackathonRequest req = new CreateHackathonRequest();
                req.setTitle(titleField.getText());
                req.setHackathonName(hackNameField.getText());
                req.setRequiredSkills(skillsField.getText());
                req.setDuration(durationField.getText());
                req.setSlotsAvailable(slots.getValue());
                req.setDescription(descField.getText());
                return req;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(req -> {
            if (req.getTitle().isBlank()) return;
            CompletableFuture.supplyAsync(() -> {
                try { return apiClient.post("/api/hackathons", req, HackathonRequestDTO.class); }
                catch (Exception e) { throw new RuntimeException(e); }
            }).thenAcceptAsync(dto ->
                    Platform.runLater(() -> hackathonContainer.getChildren().add(0, buildCard(dto))),
                    Platform::runLater);
        });
    }

    private void filterBySkill() {
        String skill = skillFilter.getText().trim();
        if (skill.isEmpty()) { loadRequests(0, true); return; }
        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.get("/api/hackathons/search?skill=" + skill,
                        new TypeReference<List<HackathonRequestDTO>>(){});
            } catch (Exception e) { return List.<HackathonRequestDTO>of(); }
        }).thenAcceptAsync(list -> Platform.runLater(() -> {
            hackathonContainer.getChildren().clear();
            list.forEach(dto -> hackathonContainer.getChildren().add(buildCard(dto)));
            loadMoreBtn.setVisible(false);
        }), Platform::runLater);
    }

    private void loadRequests(int page, boolean clear) {
        CompletableFuture.supplyAsync(() -> {
            try {
                String raw = apiClient.get("/api/hackathons?page=" + page + "&size=10", String.class);
                JsonNode node = mapper.readTree(raw);
                return mapper.convertValue(node.get("content"),
                        new TypeReference<List<HackathonRequestDTO>>(){});
            } catch (Exception e) { return List.<HackathonRequestDTO>of(); }
        }).thenAcceptAsync(list -> Platform.runLater(() -> {
            if (clear) hackathonContainer.getChildren().clear();
            list.forEach(dto -> hackathonContainer.getChildren().add(buildCard(dto)));
            loadMoreBtn.setVisible(!list.isEmpty());
        }), Platform::runLater);
    }

    private VBox buildCard(HackathonRequestDTO dto) {
        VBox card = new VBox(10);
        card.getStyleClass().add("post-card");
        card.setPadding(new Insets(16));

        // Header row
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(dto.getOwner().getName().substring(0, 1).toUpperCase());
        avatar.getStyleClass().add("avatar-circle");
        VBox ownerInfo = new VBox(2);
        Label ownerName = new Label(dto.getOwner().getName());
        ownerName.getStyleClass().add("post-author-name");
        Label hackName = new Label(dto.getHackathonName() != null ? dto.getHackathonName() : "");
        hackName.getStyleClass().add("post-meta");
        ownerInfo.getChildren().addAll(ownerName, hackName);

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label statusBadge = new Label(dto.getStatus());
        statusBadge.getStyleClass().addAll("badge",
                "OPEN".equals(dto.getStatus()) ? "badge-general" : "badge-achievement");
        header.getChildren().addAll(avatar, ownerInfo, spacer, statusBadge);

        // Title
        Label title = new Label(dto.getTitle());
        title.getStyleClass().add("hack-title");
        title.setWrapText(true);

        // Skills chips
        HBox skillsRow = new HBox(6);
        skillsRow.setAlignment(Pos.CENTER_LEFT);
        if (dto.getRequiredSkills() != null && !dto.getRequiredSkills().isBlank()) {
            for (String s : dto.getRequiredSkills().split(",")) {
                Label chip = new Label(s.trim());
                chip.getStyleClass().add("skill-chip");
                skillsRow.getChildren().add(chip);
            }
        }

        // Footer
        HBox footer = new HBox(16);
        footer.setAlignment(Pos.CENTER_LEFT);
        if (dto.getDuration() != null) {
            Label dur = new Label("⏱ " + dto.getDuration());
            dur.getStyleClass().add("post-meta");
            footer.getChildren().add(dur);
        }
        Label slots = new Label("👥 " + dto.getSlotsAvailable() + " slots");
        slots.getStyleClass().add("post-meta");

        // Apply button (only if open and not own post)
        Button applyBtn = new Button("Apply to Join");
        applyBtn.getStyleClass().add("btn-primary");
        Region fbSpacer = new Region(); HBox.setHgrow(fbSpacer, Priority.ALWAYS);
        footer.getChildren().addAll(slots, fbSpacer, applyBtn);

        boolean isOwner = dto.getOwner().getId().equals(session.getCurrentUser().getId());
        if (isOwner) {
            applyBtn.setText("Close Request");
            applyBtn.getStyleClass().setAll("btn-ghost");
            applyBtn.setOnAction(e -> closeRequest(dto.getId(), card));
        } else {
            applyBtn.setOnAction(e -> {
                applyBtn.setText("Applied ✓");
                applyBtn.setDisable(true);
            });
        }

        card.getChildren().addAll(header, title, skillsRow, footer);
        return card;
    }

    private void closeRequest(Long id, VBox card) {
        CompletableFuture.supplyAsync(() -> {
            try { return apiClient.put("/api/hackathons/" + id + "/close", null, HackathonRequestDTO.class); }
            catch (Exception e) { throw new RuntimeException(e); }
        }).thenAcceptAsync(updated -> Platform.runLater(() -> {
            hackathonContainer.getChildren().remove(card);
        }), Platform::runLater);
    }
}
