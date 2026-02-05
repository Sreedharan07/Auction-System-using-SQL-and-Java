package com.example;

public class Item {
    public int id;
    public String name;
    public double basePrice;
    public double currentBid;
    public String highestBidder;
    public boolean approved;
    public long bidStartTime;
    public boolean biddingEnded;

    public Item(int id, String name, double basePrice, double currentBid, String highestBidder, boolean approved, long bidStartTime, boolean biddingEnded) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.currentBid = currentBid;
        this.highestBidder = highestBidder;
        this.approved = approved;
        this.bidStartTime = bidStartTime;
        this.biddingEnded = biddingEnded;
    }

    @Override
    public String toString() {
        return "Item ID: " + id + ", Name: " + name +
               ", Base Price: " + basePrice +
               ", Current Bid: " + currentBid +
               ", Highest Bidder: " + highestBidder +
               ", Approved: " + approved +
               ", Bidding Ended: " + biddingEnded;
    }
}
