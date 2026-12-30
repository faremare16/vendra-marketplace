package com.vendra.backend.controller;


import com.vendra.backend.entity.City;
import com.vendra.backend.entity.Country;
import com.vendra.backend.repository.CityRepository;
import com.vendra.backend.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final CountryRepository countryRepository;
    private final CityRepository cityRepository;

    @GetMapping("/countries")
    public ResponseEntity<List<Country>> getCountries() {
        return ResponseEntity.ok(countryRepository.findAllByOrderByNameAsc());
    }

    @GetMapping("/countries/{countryId}/cities")
    public ResponseEntity<List<City>> getCitiesByCountry(@PathVariable Long countryId) {
        return ResponseEntity.ok(cityRepository.findByCountryIdOrderByNameAsc(countryId));
    }
}
