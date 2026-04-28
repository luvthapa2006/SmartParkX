package service;

import model.*;

import java.util.*;

public class ParkingManager {

    // ── Singleton ──────────────────────────────────────────────────────────
    private static ParkingManager instance;

    public static ParkingManager getInstance() {
        if (instance == null) instance = new ParkingManager();
        return instance;
    }

    // ── State ──────────────────────────────────────────────────────────────
    private final List<ParkingSlot>      slots         = new ArrayList<>();
    private final Map<String, Ticket>    activeTickets = new HashMap<>();
    private final Map<String, Vehicle>   activeVehicles= new HashMap<>(); // plate → Vehicle

    private ParkingManager() {
        for (int i = 1; i <= 10; i++) slots.add(new ParkingSlot(i, "NORMAL"));
        for (int i = 11; i <= 15; i++) slots.add(new ParkingSlot(i, "EV"));
    }

    // ── Slot Allocation ────────────────────────────────────────────────────

    private ParkingSlot allocateSlot(Vehicle vehicle) {
        boolean wantEV = vehicle instanceof EVCar;
        for (ParkingSlot s : slots) {
            if (!s.isOccupied()) {
                boolean isEV = s.getType().equals("EV");
                if (wantEV == isEV) {
                    s.setOccupied(true);
                    return s;
                }
            }
        }
        // Fallback: any free slot
        for (ParkingSlot s : slots) {
            if (!s.isOccupied()) {
                s.setOccupied(true);
                return s;
            }
        }
        return null;
    }

    // ── Public API ─────────────────────────────────────────────────────────

    public Ticket parkVehicle(Vehicle vehicle) {
        if (activeTickets.containsKey(vehicle.getNumber())) return null; // already parked
        ParkingSlot slot = allocateSlot(vehicle);
        if (slot == null) return null;

        Ticket ticket = new Ticket(vehicle.getNumber(), vehicle.getType(), slot.getSlotId());
        activeTickets.put(vehicle.getNumber(), ticket);
        activeVehicles.put(vehicle.getNumber(), vehicle);
        return ticket;
    }

    public Ticket removeVehicle(String plate) {
        Ticket t = activeTickets.remove(plate);
        activeVehicles.remove(plate);
        if (t != null) {
            slots.stream()
                 .filter(s -> s.getSlotId() == t.getSlotId())
                 .findFirst()
                 .ifPresent(s -> s.setOccupied(false));
        }
        return t;
    }

    public Vehicle getVehicle(String plate) {
        return activeVehicles.get(plate);
    }

    public boolean isParked(String plate) {
        return activeTickets.containsKey(plate);
    }

    public List<ParkingSlot> getSlots() { return slots; }

    // ── Dashboard stats ────────────────────────────────────────────────────
    public int totalSlots()     { return slots.size(); }
    public int occupiedSlots()  { return (int) slots.stream().filter(ParkingSlot::isOccupied).count(); }
    public int availableSlots() { return totalSlots() - occupiedSlots(); }
}
