package model;

public class EVCar extends Vehicle {
    public EVCar(String number) { super(number, "EV"); }
    @Override public double calculateBaseRate() { return 40; }
}
