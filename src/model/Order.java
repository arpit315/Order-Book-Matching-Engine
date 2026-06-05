package model;

public class Order {


    private final String traderName;
    private final String side; // BUY or SELL
    private final int price;
    private final int quantity;

    public Order(String traderName, String side, int price, int quantity) {
        this.traderName = traderName;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
    }

    public String getTraderName() {
        return traderName;
    }

    public String getSide() {
        return side;
    }

    public int getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return traderName +
                " " +
                side +
                " Price=" +
                price +
                " Qty=" +
                quantity;
    }
}