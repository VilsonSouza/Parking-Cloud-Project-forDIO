package com.eumemu.parkingcloudproject.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.CONFLICT)
public class ParkingAlreadyCheckedOutException extends RuntimeException {

    public ParkingAlreadyCheckedOutException(String id) {
        super("Parking already checked out: " + id);
    }
}
