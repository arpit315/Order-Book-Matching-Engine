package model;

public class Trade {

    private final Order buyOrder;
    private final Order sellOrder;
    private final int matchedPrice;

    public Trade(Order buyOrder, Order sellOrder, int matchedPrice) {
        this.buyOrder = buyOrder;
        this.sellOrder = sellOrder;
        this.matchedPrice = matchedPrice;
    }

    public Order getBuyOrder() {
        return buyOrder;
    }

    public Order getSellOrder() {
        return sellOrder;
    }

    public int getMatchedPrice() {
        return matchedPrice;
    }

    @Override
    public String toString() {
        return "TRADE -> BUYER: "
                + buyOrder.getTraderName()
                + ", SELLER: "
                + sellOrder.getTraderName()
                + ", PRICE: "
                + matchedPrice;
    }
}