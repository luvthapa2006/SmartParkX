package util;

import java.time.*;
import java.time.format.DateTimeFormatter;

public class TimeUtil {

    public static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy  hh:mm a");

    public static long calculateHours(LocalDateTime entry) {
        long minutes = Duration.between(entry, LocalDateTime.now()).toMinutes();
        return Math.max(1, (long) Math.ceil(minutes / 60.0));
    }

    public static boolean isPeakHour() {
        int h = LocalTime.now().getHour();
        return (h >= 8 && h <= 10) || (h >= 18 && h <= 22);
    }

    public static String format(LocalDateTime dt) {
        return dt == null ? "N/A" : dt.format(DISPLAY_FMT);
    }

    public static String durationString(LocalDateTime entry) {
        if (entry == null) return "N/A";
        long mins = Duration.between(entry, LocalDateTime.now()).toMinutes();
        if (mins < 60) return mins + " min(s)";
        return (mins / 60) + " hr " + (mins % 60) + " min";
    }
}
