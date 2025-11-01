-- Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS `art_gallery_db`;
USE `art_gallery_db`;

-- Drop tables in reverse order of dependency
DROP TABLE IF EXISTS `reviews`;
DROP TABLE IF EXISTS `user_wishlist`;
DROP TABLE IF EXISTS `order_items`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `art_items`;
DROP TABLE IF EXISTS `users`;

-- Create the users table with the ADMIN role included
CREATE TABLE `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `role` ENUM('ROLE_BUYER', 'ROLE_SELLER', 'ROLE_ADMIN') NOT NULL,
  `bio` TEXT,
  `profile_picture_url` VARCHAR(255),
  `banner_image_url` VARCHAR(255),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Create the art_items table
CREATE TABLE `art_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(255) NOT NULL,
  `description` TEXT,
  `price` DECIMAL(10, 2) NOT NULL,
  `category` VARCHAR(100),
  `image_url` VARCHAR(255),
  `seller_id` BIGINT NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`seller_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Create the orders table with the status column
CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `buyer_id` BIGINT NOT NULL,
  `order_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `total_amount` DECIMAL(10, 2) NOT NULL,
  `status` VARCHAR(50) DEFAULT 'PROCESSING',
  PRIMARY KEY (`id`),
  FOREIGN KEY (`buyer_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Create the order_items join table with the correct delete rule
CREATE TABLE `order_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL,
  `art_item_id` BIGINT,
  `quantity` INT NOT NULL,
  `price_at_purchase` DECIMAL(10, 2) NOT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`order_id`) REFERENCES `orders`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`art_item_id`) REFERENCES `art_items`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Create the wishlist join table
CREATE TABLE `user_wishlist` (
  `user_id` BIGINT NOT NULL,
  `art_item_id` BIGINT NOT NULL,
  PRIMARY KEY (`user_id`, `art_item_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`art_item_id`) REFERENCES `art_items`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Create the reviews table with the correct column name
CREATE TABLE `reviews` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `rating` INT NOT NULL,
  `comment` TEXT,
  `review_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `art_item_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`art_item_id`) REFERENCES `art_items`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- SEED DATA --
-- Passwords: 'password123' and 'admin123'
INSERT INTO `users` (`name`, `email`, `password`, `role`) VALUES
('Art Buyer', 'buyer@example.com', '$2a$10$3g5vDbR6oXv4j.d2y2O.n.VzTFM22A8dO9SI9GfAqz129e472o8de', 'ROLE_BUYER'),
('Art Seller', 'seller@example.com', '$2a$10$3g5vDbR6oXv4j.d2y2O.n.VzTFM22A8dO9SI9GfAqz129e472o8de', 'ROLE_SELLER'),
('Van Gogh Fan', 'seller2@example.com', '$2a$10$3g5vDbR6oXv4j.d2y2O.n.VzTFM22A8dO9SI9GfAqz129e472o8de', 'ROLE_SELLER'),
('Admin User', 'admin@example.com', '$2a$10$Abc.G.sL5x2y.wZ3c.B2J.V3b5Z9q/7a.z9d.K0e.p1h.L2a.X3e', 'ROLE_ADMIN');

INSERT INTO `art_items` (`title`, `description`, `price`, `category`, `image_url`, `seller_id`) VALUES
('Starry Night', 'A famous oil on canvas painting by Dutch Post-Impressionist painter Vincent van Gogh.', 1500.00, 'Painting', '/uploads/starry_night.jpg', 2),
('The Persistence of Memory', 'A 1931 painting by artist Salvador Dalí, and one of the most recognizable works of Surrealism.', 1200.50, 'Painting', '/uploads/persistence_of_memory.jpg', 2),
('Digital Bloom', 'A vibrant digital creation representing the fusion of nature and technology.', 450.00, 'Digital Art', '/uploads/digital_bloom.jpg', 3),
('Clay Vase', 'A handcrafted vase made from terracotta clay, perfect for home decor.', 75.99, 'Sculpture', '/uploads/clay_vase.jpg', 3);