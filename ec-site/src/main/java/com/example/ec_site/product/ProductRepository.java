package com.example.ec_site.product;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query("""
            SELECT p FROM Product p
            LEFT JOIN Company c ON p.companyId = c.companyId
            WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
              AND (
                    :keyword IS NULL OR :keyword = ''
                    OR LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(p.comment) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            ORDER BY p.productId ASC
            """)
    List<Product> searchProducts(
            @Param("keyword") String keyword,
            @Param("categoryId") Integer categoryId);
}