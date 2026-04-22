-- V5__search_indexes.sql

CREATE INDEX IF NOT EXISTS idx_users_search_tsv ON users
USING GIN (to_tsvector('english', coalesce(name, '') || ' ' || coalesce(branch, '') || ' ' || coalesce(bio, '')));

CREATE INDEX IF NOT EXISTS idx_events_search_tsv ON events
USING GIN (to_tsvector('english', coalesce(title, '') || ' ' || coalesce(description, '') || ' ' || coalesce(location, '')));

CREATE INDEX IF NOT EXISTS idx_posts_search_tsv ON posts
USING GIN (to_tsvector('english', coalesce(content, '')));
