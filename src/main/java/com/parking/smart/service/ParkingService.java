package com.parking.smart.service;

import com.parking.smart.dto.EntryRequest;
import com.parking.smart.model.*;
import com.parking.smart.repository.ParkingSpotRepository;
import com.parking.smart.repository.ParkingTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ParkingService {

    private final ParkingSpotRepository spotRepo;
    private final ParkingTransactionRepository txnRepo;

    public ParkingTransaction checkIn(EntryRequest request) {

        SpotType requiredSpot = mapVehicleToSpot(request.getVehicleType());

        ParkingSpot spot = spotRepo
                .findFirstBySpotTypeAndOccupiedFalse(requiredSpot)
                .orElseThrow(() -> new RuntimeException("No parking spot available"));

        spot.setOccupied(true);
        spotRepo.save(spot);

        ParkingTransaction txn = new ParkingTransaction();
        txn.setVehicleNumber(request.getVehicleNumber());
        txn.setVehicleType(request.getVehicleType());
        txn.setEntryTime(LocalDateTime.now());
        txn.setSpot(spot);

        return txnRepo.save(txn);
    }

    public double checkOut(String vehicleNumber) {

        ParkingTransaction txn = txnRepo
                .findByVehicleNumberAndExitTimeIsNull(vehicleNumber)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        txn.setExitTime(LocalDateTime.now());

        long hours = Duration.between(txn.getEntryTime(), txn.getExitTime()).toHours();

        double fee = calculateFee(hours, txn.getVehicleType());

        txn.setFee(fee);

        ParkingSpot spot = txn.getSpot();
        spot.setOccupied(false);

        spotRepo.save(spot);
        txnRepo.save(txn);

        return fee;
    }

    private SpotType mapVehicleToSpot(VehicleType type) {

        return switch (type) {
            case MOTORCYCLE -> SpotType.SMALL;
            case CAR -> SpotType.MEDIUM;
            case BUS -> SpotType.LARGE;
        };
    }

    private double calculateFee(long hours, VehicleType type) {

        double rate = switch (type) {
            case MOTORCYCLE -> 10;
            case CAR -> 20;
            case BUS -> 50;
        };

        return Math.max(hours, 1) * rate;
    }

}