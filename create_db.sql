-- Create database and tables for Online Auction System (with bid timer)
CREATE DATABASE IF NOT EXISTS auctiondb;
USE auctiondb;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role ENUM('SELLER','BIDDER','MANAGER') NOT NULL
);

CREATE TABLE IF NOT EXISTS items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  base_price DOUBLE NOT NULL,
  current_bid DOUBLE NOT NULL,
  highest_bidder VARCHAR(255) DEFAULT 'None',
  approved TINYINT(1) DEFAULT 0,
  bid_start_time BIGINT DEFAULT NULL,
  bidding_ended TINYINT(1) DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bids (
  id INT AUTO_INCREMENT PRIMARY KEY,
  item_id INT NOT NULL,
  bidder VARCHAR(255) NOT NULL,
  amount DOUBLE NOT NULL,
  bid_time BIGINT DEFAULT (UNIX_TIMESTAMP()*1000),
  FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE
);

-- Sample users (passwords are plaintext for demo; change in production)
INSERT IGNORE INTO users (username, password, role) VALUES
  ('seller1', 'sellerpass', 'SELLER'),
  ('bidder1', 'bidderpass', 'BIDDER'),
  ('manager1', 'managerpass', 'MANAGER');

-- Sample items
INSERT INTO items (name, base_price, current_bid, highest_bidder, approved)
VALUES ('Vintage Watch', 5000, 5000, 'None', 0),
       ('Guitar', 3000, 3000, 'None', 0);
