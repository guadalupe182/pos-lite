package com.Gdev.pos_lite.product;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByTenantIdOrderByIdAsc(String tenantId);
    Optional<Product> findByIdAndTenantId(Long id, String tenantId);
    Optional<Product> findByBarcodeAndTenantId(String barcode, String tenantId);
    @Query("select p from Product p join fetch p.category where p.tenantId = :tenantId")
    List<Product> findAllWithCategoryByTenantId(@Param("tenantId") String tenantId, Sort sort);
    @Query("""
         select p from Product p join fetch p.category
        where p.tenantId = :tenantId and ((:t is null and p.stock < p.minStock) or (:t is not null and p.stock < :t))
        """)
    List<Product> findLowStockByTenantId(@Param("tenantId") String tenantId, @Param("t") Integer threshold);
    // Solo uso interno del scheduler de notificaciones; nunca exponer por API.
    @Query("select p from Product p join fetch p.category where p.tenantId is not null and p.stock < p.minStock")
    List<Product> findLowStockAllTenantsInternal();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.barcode = :barcode and p.tenantId = :tenantId")
    Optional<Product> findWithLockByBarcodeAndTenantId(@Param("barcode") String barcode, @Param("tenantId") String tenantId);
}
