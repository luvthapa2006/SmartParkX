package model;

import java.time.LocalDateTime;

public class Ticket {
    private final String txnId;
    private final String vehicleNumber;
    private final String vehicleType;
    private final int    slotId;
    private final LocalDateTime entryTime;

    public Ticket(String vehicleNumber, String vehicleType, int slotId) {
        // TxnID = TXN + last 6 digits of current time millis
        this.txnId         = "TXN" + (System.currentTimeMillis() % 1_000_000L);
        this.vehicleNumber = vehicleNumber;
        this.vehicleType   = vehicleType;
        this.slotId        = slotId;
        this.entryTime     = LocalDateTime.now();
    }

    public String        getTxnId()         { return txnId; }
    public String        getVehicleNumber()  { return vehicleNumber; }
    public String        getVehicleType()    { return vehicleType; }
    public int           getSlotId()         { return slotId; }
    public LocalDateTime getEntryTime()      { return entryTime; }
}
