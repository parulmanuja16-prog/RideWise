package com.airtribe.ridewise.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Small date/time utility helpers used by the demo application.
 */
public class DateUtil {
    /**
     * Formats the provided {@link LocalDateTime} as a short date string (dd-MM-yyyy).
     * Returns an empty string when {@code date} is null.
     *
     * @param date the date/time to format
     * @return formatted date string or empty string when {@code date} is null
     */
    static public String dateToString(LocalDateTime date){
        if(null != date){
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            return formatter.format(date);
        }
        else
            return "";
    }

}
