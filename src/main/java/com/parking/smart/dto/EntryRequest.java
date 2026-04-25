package com.parking.smart.dto;

import com.parking.smart.model.VehicleType;
import lombok.Data;

@Data
public class EntryRequest {
    private String vehicleNumber;
    private VehicleType vehicleType;
}