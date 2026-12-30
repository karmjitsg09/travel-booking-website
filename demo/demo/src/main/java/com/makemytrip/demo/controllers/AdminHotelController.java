package com.makemytrip.demo.controllers;

import com.makemytrip.demo.dto.HotelRequest;
import com.makemytrip.demo.dto.HotelResponse;
import com.makemytrip.demo.services.HotelServices;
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
@RequestMapping("/admin/hotels")
public class AdminHotelController {

    private final HotelServices hotelServices;

    public AdminHotelController(HotelServices hotelServices) {
        this.hotelServices = hotelServices;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HotelResponse create(@Valid @RequestBody HotelRequest request) {
        return hotelServices.create(request);
    }

    @PutMapping("/{id}")
    public HotelResponse update(@PathVariable String id, @Valid @RequestBody HotelRequest request) {
        return hotelServices.update(id, request);
    }

    @PatchMapping("/{id}/activate")
    public HotelResponse activate(@PathVariable String id) {
        return hotelServices.setActive(id, true);
    }

    @PatchMapping("/{id}/deactivate")
    public HotelResponse deactivate(@PathVariable String id) {
        return hotelServices.setActive(id, false);
    }
}
