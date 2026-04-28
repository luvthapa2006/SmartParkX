package service;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * ReservationService – Singleton so reservations persist
 * across all ReservationPanel instances for the app lifetime.
 */
public class ReservationService {

    // ── Singleton ──────────────────────────────────────────────────────────
    private static ReservationService instance;

    public static ReservationService getInstance() {
        if (instance == null) instance = new ReservationService();
        return instance;
    }

    private ReservationService() {}

    // ── State ──────────────────────────────────────────────────────────────
    private final Set<String> reservations = new LinkedHashSet<>(); // preserves insertion order

    public boolean reserve(String vehicleNumber) {
        return reservations.add(vehicleNumber);
    }

    /** Called on vehicle entry – clears the reservation automatically. */
    public boolean cancel(String vehicleNumber) {
        return reservations.remove(vehicleNumber);
    }

    public boolean isReserved(String vehicleNumber) {
        return reservations.contains(vehicleNumber);
    }

    public Set<String> getAll() { return reservations; }
}
