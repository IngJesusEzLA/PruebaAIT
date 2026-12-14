package com.ait.driver.repository;

import com.ait.driver.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DriverRepository extends JpaRepository<Driver , UUID> {

    boolean existsByLicenseNumber(String license_number);

    List<Driver> findByActiveTrueOrderByNameAsc();
}
