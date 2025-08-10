package com.example.todo;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class DateFormatUtil {

    private static final DateTimeFormatter BUILDER_FMT = new DateTimeFormatterBuilder()
                                                                .parseCaseInsensitive()
                                                                .parseLenient()
                                                                .appendPattern("EEE, dd MMM yyyy HH:mm")
                                                                .appendLiteral(' ')
                                                                .appendZoneId()                  // ↳ handles “Asia/Kolkata” correctly
                                                                .toFormatter(Locale.ENGLISH);

    public static String toStandardString(ZonedDateTime date) {
        return BUILDER_FMT.format(date);
    }

    public static ZonedDateTime fromStandardString(String str) throws DateTimeParseException {
        return ZonedDateTime.parse(str, BUILDER_FMT);
    }

    public static void main(String[] args) {
        String input = "Thu, 05 Jun 2025 13:48 Asia/Kolkata";
        ZonedDateTime zdt = fromStandardString(input);
        System.out.println(zdt);  // 2025-06-05T13:48+05:30[Asia/Kolkata]
    }
}
