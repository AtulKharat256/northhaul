package com.northhaul.controller;

import com.northhaul.dto.request.CreateDriverRequest;
import com.northhaul.dto.request.CreateTruckRequest;
import com.northhaul.entity.Driver;
import com.northhaul.entity.Truck;
import com.northhaul.service.FleetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fleet")
@RequiredArgsConstructor
public class FleetController {

    private final FleetService fleetService;

    @PostMapping("/trucks")
    public ResponseEntity<Truck> addTruck(@Valid @RequestBody CreateTruckRequest request) {
        Truck truck = fleetService.addTruck(request);
        return new ResponseEntity<>(truck, HttpStatus.CREATED);
    }

    @PostMapping("/drivers")
    public ResponseEntity<Driver> addDriver(@Valid @RequestBody CreateDriverRequest request) {
        Driver driver = fleetService.addDriver(request);
        return new ResponseEntity<>(driver, HttpStatus.CREATED);
    }
}
