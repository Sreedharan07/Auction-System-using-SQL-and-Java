# Online Auction System (Maven + MySQL) - 15s timer version

## What's new
- 15-second bidding timer per item: timer starts on the **first bid** for an item.
- After 15 seconds the system marks the item as sold and prints:
  [Auction] Bidding ended for [Item Name]. Sold to [Highest Bidder] at ₹[Final Bid]

## Setup
1. Create database and tables:
   ```
   mysql -u sanj -p < sql/create_db.sql
   ```
2. Edit DB connection in `src/main/java/com/example/DBUtil.java` if needed.
3. Build:
   ```
   mvn clean package
   ```
4. Run:
   ```
   java -jar target/online-auction-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```
5. Sample users (from SQL):
   - seller1 / sellerpass  -> role SELLER
   - bidder1 / bidderpass  -> role BIDDER
   - manager1 / managerpass -> role MANAGER
