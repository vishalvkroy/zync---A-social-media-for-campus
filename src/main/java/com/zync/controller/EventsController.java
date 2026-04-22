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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class EventsController implements Initializable {

    private final ApiClient apiClient;

    @FXML private VBox eventsContainer;
    @FXML private Button loadMoreBtn;

    private int currentPage = 0;
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadEvents(0, true);
    }

    @FXML
    public void loadMore() {
        currentPage++;
        loadEvents(currentPage, false);
    }

    @FXML
    public void showCreateDialog() {
        Dialog<CreateEventRequest> dialog = new Dialog<>();
        dialog.setTitle("Create Event");

        ButtonType createBtn = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField titleField    = new TextField(); titleField.setPromptText("Event title");
        TextField typeField     = new TextField(); typeField.setPromptText("Type (Hackathon, Workshop…)");
        TextField locationField = new TextField(); locationField.setPromptText("Location / Online");
        TextField dateField     = new TextField(); dateField.setPromptText("Date (YYYY-MM-DDTHH:MM)");
        TextArea  descField     = new TextArea();  descField.setPromptText("Description"); descField.setPrefRowCount(3);

        grid.addRow(0, new Label("Title:"),    titleField);
        grid.addRow(1, new Label("Type:"),     typeField);
        grid.addRow(2, new Label("Location:"), locationField);
        grid.addRow(3, new Label("Date:"),     dateField);
        grid.addRow(4, new Label("Desc:"),     descField);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn != createBtn) return null;
            CreateEventRequest req = new CreateEventRequest();
            req.setTitle(titleField.getText());
            req.setEventType(typeField.getText());
            req.setLocation(locationField.getText());
            req.setDescription(descField.getText());
            try { req.setEventDate(LocalDateTime.parse(dateField.getText())); }
            catch (Exception ignored) {}
            return req;
        });

        dialog.showAndWait().ifPresent(req -> {
            if (req == null || req.getTitle().isBlank()) return;
            CompletableFuture.supplyAsync(() -> {
                try { return apiClient.post("/api/events", req, EventDTO.class); }
                catch (Exception e) { throw new RuntimeException(e); }
            }).thenAcceptAsync(dto ->
                    Platform.runLater(() -> eventsContainer.getChildren().add(0, buildCard(dto))),
                    Platform::runLater);
        });
    }

    private void loadEvents(int page, boolean clear) {
        CompletableFuture.supplyAsync(() -> {
            try {
                String raw = apiClient.get("/api/events?page=" + page + "&size=10", String.class);
                JsonNode node = mapper.readTree(raw);
                return mapper.convertValue(node.get("content"), new TypeReference<List<EventDTO>>(){});
            } catch (Exception e) { return List.<EventDTO>of(); }
        }).thenAcceptAsync(list -> Platform.runLater(() -> {
            if (clear) eventsContainer.getChildren().clear();
            list.forEach(dto -> eventsContainer.getChildren().add(buildCard(dto)));
            loadMoreBtn.setVisible(!list.isEmpty());
        }), Platform::runLater);
    }

    private VBox buildCard(EventDTO dto) {
        VBox card = new VBox(10);
        card.getStyleClass().add("post-card");
        card.setPadding(new Insets(16));

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label typeBadge = new Label(dto.getEventType() != null ? dto.getEventType() : "EVENT");
        typeBadge.getStyleClass().addAll("badge", "badge-general");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label rsvpLabel = new Label("👥 " + dto.getRsvpCount() + " going");
        rsvpLabel.getStyleClass().add("post-meta");
        header.getChildren().addAll(typeBadge, spacer, rsvpLabel);

        Label title = new Label(dto.getTitle());
        title.getStyleClass().add("hack-title");
        title.setWrapText(true);

        HBox meta = new HBox(20);
        if (dto.getEventDate() != null) {
            Label date = new Label("📅 " + dto.getEventDate().format(FMT));
            date.getStyleClass().add("post-meta");
            meta.getChildren().add(date);
        }
        if (dto.getLocation() != null && !dto.getLocation().isBlank()) {
            Label loc = new Label("📍 " + dto.getLocation());
            loc.getStyleClass().add("post-meta");
            meta.getChildren().add(loc);
        }

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Label desc = new Label(dto.getDescription());
            desc.setWrapText(true);
            desc.getStyleClass().add("post-content");
            card.getChildren().addAll(header, title, desc, meta);
        } else {
            card.getChildren().addAll(header, title, meta);
        }

        Button rsvpBtn = new Button("RSVP");
        rsvpBtn.getStyleClass().add("btn-primary");
        rsvpBtn.setOnAction(e -> {
            CompletableFuture.supplyAsync(() -> {
                try { return apiClient.post("/api/events/" + dto.getId() + "/rsvp", null, EventDTO.class); }
                catch (Exception ex) { throw new RuntimeException(ex); }
            }).thenAcceptAsync(updated -> Platform.runLater(() -> {
                rsvpLabel.setText("👥 " + updated.getRsvpCount() + " going");
                rsvpBtn.setText("RSVP'd ✓");
                rsvpBtn.setDisable(true);
            }), Platform::runLater);
        });
        card.getChildren().add(rsvpBtn);
        return card;
    }
}
