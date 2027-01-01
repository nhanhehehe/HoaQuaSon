package com.trash.ecommerce.repository;

import com.trash.ecommerce.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WardRepository extends JpaRepository<Ward, String> {
    List<Ward> findByDistrictCode(String districtCode);
    Optional<Ward> findFirstByNameContainingIgnoreCase(String name);
    Optional<Ward> findFirstByDistrictCodeAndNameIgnoreCase(String districtCode, String name);
    Optional<Ward> findFirstByDistrictCodeAndNameContainingIgnoreCase(String districtCode, String name);
    Optional<Ward> findByGhnWardCode(String ghnWardCode);
    Optional<Ward> findByGhnWardCodeIgnoreCase(String ghnWardCode);
}
