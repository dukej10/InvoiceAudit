package co.com.credit.usecase.credit;

import lombok.experimental.UtilityClass;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@UtilityClass
public class Utility {
    public static LocalDateTime nowColombia() {
        return OffsetDateTime.now(ZoneId.of("America/Bogota"))
                .truncatedTo(ChronoUnit.MILLIS)
                .toLocalDateTime();
    }
}
