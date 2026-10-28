package domain;

public class StandardOrder extends Order {
    public StandardOrder(User customer) { super(customer); }

    @Override
    public String getOrderType() { return "STANDARD"; }
}