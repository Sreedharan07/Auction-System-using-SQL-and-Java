package com.example;

import java.sql.*;

public class Auction {

    // Add item to DB
    public synchronized void addItem(String name, double basePrice) {
        String sql = "INSERT INTO items (name, base_price, current_bid, highest_bidder, approved) VALUES (?, ?, ?, 'None', 0)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, basePrice);
            ps.setDouble(3, basePrice);
            ps.executeUpdate();
            System.out.println("[Seller] Added item '" + name + "' with base price ₹" + basePrice);
        } catch (SQLException e) {
            System.err.println("[Seller] DB error when adding item: " + e.getMessage());
        }
    }

    // Place a bid with 15-second timer
    public synchronized void placeBid(int itemId, String bidder, double bidAmount) {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            String sel = "SELECT current_bid, approved, name, bid_start_time, bidding_ended, highest_bidder FROM items WHERE id = ? FOR UPDATE";
            try (PreparedStatement ps = c.prepareStatement(sel)) {
                ps.setInt(1, itemId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("[Bidder] Invalid item ID.");
                        c.rollback();
                        return;
                    }

                    double current = rs.getDouble("current_bid");
                    boolean approved = rs.getInt("approved") == 1;
                    String name = rs.getString("name");
                    long startTime = rs.getLong("bid_start_time");
                    boolean ended = rs.getInt("bidding_ended") == 1;

                    if (!approved) {
                        System.out.println("[Bidder] Item not approved for bidding yet.");
                        c.rollback();
                        return;
                    }

                    long now = System.currentTimeMillis();
                    // Check if bidding already ended
                    if (ended || (startTime != 0 && now - startTime > 15000)) {
                        try (PreparedStatement psEnd = c.prepareStatement("UPDATE items SET bidding_ended = 1 WHERE id = ?")) {
                            psEnd.setInt(1, itemId);
                            psEnd.executeUpdate();
                        }

                        String winner = rs.getString("highest_bidder");
                        double finalBid = current;
                        System.out.println("[Auction] Bidding ended for " + name + ". Sold to " + winner + " at ₹" + finalBid);
                        c.commit();
                        return;
                    }

                    if (bidAmount <= current) {
                        System.out.println("[Bidder] Bid too low for " + name);
                        c.rollback();
                        return;
                    }

                    // Start timer on first bid
                    if (startTime == 0) {
                        try (PreparedStatement psTime = c.prepareStatement("UPDATE items SET bid_start_time = ? WHERE id = ?")) {
                            psTime.setLong(1, now);
                            psTime.setInt(2, itemId);
                            psTime.executeUpdate();
                        }

                        new Thread(() -> {
                            try {
                                Thread.sleep(15000);
                            } catch (InterruptedException ignored) {
                            }
                            try (Connection cc = DBUtil.getConnection()) {
                                try (PreparedStatement psEnd = cc.prepareStatement("UPDATE items SET bidding_ended = 1 WHERE id = ?")) {
                                    psEnd.setInt(1, itemId);
                                    psEnd.executeUpdate();
                                }
                                try (PreparedStatement psFinal = cc.prepareStatement("SELECT name, highest_bidder, current_bid FROM items WHERE id = ?")) {
                                    psFinal.setInt(1, itemId);
                                    try (ResultSet rsf = psFinal.executeQuery()) {
                                        if (rsf.next()) {
                                            String nm = rsf.getString("name");
                                            String win = rsf.getString("highest_bidder");
                                            double fb = rsf.getDouble("current_bid");
                                            System.out.println("[Auction] Bidding ended for " + nm + ". Sold to " + win + " at ₹" + fb);
                                        }
                                    }
                                }
                            } catch (SQLException e) {
                                System.err.println("[Auction] Error finalizing bidding for item " + itemId + ": " + e.getMessage());
                            }
                        }).start();
                    }

                    // Insert bid
                    String ins = "INSERT INTO bids (item_id, bidder, amount) VALUES (?, ?, ?)";
                    try (PreparedStatement ps2 = c.prepareStatement(ins)) {
                        ps2.setInt(1, itemId);
                        ps2.setString(2, bidder);
                        ps2.setDouble(3, bidAmount);
                        ps2.executeUpdate();
                    }

                    // Update current_bid and highest_bidder
                    String upd = "UPDATE items SET current_bid = ?, highest_bidder = ? WHERE id = ?";
                    try (PreparedStatement ps3 = c.prepareStatement(upd)) {
                        ps3.setDouble(1, bidAmount);
                        ps3.setString(2, bidder);
                        ps3.setInt(3, itemId);
                        ps3.executeUpdate();
                    }

                    c.commit();
                    System.out.println("[Bidder] " + bidder + " placed bid ₹" + bidAmount + " on " + name);
                }
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("[Bidder] DB error when placing bid: " + e.getMessage());
        }
    }

    // Approve item
    public synchronized void approveItem(int itemId) {
        String sql = "UPDATE items SET approved = 1 WHERE id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            int updated = ps.executeUpdate();
            if (updated > 0)
                System.out.println("[Manager] Approved item ID " + itemId + " for auction.");
            else
                System.out.println("[Manager] Invalid item ID.");
        } catch (SQLException e) {
            System.err.println("[Manager] DB error when approving item: " + e.getMessage());
        }
    }

    // Show items
    public void showItems() {
        String sql = "SELECT id, name, base_price, current_bid, highest_bidder, approved FROM items ORDER BY id";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("------ Current Auction Items ------");
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double basep = rs.getDouble("base_price");
                double curr = rs.getDouble("current_bid");
                String hb = rs.getString("highest_bidder");
                boolean approved = rs.getInt("approved") == 1;

                System.out.println(
                        String.format("ID: %d | Name: %s | Base: ₹%.2f | Current: ₹%.2f | Highest Bidder: %s | Approved: %s",
                                id, name, basep, curr, hb, approved ? "Yes" : "No")
                );
            }
            System.out.println("-----------------------------------");

        } catch (SQLException e) {
            System.err.println("[System] DB error when showing items: " + e.getMessage());
        }
    }
}
