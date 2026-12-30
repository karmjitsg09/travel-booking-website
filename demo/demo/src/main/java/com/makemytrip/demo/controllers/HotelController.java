package com.makemytrip.demo.controllers;

import com.makemytrip.demo.dto.HotelResponse;
import com.makemytrip.demo.dto.HotelSearchRequest;
import com.makemytrip.demo.dto.PageResponse;
import com.makemytrip.demo.services.HotelServices;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Open to everyone, including visitors who are not logged in.
@RestController
@RequestMapping("/hotels")
public class HotelController {

    private final HotelServices hotelServices;

    public HotelController(HotelServices hotelServices) {
        this.hotelServices = hotelServices;
    }

    @GetMapping
    public PageResponse<HotelResponse> search(@Valid @ModelAttribute HotelSearchRequest request) {
        return hotelServices.search(request);
    }

    @GetMapping("/{id}")
    public HotelResponse get(@PathVariable String id) {
        return hotelServices.getPublic(id);
    }
}
