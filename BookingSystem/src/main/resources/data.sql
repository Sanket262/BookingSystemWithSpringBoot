-- src/main/resources/data.sql
INSERT INTO app_user (id, username, password, enabled) VALUES 
(1, 'admin', '$2a$10$Dow1SxFh6qbl3MD8PshkSeFmlTQ1V0c7K4YDaMTJ8GQ1ZoLfdFiP2', true),
(2, 'user', '$2a$10$Dow1SxFh6qbl3MD8PshkSeFmlTQ1V0c7K4YDaMTJ8GQ1ZoLfdFiP2', true);

-- BCrypt hash is for "password123"

INSERT INTO app_user_roles (app_user_id, roles) VALUES 
(1, 'ROLE_ADMIN'),
(2, 'ROLE_USER');
