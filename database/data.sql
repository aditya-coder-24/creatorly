-- ============================================================================
-- CREATORLY: Sample Reference Data (Niches)
-- Note: Full 16 fictional Indian creators, collaboration requests, messages,
-- notifications, and feed posts are automatically seeded on first boot by
-- com.creatorly.config.DataSeeder with BCrypt-hashed passwords ("Creator@123").
-- ============================================================================

USE creatorly_db;

INSERT IGNORE INTO niches (niche_name, description) VALUES
('Fashion', 'Fashion content creators and collaborators'),
('Lifestyle', 'Lifestyle content creators and collaborators'),
('Travel', 'Travel content creators and collaborators'),
('Fitness', 'Fitness content creators and collaborators'),
('Food', 'Food content creators and collaborators'),
('Photography', 'Photography content creators and collaborators'),
('Gaming', 'Gaming content creators and collaborators'),
('Technology', 'Technology content creators and collaborators'),
('Beauty', 'Beauty content creators and collaborators'),
('Education', 'Education content creators and collaborators'),
('Entertainment', 'Entertainment content creators and collaborators'),
('Business', 'Business content creators and collaborators'),
('Art and Design', 'Art and Design content creators and collaborators'),
('Music', 'Music content creators and collaborators'),
('Other', 'Other content creators and collaborators');
