package edu.wgu.d387_sample_code.partB;


import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;


@Component
public class TimezoneConversion {

    public String getTimezoneConversion() {
        ZoneId zEastern = ZoneId.of("America/New_York");
        ZoneId zMountain = ZoneId.of("America/Denver");
        ZoneId zUTC = ZoneId.of("UTC");
        ZoneId zoneId = ZoneId.systemDefault();


        LocalDateTime localDateTime = LocalDateTime.now();
        ZonedDateTime zonedDateTime = localDateTime.atZone(zoneId);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        String eastern = zonedDateTime.withZoneSameInstant(zEastern).format(formatter);
        String mountain = zonedDateTime.withZoneSameInstant(zMountain).format(formatter);
        String utc = zonedDateTime.withZoneSameInstant(zUTC).format(formatter);

        return "Times: " + eastern + " ET, " + mountain + " MT, " + utc + " UTC";


    }

}
