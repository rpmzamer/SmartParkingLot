package com.parking.smart.repository;

import com.parking.smart.model.ParkingSpot;
import com.parking.smart.model.SpotType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    Optional<ParkingSpot> findFirstBySpotTypeAndOccupiedFalse(SpotType spotType);

}