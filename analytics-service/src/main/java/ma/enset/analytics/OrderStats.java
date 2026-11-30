package ma.enset.analytics;

/** Aggregated value of one 5-second window: number of orders and their total amount. */
public class OrderStats {
    private long count;
    private double total;

    public OrderStats() {
    }

    public OrderStats(long count, double total) {
        this.count = count;
        this.total = total;
    }

    public OrderStats add(double amount) {
        return new OrderStats(count + 1, total + amount);
    }

    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
