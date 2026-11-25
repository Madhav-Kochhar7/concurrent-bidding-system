# Online Auction System (Part 1: Core System & JDBC Persistence)

A college project demonstrating a complete **Online Auction System** with **JDBC Persistence (MySQL)** using Plain Java — without external frameworks (no Spring, Maven, or complex DAOs).

---

## 1. Project Overview

The program models a live auction where:
- Items have a name, starting price, and minimum bid increment.
- Users place manual bids in real time through an interactive console interface.
- Bids are strictly validated against auction rules (valid only if open, >= starting price, and >= current highest + increment).
- When closed, the winning bidder and final price are determined (or marked unsold if no bids).
- All items, bids, and final auction outcomes are persistently stored in and retrieved from a MySQL database using JDBC.
- Generates an analytical bidder activity report using a `HashMap`.

### Key Concepts Demonstrated
1. **Object-Oriented Design & Encapsulation**: Domain models (`Item`, `Bid`) with private fields, accessors, and clean business logic.
2. **Custom Checked Exceptions**: `InvalidBidException` enforces business validation at compile time.
3. **JDBC API (`PreparedStatement`, Batch Updates, Auto-generated Keys)**: Connects to and persists relational data in MySQL safely.
4. **Java Collections**:
   - `ArrayList` for ordered, resizable bid histories.
   - `HashMap` for aggregating bid counts and determining the most active bidder.

---

## 2. Project Structure

```
simple-auction/
├── src/
│   ├── Item.java                 # Item domain model (id, name, prices, winner)
│   ├── Bid.java                  # Bid domain model (bidder, amount)
│   ├── Auction.java              # Auction engine with bid validation rules
│   ├── InvalidBidException.java  # Custom checked exception for rejected bids
│   ├── DBHelper.java             # Centralized JDBC connection and SQL helper
│   └── Main.java                 # Interactive console menu and execution coordinator
├── lib/
│   └── mysql-connector-j-*.jar   # Place MySQL JDBC driver jar here
├── schema.sql                    # MySQL database and table definitions
├── .gitignore                    # Git ignore file
└── README.md                     # Documentation and viva preparation notes
```

---

## 3. Database Schema

Two tables in database `auction_db`:
- `items`: Stores `item_id`, `name`, `start_price`, `min_increment`, `winner`, and `final_price`.
- `bids`: Stores `bid_id`, `item_id` (foreign key), `bidder_name`, `amount`, and `placed_at` timestamp.

---

## 4. Setup & Running

### Step 1: Initialize Database
```bash
mysql -u root -p < schema.sql
```

### Step 2: Add MySQL Connector JAR
Ensure the MySQL Connector/J driver `.jar` is in the `lib/` directory.

### Step 3: Configure Credentials in `.env`
Edit the `.env` file in the root directory (or copy from `.env.example`):
```env
URL=jdbc:mysql://localhost:3306/auction_db
USER=root
PASSWORD=your_mysql_password
```
*(Note: `.env` is automatically loaded by `DBHelper.java` and is kept in `.gitignore` so your credentials are never committed to version control).*

### Step 4: Compile & Run

#### On Linux / macOS:
```bash
# Compile
javac -cp "lib/*:src" src/*.java

# Run
java -cp "lib/*:src" Main
```

#### On Windows:
```cmd
# Compile
javac -cp "lib/*;src" src/*.java

# Run
java -cp "lib/*;src" Main
```

*(Note: The project runs completely even if MySQL is not running; database operations will gracefully display notices without crashing).*

---

## 5. Menu Options

```
=================================
      Online Auction System      
=================================

--- Main Menu ---
1. Create an item and start manual auction
2. Show all items and results
3. Show bid history of an item
0. Exit
```

---

## 6. Sample Output

### Option 1: Manual Auction with Validation & MySQL Saving
```
--- Add New Item ---
Enter item name: Antique Watch
Enter starting price: 100
Enter minimum increment: 20
[DB] Item saved to database with ID: 1

Auction started for: Antique Watch
Starting price: 100
Minimum increment: 20
(Type 'close' as bidder name to end the auction)

Minimum required next bid: 100
Enter bidder name (or 'close' to finish): Alice
Enter bid amount: 50
REJECTED: Bid must be at least 100

Minimum required next bid: 100
Enter bidder name (or 'close' to finish): Alice
Enter bid amount: 100
SUCCESS: Bid accepted! Alice holds the highest bid at 100

Minimum required next bid: 120
Enter bidder name (or 'close' to finish): Bob
Enter bid amount: 110
REJECTED: Bid must be at least 120

Minimum required next bid: 120
Enter bidder name (or 'close' to finish): Bob
Enter bid amount: 130
SUCCESS: Bid accepted! Bob holds the highest bid at 130

Minimum required next bid: 150
Enter bidder name (or 'close' to finish): close

=================================
         AUCTION CLOSED          
=================================
Item        : Antique Watch
Winner      : Bob
Final Price : 130
Total bids placed: 2
Bid History:
  1. Alice - 100
  2. Bob - 130

--- Bidder Activity Report (HashMap) ---
Most Active Bidder: Alice (1 bids)
Breakdown by Bidder:
  - Bob: 1 bid(s)
  - Alice: 1 bid(s)
[DB] Auction result and 2 bids saved to database.
```

### Option 2: Show All Items & Results (from Database)
```
--- All Items and Results (from Database) ---
ID    Name                 Start Price  Min Increment   Winner          Final Price 
----------------------------------------------------------------------------------
1     Antique Watch        100          20              Bob             130         
```
