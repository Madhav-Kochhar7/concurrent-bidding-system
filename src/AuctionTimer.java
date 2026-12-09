public class AuctionTimer implements Runnable {
    private Auction auction;
    private int durationSeconds;

    public AuctionTimer(Auction auction, int durationSeconds) {
        this.auction = auction;
        this.durationSeconds = durationSeconds;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(durationSeconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("\n[" + Thread.currentThread().getName() + "] Timer interrupted early! Closing auction...");
            auction.close();
            return;
        }
        System.out.println("\n[" + Thread.currentThread().getName() + "] Time's up (" + durationSeconds + "s)! Closing auction...");
        auction.close();
    }
}
