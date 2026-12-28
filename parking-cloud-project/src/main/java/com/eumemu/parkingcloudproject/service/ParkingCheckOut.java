package com.eumemu.parkingcloudproject.service;

import com.eumemu.parkingcloudproject.model.Parking;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class ParkingCheckOut {
    private static final long ONE_HOUR = 60;
    private static final long ONE_DAY = 24 * ONE_HOUR;
    private static final long FIRST_HOUR_VALUE = 5;
    private static final long ADDITIONAL_HOUR_VALUE = 2;
    private static final long DAY_VALUE = 20;

    public static BigDecimal getBill(Parking parking) {
        return getBill(parking.getEntryDate(), parking.getExitDate());
    }

    /**
     * R$ 5 na primeira hora, R$ 2 por hora adicional iniciada,
     * com teto de R$ 20 a cada período de 24 horas.
     */
    private static BigDecimal getBill(LocalDateTime entryDate, LocalDateTime exitDate) {
        long minutes = Math.max(1, entryDate.until(exitDate, ChronoUnit.MINUTES));
        long days = minutes / ONE_DAY;
        long rest = minutes % ONE_DAY;
        long restValue = rest == 0 ? 0
                : Math.min(DAY_VALUE, FIRST_HOUR_VALUE + ADDITIONAL_HOUR_VALUE * ((rest - 1) / ONE_HOUR));
        return BigDecimal.valueOf(days * DAY_VALUE + restValue).setScale(2, RoundingMode.UNNECESSARY);
    }
}
