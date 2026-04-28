package model;

public class Car extends Vehicle {
    public Car(String number) { super(number, "Car"); }
    @Override public double calculateBaseRate() { return 50; }
}
