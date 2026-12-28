package com.eumemu.parkingcloudproject.repository;

import com.eumemu.parkingcloudproject.model.Parking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface ParkingRepository extends JpaRepository<Parking,String> {

    // Bloqueia a linha para que duas saídas simultâneas não sejam processadas.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Parking p where p.id = :id")
    Optional<Parking> findByIdForUpdate(@Param("id") String id);
}
