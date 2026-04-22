-- V1__init_schema.sql
-- Zync Database Schema

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    branch      VARCHAR(100),
    year        INTEGER,
    bio         TEXT,
    avatar_url  VARCHAR(500),
    github_url  VARCHAR(300),
    linkedin_url VARCHAR(300),
    looking_for VARCHAR(100),
    reputation  INTEGER DEFAULT 0,
    verified    BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP DEFAULT NOW(),
    updated_at  TIMESTAMP DEFAULT NOW()
);

-- Skills table (user skills/badges)
CREATE TABLE IF NOT EXISTS user_skills (
    id      BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    skill   VARCHAR(100) NOT NULL
);

-- Posts table
CREATE TABLE IF NOT EXISTS posts (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content    TEXT NOT NULL,
    post_type  VARCHAR(50) DEFAULT 'GENERAL',
    image_url  VARCHAR(500),
    likes      INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Post reactions
CREATE TABLE IF NOT EXISTS post_reactions (
    id         BIGSERIAL PRIMARY KEY,
    post_id    BIGINT NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type       VARCHAR(20) DEFAULT 'LIKE',
    UNIQUE(post_id, user_id)
);

-- Comments
CREATE TABLE IF NOT EXISTS comments (
    id         BIGSERIAL PRIMARY KEY,
    post_id    BIGINT NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content    TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Hackathon teams / partner requests
CREATE TABLE IF NOT EXISTS hackathon_requests (
    id               BIGSERIAL PRIMARY KEY,
    owner_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title            VARCHAR(200) NOT NULL,
    description      TEXT,
    hackathon_name   VARCHAR(200),
    required_skills  TEXT,
    duration         VARCHAR(100),
    slots_available  INTEGER DEFAULT 2,
    status           VARCHAR(20) DEFAULT 'OPEN',
    created_at       TIMESTAMP DEFAULT NOW()
);

-- Team applications
CREATE TABLE IF NOT EXISTS team_applications (
    id          BIGSERIAL PRIMARY KEY,
    request_id  BIGINT NOT NULL REFERENCES hackathon_requests(id) ON DELETE CASCADE,
    applicant_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    message     TEXT,
    status      VARCHAR(20) DEFAULT 'PENDING',
    created_at  TIMESTAMP DEFAULT NOW(),
    UNIQUE(request_id, applicant_id)
);

-- Events
CREATE TABLE IF NOT EXISTS events (
    id          BIGSERIAL PRIMARY KEY,
    creator_id  BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    event_type  VARCHAR(50),
    location    VARCHAR(200),
    event_date  TIMESTAMP,
    rsvp_count  INTEGER DEFAULT 0,
    created_at  TIMESTAMP DEFAULT NOW()
);

-- RSVP
CREATE TABLE IF NOT EXISTS event_rsvps (
    id         BIGSERIAL PRIMARY KEY,
    event_id   BIGINT NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE(event_id, user_id)
);

-- Clubs / Communities
CREATE TABLE IF NOT EXISTS clubs (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description TEXT,
    category    VARCHAR(100),
    creator_id  BIGINT NOT NULL REFERENCES users(id),
    member_count INTEGER DEFAULT 0,
    created_at  TIMESTAMP DEFAULT NOW()
);

-- Club memberships
CREATE TABLE IF NOT EXISTS club_members (
    id       BIGSERIAL PRIMARY KEY,
    club_id  BIGINT NOT NULL REFERENCES clubs(id) ON DELETE CASCADE,
    user_id  BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role     VARCHAR(20) DEFAULT 'MEMBER',
    UNIQUE(club_id, user_id)
);

-- Resources / Notes sharing
CREATE TABLE IF NOT EXISTS resources (
    id          BIGSERIAL PRIMARY KEY,
    uploader_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    subject     VARCHAR(100),
    year        INTEGER,
    branch      VARCHAR(100),
    file_url    VARCHAR(500),
    upvotes     INTEGER DEFAULT 0,
    created_at  TIMESTAMP DEFAULT NOW()
);

-- Direct messages
CREATE TABLE IF NOT EXISTS messages (
    id          BIGSERIAL PRIMARY KEY,
    sender_id   BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    receiver_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content     TEXT NOT NULL,
    is_read     BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP DEFAULT NOW()
);

-- Follows
CREATE TABLE IF NOT EXISTS follows (
    id          BIGSERIAL PRIMARY KEY,
    follower_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    following_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at  TIMESTAMP DEFAULT NOW(),
    UNIQUE(follower_id, following_id)
);

-- Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type        VARCHAR(50) NOT NULL,
    message     TEXT NOT NULL,
    is_read     BOOLEAN DEFAULT FALSE,
    ref_id      BIGINT,
    created_at  TIMESTAMP DEFAULT NOW()
);

-- Indexes for performance
CREATE INDEX idx_posts_user_id ON posts(user_id);
CREATE INDEX idx_posts_created_at ON posts(created_at DESC);
CREATE INDEX idx_messages_sender_receiver ON messages(sender_id, receiver_id);
CREATE INDEX idx_messages_created_at ON messages(created_at DESC);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_hackathon_requests_status ON hackathon_requests(status);
