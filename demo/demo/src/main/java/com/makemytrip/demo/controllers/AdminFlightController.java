package com.makemytrip.demo.controllers;

import com.makemytrip.demo.dto.FlightRequest;
import com.makemytrip.demo.dto.FlightResponse;
import com.makemytrip.demo.services.FlightServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// SecurityConfig only lets ADMIN users reach /admin/**.
@RestController
@RequestMapping("/admin/flights")
public class AdminFlightController {

    private final FlightServices flightServices;

    public AdminFlightController(FlightServices flightServices) {
        this.flightServices = flightServices;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlightResponse create(@Valid @RequestBody FlightRequest request) {
        return flightServices.create(request);
    }

    @PutMapping("/{id}")
    public FlightResponse update(@PathVariable String id, @Valid @RequestBody FlightRequest request) {
        return flightServices.update(id, request);
    }

    @PatchMapping("/{id}/activate")
    public FlightResponse activate(@PathVariable String id) {
        return flightServices.setActive(id, true);
    }

    @PatchMapping("/{id}/deactivate")
    public FlightResponse deactivate(@PathVariable String id) {
        return flightServices.setActive(id, false);
    }
}
