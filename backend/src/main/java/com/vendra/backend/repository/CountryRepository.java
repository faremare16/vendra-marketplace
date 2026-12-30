package com.vendra.backend.repository;

import com.vendra.backend.entity.Country;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface CountryRepository extends CrudRepository<Country, Long> {
    List<Country> findAllByOrderByNameAsc();
}
