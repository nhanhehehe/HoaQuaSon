package com.trash.ecommerce.repository;

import com.trash.ecommerce.entity.District;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DistrictRepository extends JpaRepository<District, String> {
    List<District> findByProvinceCode(String provinceCode);
    Optional<District> findFirstByNameContainingIgnoreCase(String name);
    Optional<District> findFirstByProvinceCodeAndNameIgnoreCase(String provinceCode, String name);
    Optional<District> findFirstByProvinceCodeAndNameContainingIgnoreCase(String provinceCode, String name);
    Optional<District> findByGhnDistrictId(Integer ghnDistrictId);
}
