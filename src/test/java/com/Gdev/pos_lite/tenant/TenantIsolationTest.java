package com.Gdev.pos_lite.tenant;

import com.Gdev.pos_lite.branch.Branch;
import com.Gdev.pos_lite.branch.BranchRepository;
import com.Gdev.pos_lite.product.Category;
import com.Gdev.pos_lite.product.CategoryRepository;
import com.Gdev.pos_lite.product.Product;
import com.Gdev.pos_lite.product.ProductRepository;
import com.Gdev.pos_lite.sale.Sale;
import com.Gdev.pos_lite.sale.SaleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TenantIsolationTest {
    @Autowired BranchRepository branches;
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;
    @Autowired SaleRepository sales;

    @Test
    void tenantBNoVeNiResuelveDatosDeTenantA() {
        Branch branchA = branches.save(Branch.builder().name("Centro").address("A").phone("1").tenantId("tenant-a").build());
        Category categoryA = categories.save(Category.builder().name("Bebidas").tenantId("tenant-a").build());
        Product productA = products.save(Product.builder().name("Agua").barcode("7501").category(categoryA).branch(branchA)
                .tenantId("tenant-a").price(BigDecimal.TEN).stock(5).minStock(1).active(true).build());
        Sale saleA = new Sale(); saleA.setTenantId("tenant-a"); saleA.setTotal(10.0); saleA.setSaleDate(Instant.now());
        sales.save(saleA);

        assertThat(branches.findByIdAndTenantId(branchA.getId(), "tenant-b")).isEmpty();
        assertThat(categories.findByIdAndTenantId(categoryA.getId(), "tenant-b")).isEmpty();
        assertThat(products.findByIdAndTenantId(productA.getId(), "tenant-b")).isEmpty();
        assertThat(products.findByBarcodeAndTenantId("7501", "tenant-b")).isEmpty();
        assertThat(products.findByTenantIdOrderByIdAsc("tenant-b")).isEmpty();
        assertThat(sales.findByTenantIdAndSaleDateBetween("tenant-b", Instant.now().minusSeconds(60), Instant.now().plusSeconds(60))).isEmpty();
    }

    @Test
    void mismoBarcodeYCategoriaPuedenExistirEnTenantsDistintos() {
        Branch branchB = branches.save(Branch.builder().name("Centro").address("B").phone("2").tenantId("tenant-b").build());
        Category categoryB = categories.save(Category.builder().name("Bebidas").tenantId("tenant-b").build());
        Branch branchA = branches.save(Branch.builder().name("Centro").address("A").phone("1").tenantId("tenant-a").build());
        Category categoryA = categories.save(Category.builder().name("Bebidas").tenantId("tenant-a").build());
        products.save(Product.builder().name("Agua A").barcode("7501").category(categoryA).branch(branchA)
                .tenantId("tenant-a").price(BigDecimal.TEN).stock(5).minStock(1).active(true).build());
        products.save(Product.builder().name("Agua B").barcode("7501").category(categoryB).branch(branchB)
                .tenantId("tenant-b").price(BigDecimal.TEN).stock(5).minStock(1).active(true).build());

        assertThat(products.findByBarcodeAndTenantId("7501", "tenant-a")).get().extracting(Product::getName).isEqualTo("Agua A");
        assertThat(products.findByBarcodeAndTenantId("7501", "tenant-b")).get().extracting(Product::getName).isEqualTo("Agua B");
    }
}
