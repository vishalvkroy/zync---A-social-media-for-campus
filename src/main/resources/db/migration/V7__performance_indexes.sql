-- V7__performance_indexes.sql
-- Safe B-tree indexes for all hot query paths

CREATE INDEX IF NOT EXISTS idx_follows_follower_following ON follows(follower_id, following_id);
CREATE INDEX IF NOT EXISTS idx_follows_following_id ON follows(following_id);

CREATE INDEX IF NOT EXISTS idx_posts_user_created ON posts(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_posts_type_created ON posts(post_type, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_notifications_user_read ON notifications(user_id, is_read, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_event_applications_event_status ON event_applications(event_id, status);
CREATE INDEX IF NOT EXISTS idx_event_applications_user ON event_applications(applicant_id);

CREATE INDEX IF NOT EXISTS idx_messages_sender_receiver ON messages(sender_id, receiver_id, created_at ASC);
CREATE INDEX IF NOT EXISTS idx_messages_conversation ON messages(conversation_id, created_at ASC);

CREATE INDEX IF NOT EXISTS idx_conversation_members_lookup ON conversation_members(conversation_id, user_id);

CREATE INDEX IF NOT EXISTS idx_users_reputation ON users(reputation DESC);
