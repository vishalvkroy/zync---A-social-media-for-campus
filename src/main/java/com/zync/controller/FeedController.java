package com.zync.controller;

import com.fasterxml.jackson.core.type.TypeReference;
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
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class FeedController implements Initializable {

    private final ApiClient apiClient;
    private final SessionState session;

    @FXML private VBox postsContainer;
    @FXML private VBox rightPanel;
    @FXML private TextArea postInput;
    @FXML private ComboBox<String> postTypeBox;
    @FXML private Button loadMoreBtn;
    @FXML private Label composeAvatar;

    private int currentPage = 0;
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        postTypeBox.getItems().addAll("GENERAL", "ACHIEVEMENT", "PROJECT", "QUESTION", "RESOURCE", "INTERNSHIP");
        postTypeBox.setValue("GENERAL");

        if (session.getCurrentUser() != null) {
            composeAvatar.setText(session.getCurrentUser().getName().substring(0, 1).toUpperCase());
        }

        loadPosts(0, true);
        buildRightPanel();
    }

    @FXML
    public void createPost() {
        String content = postInput.getText().trim();
        if (content.isEmpty()) return;

        CreatePostRequest req = new CreatePostRequest();
        req.setContent(content);
        req.setPostType(postTypeBox.getValue());

        postInput.setDisable(true);
        CompletableFuture.supplyAsync(() -> {
            try { return apiClient.post("/api/posts", req, PostDTO.class); }
            catch (Exception e) { throw new RuntimeException(e); }
        }).thenAcceptAsync(post -> Platform.runLater(() -> {
            postInput.clear();
            postInput.setDisable(false);
            postsContainer.getChildren().add(0, buildPostCard(post));
        }), Platform::runLater).exceptionally(ex -> {
            Platform.runLater(() -> postInput.setDisable(false));
            return null;
        });
    }

    @FXML
    public void loadMore() {
        currentPage++;
        loadPosts(currentPage, false);
    }

    private void loadPosts(int page, boolean clear) {
        CompletableFuture.supplyAsync(() -> {
            try {
                String raw = apiClient.get("/api/posts?page=" + page + "&size=10", String.class);
                var node = mapper.readTree(raw);
                return mapper.convertValue(node.get("content"), new TypeReference<List<PostDTO>>() {});
            } catch (Exception e) {
                // 🔴 CRITICAL: This was swallowing errors silently!
                System.err.println("❌ ERROR loading posts: " + e.getMessage());
                e.printStackTrace();
                return List.<PostDTO>of(); // Return empty list instead of crashing
            }
        }).thenAcceptAsync(posts -> Platform.runLater(() -> {
            if (clear) postsContainer.getChildren().clear();
            posts.forEach(p -> postsContainer.getChildren().add(buildPostCard(p)));
            loadMoreBtn.setVisible(!posts.isEmpty());
            loadMoreBtn.setManaged(!posts.isEmpty());
        }), Platform::runLater);
    }

    private VBox buildPostCard(PostDTO post) {
        VBox card = new VBox(0);
        card.getStyleClass().add("ig-post-card");

        // ── Header ──────────────────────────────────────────────
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 16, 12, 16));

        Label avatar = new Label(initial(post.getUser().getName()));
        avatar.getStyleClass().add("ig-avatar");

        VBox info = new VBox(1);
        Label nameLabel = new Label(post.getUser().getName());
        nameLabel.getStyleClass().add("ig-author");
        String metaText = (post.getUser().getBranch() != null ? post.getUser().getBranch() + " · " : "")
                + relativeTime(post.getCreatedAt());
        Label metaLabel = new Label(metaText);
        metaLabel.getStyleClass().add("ig-meta");
        info.getChildren().addAll(nameLabel, metaLabel);

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label(post.getPostType());
        badge.getStyleClass().addAll("ig-badge", "badge-" + post.getPostType().toLowerCase());

        header.getChildren().addAll(avatar, info, spacer, badge);

        // ── Content ──────────────────────────────────────────────
        Label content = new Label(post.getContent());
        content.setWrapText(true);
        content.getStyleClass().add("ig-content");
        content.setPadding(new Insets(0, 16, 14, 16));
        content.setMaxWidth(Double.MAX_VALUE);

        // ── Divider ──────────────────────────────────────────────
        Separator sep = new Separator();
        sep.getStyleClass().add("ig-sep");

        // ── Actions ──────────────────────────────────────────────
        HBox actions = new HBox(0);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(4, 8, 4, 8));

        Button likeBtn = new Button("♥  " + post.getLikes());
        likeBtn.getStyleClass().add("ig-action-btn");
        likeBtn.setOnAction(e -> {
            likePost(post.getId(), likeBtn);
            likeBtn.getStyleClass().add("ig-action-liked");
        });

        Button commentBtn = new Button("💬  " + post.getCommentCount());
        commentBtn.getStyleClass().add("ig-action-btn");

        actions.getChildren().addAll(likeBtn, commentBtn);
        card.getChildren().addAll(header, content, sep, actions);
        return card;
    }

    private void likePost(Long postId, Button btn) {
        CompletableFuture.supplyAsync(() -> {
            try { return apiClient.post("/api/posts/" + postId + "/like", null, PostDTO.class); }
            catch (Exception e) { throw new RuntimeException(e); }
        }).thenAcceptAsync(updated ->
                Platform.runLater(() -> btn.setText("♥  " + updated.getLikes())),
                Platform::runLater);
    }

    private void buildRightPanel() {
        if (rightPanel == null) return;

        // ── Profile card ─────────────────────────────────────────
        if (session.getCurrentUser() != null) {
            UserDTO me = session.getCurrentUser();
            VBox profileCard = new VBox(10);
            profileCard.getStyleClass().add("rp-card");
            profileCard.setPadding(new Insets(16));

            HBox profileRow = new HBox(12);
            profileRow.setAlignment(Pos.CENTER_LEFT);
            Label av = new Label(initial(me.getName()));
            av.getStyleClass().add("ig-avatar");
            VBox pInfo = new VBox(2);
            Label pName = new Label(me.getName());
            pName.getStyleClass().add("rp-name");
            String branch = (me.getBranch() != null ? me.getBranch() : "") +
                    (me.getYear() != null ? " · Year " + me.getYear() : "");
            Label pBranch = new Label(branch);
            pBranch.getStyleClass().add("rp-meta");
            pInfo.getChildren().addAll(pName, pBranch);
            profileRow.getChildren().addAll(av, pInfo);

            HBox repRow = new HBox(8);
            repRow.setAlignment(Pos.CENTER_LEFT);
            Label repIcon = new Label("⭐");
            Label repVal = new Label((me.getReputation() != null ? me.getReputation() : 0) + " reputation");
            repVal.getStyleClass().add("rp-rep");
            repRow.getChildren().addAll(repIcon, repVal);

            profileCard.getChildren().addAll(profileRow, repRow);

            if (me.getSkills() != null && !me.getSkills().isEmpty()) {
                FlowPane skills = new FlowPane(6, 6);
                me.getSkills().stream().limit(5).forEach(s -> {
                    Label chip = new Label(s);
                    chip.getStyleClass().add("skill-chip");
                    skills.getChildren().add(chip);
                });
                profileCard.getChildren().add(skills);
            }

            rightPanel.getChildren().add(profileCard);
        }

        // ── Upcoming Events ──────────────────────────────────────
        Label evTitle = new Label("📅  Upcoming Events");
        evTitle.getStyleClass().add("rp-section-title");
        rightPanel.getChildren().add(evTitle);

        CompletableFuture.supplyAsync(() -> {
            try {
                String raw = apiClient.get("/api/events?page=0&size=4", String.class);
                var node = mapper.readTree(raw);
                return mapper.convertValue(node.get("content"), new TypeReference<List<EventDTO>>() {});
            } catch (Exception e) { return List.<EventDTO>of(); }
        }).thenAcceptAsync(events -> Platform.runLater(() -> {
            events.stream().limit(3).forEach(ev -> {
                VBox evCard = new VBox(4);
                evCard.getStyleClass().add("rp-mini-card");
                evCard.setPadding(new Insets(10, 12, 10, 12));
                Label evName = new Label(ev.getTitle());
                evName.setWrapText(true);
                evName.getStyleClass().add("rp-card-title");
                String date = ev.getEventDate() != null
                        ? ev.getEventDate().format(DateTimeFormatter.ofPattern("dd MMM")) : "";
                Label evMeta = new Label("📅 " + date + "  ·  👥 " + ev.getRsvpCount() + " going");
                evMeta.getStyleClass().add("rp-meta");
                evCard.getChildren().addAll(evName, evMeta);
                rightPanel.getChildren().add(evCard);
            });
        }), Platform::runLater);

        // ── Open Hackathons ──────────────────────────────────────
        Label hackTitle = new Label("🚀  Open Teams");
        hackTitle.getStyleClass().add("rp-section-title");
        rightPanel.getChildren().add(hackTitle);

        CompletableFuture.supplyAsync(() -> {
            try {
                String raw = apiClient.get("/api/hackathons?page=0&size=4", String.class);
                var node = mapper.readTree(raw);
                return mapper.convertValue(node.get("content"), new TypeReference<List<HackathonRequestDTO>>() {});
            } catch (Exception e) { return List.<HackathonRequestDTO>of(); }
        }).thenAcceptAsync(hacks -> Platform.runLater(() -> {
            hacks.stream().limit(3).forEach(h -> {
                VBox hCard = new VBox(4);
                hCard.getStyleClass().add("rp-mini-card");
                hCard.setPadding(new Insets(10, 12, 10, 12));
                Label hName = new Label(h.getHackathonName() != null ? h.getHackathonName() : h.getTitle());
                hName.setWrapText(true);
                hName.getStyleClass().add("rp-card-title");
                Label hMeta = new Label("👥 " + h.getSlotsAvailable() + " slots  ·  by " + h.getOwner().getName());
                hMeta.getStyleClass().add("rp-meta");
                hCard.getChildren().addAll(hName, hMeta);
                rightPanel.getChildren().add(hCard);
            });
        }), Platform::runLater);
    }

    private String initial(String name) {
        return name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
    }

    private String relativeTime(LocalDateTime time) {
        if (time == null) return "";
        long mins = ChronoUnit.MINUTES.between(time, LocalDateTime.now());
        if (mins < 1)  return "just now";
        if (mins < 60) return mins + "m ago";
        long hrs = mins / 60;
        if (hrs < 24)  return hrs + "h ago";
        long days = hrs / 24;
        if (days < 7)  return days + "d ago";
        return time.format(DateTimeFormatter.ofPattern("dd MMM"));
    }
}
