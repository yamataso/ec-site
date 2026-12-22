package com.example.ec_site.product;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Integer> {

    @Query("""
            SELECT s FROM SaleItem s
            WHERE (s.startMonth <= s.endMonth AND :month BETWEEN s.startMonth AND s.endMonth)
               OR (s.startMonth > s.endMonth AND (:month >= s.startMonth OR :month <= s.endMonth))
            ORDER BY s.saleItemId ASC
            """)
    List<SaleItem> findActiveSalesByMonth(@Param("month") Integer month);
}