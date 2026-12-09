# Concurrent Online Auction System

A college project demonstrating **Multithreading**, **Concurrency Control (`synchronized`)**, **Inter-Thread Communication (`wait`/`notifyAll`)**, **Race Condition Analysis**, and **JDBC Persistence (MySQL)** using Plain Java — without external frameworks (no Spring, Maven, or complex DAOs).

---

## 1. Project Overview

The program models a live auction where:
- Items have a name, starting price, and minimum bid increment.
- Multiple threads (`BidderBot`) place concurrent bids simultaneously against an independent countdown timer thread (`AuctionTimer`).
- `synchronized` methods prevent concurrent threads from corrupting the highest bid or accepting invalid lower bids.
- `wait()` / `notifyAll()` and `join()` coordinate clean thread synchronization and shutdown.
- A built-in **Race Condition Demo** contrasts an unsynchronized run (failing with out-of-order/invalid bids) against the synchronized run (passing with strictly increasing valid bids).
- All items, bids, and final auction results are stored in and queried from MySQL via JDBC (`PreparedStatement` & batch updates).
- Generates an analytical bidder activity report using a `HashMap`.

### Key Concepts Demonstrated
1. **Threads & Concurrency**: `Runnable` implementations (`BidderBot`, `AuctionTimer`), `Thread` lifecycle (`NEW` $\to$ `RUNNABLE` / `TIMED_WAITING` / `BLOCKED` / `WAITING` $\to$ `TERMINATED`), `start()`, `sleep()`, `join()`, and `interrupt()`.
2. **Synchronization & Race Conditions**: Intrinsic monitor locks (`synchronized`), critical sections, atomicity, and a side-by-side unsafe vs. safe race condition demonstration.
3. **Inter-Thread Communication**: Guarded block `while (open) wait();` paired with `notifyAll()` on auction close.
4. **JDBC API**: `PreparedStatement` (SQL injection safety), auto-generated keys, `ResultSet` mapping, batch updates, and Try-with-Resources.
5. **Java Collections**: `ArrayList` for ordered bid histories and `HashMap` for bidder frequency aggregation.

---

## 2. Project Structure

```
concurrent_bidding_system/
├── src/
│   ├── Item.java                 # Item domain model (id, name, prices, winner)
│   ├── Bid.java                  # Bid domain model (bidder, amount)
│   ├── Auction.java              # Thread-safe auction engine (synchronized, wait/notifyAll, unsafe demo toggle)
│   ├── BidderBot.java            # Runnable simulating a concurrent bidder
│   ├── AuctionTimer.java         # Runnable countdown timer calling auction.close()
│   ├── InvalidBidException.java  # Custom checked exception for rejected bids
│   ├── DBHelper.java             # Centralized JDBC connection (.env loader) and SQL helper
│   └── Main.java                 # Interactive console menu and thread coordinator
├── lib/
│   └── mysql-connector-j-*.jar   # MySQL JDBC Type 4 driver
├── schema.sql                    # MySQL database and table definitions
├── .env.example                  # Environment variable template
├── .gitignore                    # Git ignore rules
└── README.md                     # Documentation, demo guide, and viva notes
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
Ensure `mysql-connector-j-8.4.0.jar` is present in the `lib/` directory.

### Step 3: Configure Credentials in `.env`
Create `.env` in the project root (copy from `.env.example`):
```env
URL=jdbc:mysql://localhost:3306/auction_db
USER=root
PASSWORD=your_mysql_password
```
*(Note: `.env` is loaded automatically by `DBHelper.java` and listed in `.gitignore` so credentials are never committed).*

### Step 4: Compile & Run

#### On Linux / macOS:
```bash
javac -cp "lib/*:src" src/*.java
java -cp "lib/*:src" Main
```

#### On Windows:
```cmd
javac -cp "lib/*;src" src/*.java
java -cp "lib/*;src" Main
```

*(Note: Options 2 and 5 also work seamlessly even if MySQL is offline; database calls gracefully print a notice without crashing).*

---

## 5. Menu Options

```
=================================
    Concurrent Auction System    
=================================

--- Main Menu ---
1. Create an item and start manual auction
2. Run concurrent auction on an item (2 bots, 5s)
3. Show all items and results
4. Show bid history of an item
5. Race condition demo (unsafe vs synchronized)
0. Exit
```

---

## 6. How to Demonstrate for Evaluation (Step-by-Step)

Follow this exact flow during your evaluation / viva to showcase every concept cleanly:

1. **Demonstrate Concurrent Threads & Synchronization (Option `2`)**:
   - Choose `2`, enter an item (e.g., `Smart Watch`, start price `200`, min increment `25`).
   - Point out to the evaluator:
     - `[Main] Threads created (state: NEW)` shows the `NEW` thread state before `.start()`.
     - `[BidderThread-1]` and `[BidderThread-2]` place bids concurrently while `TimerThread` sleeps for 5 seconds.
     - Main thread pauses on `auction.waitForResult()` (`while (open) wait();`) — `WAITING` state.
     - `[TimerThread] Time's up (5s)! Closing auction...` triggers `close()` $\to$ `notifyAll()`.
     - `join()` ensures all worker threads reach `TERMINATED` before printing the winner, `HashMap` activity report, and batch-saving to MySQL.

2. **Demonstrate Race Condition vs. `synchronized` Fix (Option `5`)**:
   - Choose `5` to run the live comparison:
     - **Part 1 (Unsafe Mode)**: Launches 10 threads calling `placeBidUnsafe` (no `synchronized`, 1ms delay between validation and save). Multiple threads read a stale `highestBid`, pass validation, and append lower/out-of-order bids. Prints `>>> RESULT: RACE CONDITION: invalid bids were accepted! <<<`.
     - **Part 2 (Safe Mode)**: Launches 10 threads calling `placeBidSafe` (`synchronized`). Mutual exclusion guarantees every accepted bid is strictly `>= previous + minIncrement`. Prints `>>> RESULT: Safe version passed: all bids were valid and strictly increasing! <<<`.

3. **Demonstrate JDBC Persistence of Concurrent Bids (Options `3` and `4`)**:
   - Choose `3` to list all items and their winning bidder/price stored in MySQL.
   - Choose `4`, enter the item ID from Option 2, and show every concurrent bot bid persisted chronologically with timestamps.

4. **Demonstrate Validation & Manual Control (Option `1`)** *(Optional)*:
   - Choose `1`, test a bid below `startPrice` or `highest + minIncrement` to show `InvalidBidException` rejection, place valid bids, and type `close` to end.

---

## 7. Sample Output

### Option 2: Concurrent Bot Auction (2 Bots, 5s)
```
[Main] Threads created (state: NEW).
Starting auction for 5 seconds with 2 concurrent bots (Bot-1 and Bot-2)...
Item: Smart Watch (Start: 200, Min Increment: 25)
[BidderThread-2] Bot-2 placed bid: 201
[BidderThread-1] Bot-1 placed bid: 257
[BidderThread-1] Bot-1 placed bid: 311
[BidderThread-2] Bot-2 placed bid: 348
[BidderThread-1] Bot-1 placed bid: 404
[BidderThread-2] Bot-2 placed bid: 476
[BidderThread-1] Bot-1 placed bid: 549
[BidderThread-2] Bot-2 placed bid: 605

[TimerThread] Time's up (5s)! Closing auction...
[Main] All worker threads finished (state: TERMINATED).

=================================
         AUCTION CLOSED          
=================================
Item        : Smart Watch
Winner      : Bot-2
Final Price : 605
Total bids placed: 8
...
--- Bidder Activity Report (HashMap) ---
Most Active Bidder: Bot-1 (4 bids)
Breakdown by Bidder:
  - Bot-2: 4 bid(s)
  - Bot-1: 4 bid(s)
```

### Option 5: Race Condition Demo
```
==================================================
          RACE CONDITION DEMONSTRATION            
==================================================
Proves why 'synchronized' is required when multiple
threads read and update shared auction state.

>>> PART 1: Running WITHOUT 'synchronized' (Unsafe Mode) <<<
Launching 10 concurrent bots for 2 seconds...

[RaceTimer] Time's up (2s)! Closing auction...
Total bids recorded: 750
  [RACE VIOLATION] Bid #5 by Bot-2 was 168 (should have been >= 177 after previous bid of 167)
  [RACE VIOLATION] Bid #6 by Bot-6 was 168 (should have been >= 178 after previous bid of 168)
>>> RESULT: RACE CONDITION: invalid bids were accepted! (180 violations detected) <<<

>>> PART 2: Running WITH 'synchronized' (Safe Mode) <<<
Launching 10 concurrent bots for 2 seconds...

[RaceTimer] Time's up (2s)! Closing auction...
Total bids recorded: 780
>>> RESULT: Safe version passed: all bids were valid and strictly increasing! <<<
```

---

## 8. Viva Preparation Questions & Answers

### Q1: What is a race condition and where did it happen in your demo?
**Answer**: A race condition occurs when two or more concurrent threads access and modify shared mutable state without synchronization, making the outcome depend on thread scheduling. In Option 5 (Unsafe Mode), without `synchronized` and with a 1ms check-then-act window, multiple bots simultaneously read the same stale `highestBid`, passed validation, and appended lower/out-of-order bids to `history`.

### Q2: Why is `placeBid()` `synchronized`?
**Answer**: Marking `placeBidSafe()` `synchronized` acquires the intrinsic monitor lock of the `Auction` instance (`this`), enforcing **mutual exclusion**. Only one thread at a time can read `highestBid`, validate `minimum`, update `highestBid`, and append to `history`, making the operation atomic.

### Q3: Why `while (open) wait();` instead of `if (open) wait();`?
**Answer**:
1. **Spurious Wakeups**: A waiting thread can occasionally wake up without `notify()` or `notifyAll()` being called.
2. **Condition Re-verification**: Even after wakeup, another thread might change state before this thread re-acquires the lock.
A `while` loop re-checks `open` every time the thread wakes up before continuing.

### Q4: What do `join()` and `interrupt()` do?
**Answer**:
- `join()`: Blocks the calling thread (`main`) until the target thread finishes `run()` (`TERMINATED`), ensuring all bots and the timer finish before printing results and saving to MySQL.
- `interrupt()`: Sets a thread's interruption flag. If the thread is sleeping (`Thread.sleep()`) or waiting (`wait()`), it throws `InterruptedException`, allowing clean, cooperative shutdown.

### Q5: Why `PreparedStatement` instead of `Statement`?
**Answer**:
1. **SQL Injection Prevention**: Parameter binding (`?`) keeps input strictly as data literals rather than executable SQL syntax.
2. **Pre-compilation**: The database compiles and caches the SQL execution plan once for repeated executions.
3. **Type Safety**: Handles strings, integers, and quotes cleanly without concatenation bugs.

### Q6: What is the difference between `Runnable` and `Thread`?
**Answer**: `Thread` is the execution worker class; `Runnable` is a functional interface representing the task (`run()`). Implementing `Runnable` decouples task logic from thread management and preserves Java's single class inheritance.
