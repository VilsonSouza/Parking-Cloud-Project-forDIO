package com.eumemu.parkingcloudproject.service;

import com.eumemu.parkingcloudproject.model.Parking;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParkingCheckOutTest {

    @ParameterizedTest
    @CsvSource({
            "0,5.00", "60,5.00", "61,7.00", "120,7.00", "121,9.00",
            "480,19.00", "481,20.00", "1440,20.00", "1441,25.00",
            "2879,40.00", "2880,40.00"
    })
    void calculatesBill(long minutes, BigDecimal expected) {
        LocalDateTime entry = LocalDateTime.of(2026, 1, 1, 0, 0);
        Parking parking = new Parking();
        parking.setEntryDate(entry);
        parking.setExitDate(entry.plusMinutes(minutes));

        assertEquals(expected, ParkingCheckOut.getBill(parking));
    }
}
