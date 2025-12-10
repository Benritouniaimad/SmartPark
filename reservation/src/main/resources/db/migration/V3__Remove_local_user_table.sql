-- Remove foreign key constraints from reservations and vehicules tables that reference the local users table
ALTER TABLE reservations DROP CONSTRAINT IF EXISTS FK_RESERVATIONS_ON_USER;
ALTER TABLE vehicules DROP CONSTRAINT IF EXISTS FK_VEHICULES_ON_USER;

-- Drop the local users table since user data is now managed by the user-service microservice
DROP TABLE IF EXISTS users;

-- The user_id columns remain in reservations and vehicules tables as simple Long fields
-- These will now store references to users in the external user-service microservice

