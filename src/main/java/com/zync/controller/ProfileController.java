package com.zync.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zync.dto.*;
import com.zync.util.*;
import javafx.application.Platform;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProfileController implements Initializable {

    private final ApiClient apiClient;
    private final SessionState session;

    @FXML private Label avatarLabel, nameLabel, headlineLabel, reputationLabel,
                        completenessLabel, bioLabel, branchLabel, yearLabel,
                        githubLabel, linkedinLabel, editStatus;
    @FXML private FlowPane skillsPane;
    @FXML private VBox editForm, activityContainer;
    @FXML private TextField headlineInput, branchInput, yearInput,
                             skillsInput, githubInput, linkedinInput;
    @FXML private TextArea bioInput;
    @FXML private ComboBox<String> visibilityBox;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        visibilityBox.getItems().addAll("PUBLIC", "FOLLOWERS_ONLY", "PRIVATE");
        loadProfile();
        loadActivity();
    }

    private void loadProfile() {
        CompletableFuture.supplyAsync(() -> {
            try { return apiClient.get("/api/profiles/me", ProfileDTO.class); }
            catch (Exception e) { return null; }
        }).thenAcceptAsync(p -> Platform.runLater(() -> {
            if (p == null) return;
            populateView(p);
        }), Platform::runLater);
    }

    private void populateView(ProfileDTO p) {
        String initials = p.getName() != null && !p.getName().isBlank()
                ? p.getName().substring(0, 1).toUpperCase() : "?";
        avatarLabel.setText(initials);
        nameLabel.setText(p.getName() != null ? p.getName() : "");
        headlineLabel.setText(p.getHeadline() != null ? p.getHeadline() : "");
        bioLabel.setText(p.getBio() != null ? p.getBio() : "");
        branchLabel.setText(p.getBranch() != null ? "🏫 " + p.getBranch() : "");
        yearLabel.setText(p.getYear() != null ? "📅 Year " + p.getYear() : "");
        reputationLabel.setText("⭐ " + (p.getReputation() != null ? p.getReputation() : 0) + " pts");
        completenessLabel.setText("Profile " + (p.getProfileCompleteness() != null
                ? p.getProfileCompleteness() : 0) + "% complete");

        skillsPane.getChildren().clear();
        if (p.getSkills() != null) {
            p.getSkills().forEach(s -> {
                Label chip = new Label(s);
                chip.getStyleClass().add("skill-chip");
                skillsPane.getChildren().add(chip);
            });
        }

        githubLabel.setText(p.getGithubUrl() != null && !p.getGithubUrl().isBlank()
                ? "GitHub ↗" : "");
        githubLabel.setVisible(p.getGithubUrl() != null && !p.getGithubUrl().isBlank());
        linkedinLabel.setText(p.getLinkedinUrl() != null && !p.getLinkedinUrl().isBlank()
                ? "LinkedIn ↗" : "");
        linkedinLabel.setVisible(p.getLinkedinUrl() != null && !p.getLinkedinUrl().isBlank());

        headlineInput.setText(p.getHeadline() != null ? p.getHeadline() : "");
        bioInput.setText(p.getBio() != null ? p.getBio() : "");
        branchInput.setText(p.getBranch() != null ? p.getBranch() : "");
        yearInput.setText(p.getYear() != null ? String.valueOf(p.getYear()) : "");
        skillsInput.setText(p.getSkills() != null ? String.join(", ", p.getSkills()) : "");
        githubInput.setText(p.getGithubUrl() != null ? p.getGithubUrl() : "");
        linkedinInput.setText(p.getLinkedinUrl() != null ? p.getLinkedinUrl() : "");
        visibilityBox.setValue(p.getProfileVisibility() != null ? p.getProfileVisibility() : "PUBLIC");
    }

    @FXML
    public void openEditProfile() {
        editForm.setVisible(true);
        editForm.setManaged(true);
        editStatus.setText("");
    }

    @FXML
    public void cancelEdit() {
        editForm.setVisible(false);
        editForm.setManaged(false);
    }

    @FXML
    public void saveProfile() {
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setHeadline(headlineInput.getText().trim());
        req.setBio(bioInput.getText().trim());
        req.setBranch(branchInput.getText().trim());
        req.setProfileVisibility(visibilityBox.getValue());
        req.setGithubUrl(githubInput.getText().trim());
        req.setLinkedinUrl(linkedinInput.getText().trim());

        String raw = skillsInput.getText().trim();
        if (!raw.isBlank()) {
            req.setSkills(Arrays.stream(raw.split(","))
                    .map(String::trim).filter(s -> !s.isBlank())
                    .collect(Collectors.toList()));
        } else {
            req.setSkills(List.of());
        }

        try {
            Integer yr = yearInput.getText().isBlank() ? null : Integer.parseInt(yearInput.getText().trim());
            req.setYear(yr);
        } catch (NumberFormatException ignored) {}

        editStatus.setText("Saving…");
        CompletableFuture.supplyAsync(() -> {
            try { return apiClient.put("/api/profiles/me", req, ProfileDTO.class); }
            catch (Exception e) { return null; }
        }).thenAcceptAsync(updated -> Platform.runLater(() -> {
            if (updated != null) {
                populateView(updated);
                cancelEdit();
                editStatus.setText("");
            } else {
                editStatus.setText("Failed to save. Please try again.");
            }
        }), Platform::runLater);
    }

    private void loadActivity() {
        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.get("/api/posts?page=0&size=5",
                        new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) { return null; }
        }).thenAcceptAsync(ignored -> {}, Platform::runLater);
    }
}
