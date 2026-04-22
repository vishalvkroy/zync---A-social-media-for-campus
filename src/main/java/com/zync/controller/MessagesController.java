package com.zync.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zync.dto.*;
import com.zync.util.*;
import javafx.application.Platform;
import javafx.fxml.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class MessagesController implements Initializable {

    private final ApiClient apiClient;
    private final SessionState session;

    @FXML private ListView<ConversationSummaryDTO> conversationList;
    @FXML private VBox messagesContainer;
    @FXML private TextField messageInput, searchUser;
    @FXML private Label chatPartnerName, chatPartnerMeta, chatAvatar;
    @FXML private ScrollPane messagesScrollPane;

    private ConversationSummaryDTO activeConversation;
    private StompSession stompSession;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        conversationList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(ConversationSummaryDTO conv, boolean empty) {
                super.updateItem(conv, empty);
                if (empty || conv == null) { setText(null); setGraphic(null); return; }
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(8, 12, 8, 12));

                String partnerName = conv.getPartner() != null ? conv.getPartner().getName() : "Unknown";
                Label av = new Label(partnerName.substring(0, 1).toUpperCase());
                av.getStyleClass().add("avatar-circle-sm");

                VBox info = new VBox(2);
                HBox nameRow = new HBox(6);
                Label n = new Label(partnerName);
                n.getStyleClass().add("conv-name");
                nameRow.getChildren().add(n);

                if (conv.getUnreadCount() > 0) {
                    Label badge = new Label(String.valueOf(conv.getUnreadCount()));
                    badge.getStyleClass().add("unread-badge");
                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);
                    nameRow.getChildren().addAll(spacer, badge);
                }

                Label preview = new Label(conv.getLastMessage() != null ? conv.getLastMessage() : "");
                preview.getStyleClass().add("sidebar-meta");
                preview.setMaxWidth(170);

                info.getChildren().addAll(nameRow, preview);
                HBox.setHgrow(info, Priority.ALWAYS);

                String time = conv.getLastMessageAt() != null
                        ? conv.getLastMessageAt().format(DateTimeFormatter.ofPattern("HH:mm")) : "";
                Label timeLabel = new Label(time);
                timeLabel.getStyleClass().add("sidebar-meta");

                row.getChildren().addAll(av, info, timeLabel);
                setGraphic(row);
            }
        });

        conversationList.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, conv) -> { if (conv != null) openConversation(conv); });

        searchUser.textProperty().addListener((obs, o, q) -> filterConversations(q));

        loadConversations();
        connectWebSocket();
    }

    private void loadConversations() {
        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.get("/api/v2/messages/conversations",
                        new TypeReference<List<ConversationSummaryDTO>>() {});
            } catch (Exception e) { return List.<ConversationSummaryDTO>of(); }
        }).thenAcceptAsync(convs ->
                Platform.runLater(() -> conversationList.getItems().setAll(convs)),
                Platform::runLater);
    }

    private void filterConversations(String q) {
        if (q == null || q.isBlank()) { loadConversations(); return; }
        String lower = q.toLowerCase();
        List<ConversationSummaryDTO> filtered = conversationList.getItems().stream()
                .filter(c -> c.getPartner() != null &&
                             c.getPartner().getName().toLowerCase().contains(lower))
                .toList();
        conversationList.getItems().setAll(filtered);
    }

    private void openConversation(ConversationSummaryDTO conv) {
        activeConversation = conv;
        String partnerName = conv.getPartner() != null ? conv.getPartner().getName() : "Unknown";
        chatPartnerName.setText(partnerName);
        chatPartnerMeta.setText(conv.getPartner() != null && conv.getPartner().getBranch() != null
                ? conv.getPartner().getBranch() : "");
        chatAvatar.setText(partnerName.substring(0, 1).toUpperCase());

        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.get("/api/v2/messages/conversations/" + conv.getConversationId() + "/messages",
                        new TypeReference<List<MessageDTO>>() {});
            } catch (Exception e) { return List.<MessageDTO>of(); }
        }).thenAcceptAsync(msgs -> Platform.runLater(() -> {
            messagesContainer.getChildren().clear();
            msgs.forEach(this::renderMessage);
            scrollToBottom();
            markSeen(conv.getConversationId());
        }), Platform::runLater);
    }

    @FXML
    public void sendMessage() {
        if (activeConversation == null) return;
        String text = messageInput.getText().trim();
        if (text.isEmpty()) return;
        messageInput.clear();

        SendConversationMessageRequest req = new SendConversationMessageRequest();
        req.setConversationId(activeConversation.getConversationId());
        req.setContent(text);

        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.post(
                        "/api/v2/messages/conversations/" + activeConversation.getConversationId() + "/messages",
                        req, MessageDTO.class);
            } catch (Exception e) { throw new RuntimeException(e); }
        }).thenAcceptAsync(msg ->
                Platform.runLater(() -> { renderMessage(msg); scrollToBottom(); }),
                Platform::runLater);

        if (stompSession != null && stompSession.isConnected()) {
            ChatMessage chat = ChatMessage.builder()
                    .type("CHAT")
                    .senderId(session.getCurrentUser().getId())
                    .receiverId(activeConversation.getPartner() != null
                            ? activeConversation.getPartner().getId() : null)
                    .content(text)
                    .build();
            stompSession.send("/app/chat", chat);
        }
    }

    private void renderMessage(MessageDTO msg) {
        boolean isMine = msg.getSenderId().equals(session.getCurrentUser().getId());
        HBox row = new HBox();
        row.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        row.setPadding(new Insets(2, 0, 2, 0));

        VBox bubble = new VBox(2);
        Label content = new Label(msg.getContent());
        content.setWrapText(true);
        content.setMaxWidth(340);
        content.getStyleClass().addAll("message-bubble", isMine ? "message-mine" : "message-theirs");

        String time = msg.getCreatedAt() != null
                ? msg.getCreatedAt().format(DateTimeFormatter.ofPattern("HH:mm")) : "";
        Label timeLabel = new Label(time);
        timeLabel.getStyleClass().add("message-time");
        timeLabel.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        bubble.getChildren().addAll(content, timeLabel);
        bubble.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        row.getChildren().add(bubble);
        messagesContainer.getChildren().add(row);
    }

    private void markSeen(Long conversationId) {
        CompletableFuture.runAsync(() -> {
            try { apiClient.post("/api/v2/messages/conversations/" + conversationId + "/seen", null, Void.class); }
            catch (Exception ignored) {}
        });
    }

    private void scrollToBottom() {
        Platform.runLater(() -> messagesScrollPane.setVvalue(1.0));
    }

    private void connectWebSocket() {
        try {
            WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
            client.setMessageConverter(new MappingJackson2MessageConverter());
            client.connectAsync("ws://localhost:8080/ws", new StompSessionHandlerAdapter() {
                @Override
                public void afterConnected(StompSession s, StompHeaders h) {
                    stompSession = s;
                    s.subscribe("/user/" + session.getCurrentUser().getId() + "/queue/messages",
                            new StompFrameHandler() {
                        @Override
                        public Type getPayloadType(StompHeaders headers) { return ChatMessage.class; }
                        @Override
                        public void handleFrame(StompHeaders headers, Object payload) {
                            ChatMessage msg = (ChatMessage) payload;
                            if (activeConversation != null && activeConversation.getPartner() != null &&
                                    msg.getSenderId().equals(activeConversation.getPartner().getId())) {
                                MessageDTO dto = MessageDTO.builder()
                                        .senderId(msg.getSenderId())
                                        .receiverId(msg.getReceiverId())
                                        .content(msg.getContent())
                                        .createdAt(msg.getTimestamp())
                                        .isRead(false)
                                        .build();
                                Platform.runLater(() -> { renderMessage(dto); scrollToBottom(); });
                            }
                            Platform.runLater(MessagesController.this::loadConversations);
                        }
                    });
                }
            });
        } catch (Exception e) {
            System.err.println("WebSocket connect failed: " + e.getMessage());
        }
    }
}
