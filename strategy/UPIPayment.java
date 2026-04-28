package strategy;

public class UPIPayment implements PaymentStrategy {
    public void pay(double amount) {
        System.out.println("Paid Rs." + amount + " via UPI");
    }
}
