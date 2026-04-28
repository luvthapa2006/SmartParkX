package model;

public class ParkingSlot {
    private int slotId;
    private boolean occupied;
    private String type; // NORMAL / EV

    public ParkingSlot(int id, String type) {
        this.slotId   = id;
        this.type     = type;
        this.occupied = false;
    }

    public int    getSlotId()              { return slotId; }
    public boolean isOccupied()            { return occupied; }
    public String getType()               { return type; }
    public void   setOccupied(boolean v)  { this.occupied = v; }
}
