package com.notix.product.repository;

import com.notix.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepository extends JpaRepository<Product, Long> {
    
    //PESSIMISTIC LOCKING - lock row for update assuming collision is likely
    // @Lock(LockModeType.PESSIMISTIC_WRITE)
    // @Query("SELECT p FROM Product p WHERE p.id = :id")
    // Optional<Product> findByIdWithLock(@Param("id") Long id);
}