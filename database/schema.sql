-- ============================================================================
-- CREATORLY: Creator Collaboration Finder — MySQL Database Schema
-- Compatible with MySQL 8.0+
-- ============================================================================

CREATE DATABASE IF NOT EXISTS creatorly_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE creatorly_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_CREATOR',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_username (username),
    INDEX idx_users_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS creator_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    bio VARCHAR(600),
    profile_picture VARCHAR(500),
    location VARCHAR(100),
    country VARCHAR(80) DEFAULT 'India',
    primary_niche VARCHAR(80),
    secondary_niche VARCHAR(80),
    instagram_username VARCHAR(100),
    other_social_links VARCHAR(500),
    follower_count INT DEFAULT 0,
    posts_count INT DEFAULT 0,
    following_count INT DEFAULT 0,
    content_type VARCHAR(120),
    collaboration_preferences VARCHAR(500),
    preferred_collab_location VARCHAR(100),
    audience_category VARCHAR(80),
    profile_visibility VARCHAR(20) DEFAULT 'PUBLIC',
    profile_views INT DEFAULT 0,
    featured TINYINT(1) DEFAULT 0,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_cp_primary_niche (primary_niche),
    INDEX idx_cp_location (location),
    INDEX idx_cp_followers (follower_count)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS niches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    niche_name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_interests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    interest_name VARCHAR(100) NOT NULL,
    CONSTRAINT fk_ui_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_ui_user_id (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS collaboration_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    message VARCHAR(1000) NOT NULL,
    collaboration_idea VARCHAR(300) NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cr_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_cr_receiver FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_collab_sender (sender_id),
    INDEX idx_collab_receiver (receiver_id),
    INDEX idx_collab_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS matches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    creator_one_id BIGINT NOT NULL,
    creator_two_id BIGINT NOT NULL,
    niche_score DOUBLE NOT NULL,
    audience_score DOUBLE NOT NULL,
    location_score DOUBLE NOT NULL,
    interest_score DOUBLE NOT NULL,
    overall_score DOUBLE NOT NULL,
    calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_match_pair UNIQUE (creator_one_id, creator_two_id),
    CONSTRAINT fk_match_one FOREIGN KEY (creator_one_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_two FOREIGN KEY (creator_two_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    collaboration_request_id BIGINT NOT NULL,
    message_content VARCHAR(2000) NOT NULL,
    sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_receiver FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_collab FOREIGN KEY (collaboration_request_id) REFERENCES collaboration_requests(id) ON DELETE CASCADE,
    INDEX idx_msg_collab_id (collaboration_request_id),
    INDEX idx_msg_receiver_read (receiver_id, is_read)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    notification_message VARCHAR(500) NOT NULL,
    related_entity_id BIGINT,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notif_user_read (user_id, is_read)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS creator_posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    caption VARCHAR(500) NOT NULL,
    niche VARCHAR(80),
    collab_call VARCHAR(250),
    likes_count INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_post_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;
