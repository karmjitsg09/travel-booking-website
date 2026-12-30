package com.makemytrip.demo.controllers;

import com.makemytrip.demo.dto.FlightResponse;
import com.makemytrip.demo.dto.FlightSearchRequest;
import com.makemytrip.demo.dto.PageResponse;
import com.makemytrip.demo.services.FlightServices;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Open to everyone, including visitors who are not logged in.
@RestController
@RequestMapping("/flights")
public class FlightController {

    private final FlightServices flightServices;

    public FlightController(FlightServices flightServices) {
        this.flightServices = flightServices;
    }

    @GetMapping
    public PageResponse<FlightResponse> search(@Valid @ModelAttribute FlightSearchRequest request) {
        return flightServices.search(request);
    }

    @GetMapping("/{id}")
    public FlightResponse get(@PathVariable String id) {
        return flightServices.getPublic(id);
    }
}
