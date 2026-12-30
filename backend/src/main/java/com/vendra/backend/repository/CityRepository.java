package com.vendra.backend.repository;

import com.vendra.backend.entity.City;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface CityRepository extends CrudRepository<City, Long> {
    List<City> findByCountryIdOrderByNameAsc(Long countryId);
}
