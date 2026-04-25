package com.parking.smart.controller;

import com.parking.smart.dto.EntryRequest;
import com.parking.smart.service.ParkingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/parking")
@RequiredArgsConstructor
public class ParkingController {

    private final ParkingService parkingService;

    @PostMapping("/entry")
    public String vehicleEntry(@RequestBody EntryRequest request) {

        parkingService.checkIn(request);

        return "Vehicle parked successfully";
    }

    @PostMapping("/exit")
    public double vehicleExit(@RequestParam String vehicleNumber) {

        return parkingService.checkOut(vehicleNumber);
    }

}