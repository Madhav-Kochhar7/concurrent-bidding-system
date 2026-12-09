import java.util.ArrayList;

public class Auction {
    private Item item;
    private Bid highestBid;
    private ArrayList<Bid> history = new ArrayList<>();
    private boolean open = true;
    private boolean unsafeMode = false;

    public Auction(Item item) {
        this.item = item;
    }

    public void setUnsafeMode(boolean unsafeMode) {
        this.unsafeMode = unsafeMode;
    }

    public boolean isUnsafeMode() {
        return unsafeMode;
    }

    public void placeBid(String bidder, int amount) throws InvalidBidException {
        if (unsafeMode) {
            placeBidUnsafe(bidder, amount);
        } else {
            placeBidSafe(bidder, amount);
        }
    }

    // Safe version: synchronized acquires the intrinsic monitor lock to ensure mutual exclusion
    private synchronized void placeBidSafe(String bidder, int amount) throws InvalidBidException {
        if (!open) {
            throw new InvalidBidException("Auction is closed");
        }
        int minimum = (highestBid == null) ? item.getStartPrice()
                                           : highestBid.getAmount() + item.getMinIncrement();
        if (amount < minimum) {
            throw new InvalidBidException("Bid must be at least " + minimum);
        }
        highestBid = new Bid(bidder, amount);
        history.add(highestBid);
    }

    // Unsafe version (for Race Condition Demo only):
    // Removes synchronized on the check-then-act critical section and adds a 1ms sleep
    private void placeBidUnsafe(String bidder, int amount) throws InvalidBidException {
        if (!open) {
            throw new InvalidBidException("Auction is closed");
        }
        int minimum = (highestBid == null) ? item.getStartPrice()
                                           : highestBid.getAmount() + item.getMinIncrement();
        if (amount < minimum) {
            throw new InvalidBidException("Bid must be at least " + minimum);
        }

        try {
            // Artificial delay between check and update exposes the race condition window
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Bid newBid = new Bid(bidder, amount);
        highestBid = newBid;
        // Guard only ArrayList internal resizing so the bid-logic race is shown cleanly without crashes
        synchronized (history) {
            history.add(newBid);
        }
    }

    public synchronized void close() {
        if (!open) {
            return;
        }
        open = false;
        if (highestBid != null) {
            item.setWinner(highestBid.getBidder());
            item.setFinalPrice(highestBid.getAmount());
        }
        notifyAll();
    }

    // Guarded block: calling thread waits until timer calls close() -> notifyAll()
    public synchronized Bid waitForResult() throws InterruptedException {
        // Use 'while' instead of 'if' to guard against spurious wakeups
        while (open) {
            wait();
        }
        return highestBid;
    }

    public synchronized boolean isOpen() {
        return open;
    }

    public synchronized Item getItem() {
        return item;
    }

    public synchronized Bid getHighestBid() {
        return highestBid;
    }

    public synchronized ArrayList<Bid> getHistory() {
        return history;
    }

    public synchronized int getMinimumNextBid() {
        return (highestBid == null) ? item.getStartPrice()
                                   : highestBid.getAmount() + item.getMinIncrement();
    }
}
