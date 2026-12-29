package com.Gdev.pos_lite.product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByTenantIdOrderByIdAsc(String tenantId);
    Optional<Category> findByIdAndTenantId(Long id, String tenantId);
    Optional<Category> findByNameIgnoreCaseAndTenantId(String name, String tenantId);
}
