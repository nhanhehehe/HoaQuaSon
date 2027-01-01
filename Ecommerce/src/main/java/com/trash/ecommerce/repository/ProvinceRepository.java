package com.trash.ecommerce.repository;

import com.trash.ecommerce.entity.Province;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProvinceRepository extends JpaRepository<Province, String> {
    Optional<Province> findFirstByNameIgnoreCase(String name);
    Optional<Province> findFirstByNameContainingIgnoreCase(String name);
    Optional<Province> findByGhnProvinceId(Integer ghnProvinceId);
}
