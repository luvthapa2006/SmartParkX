package model;

public class Bike extends Vehicle {
    public Bike(String number) { super(number, "Bike"); }
    @Override public double calculateBaseRate() { return 20; }
}
