package domain;

public class ExpressOrder extends Order {
    private static final double EXPRESS_FEE = 5.0;

    public ExpressOrder(User customer) { super(customer); }

    @Override
    public String getOrderType() { return "EXPRESS"; }

    @Override
    public double calculateExtraFee() { return EXPRESS_FEE; }
}
