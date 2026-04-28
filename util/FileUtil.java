package util;

import java.io.*;
import java.time.LocalDateTime;

public class FileUtil {

    private static final String DATA_FILE = "data/parking_data.txt";

    public static void writeToFile(String data) {
        try {
            new File("data").mkdirs();          // create dir if absent
            try (FileWriter fw = new FileWriter(DATA_FILE, true)) {
                fw.write(data + "\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void logEntry(String txnId, String plate, String type, int slot) {
        writeToFile("[ENTRY]  TxnID=" + txnId
                + "  Vehicle=" + plate
                + "  Type=" + type
                + "  Slot=" + slot
                + "  Time=" + TimeUtil.format(LocalDateTime.now()));
    }

    public static void logExit(String txnId, String plate, int slot,
                                String entry, String exit, double fee) {
        writeToFile("[EXIT]   TxnID=" + txnId
                + "  Vehicle=" + plate
                + "  Slot=" + slot
                + "  Entry=" + entry
                + "  Exit=" + exit
                + "  Fee=Rs." + String.format("%.2f", fee));
    }
}
