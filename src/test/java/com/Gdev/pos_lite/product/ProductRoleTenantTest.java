package com.Gdev.pos_lite.product;

import com.Gdev.pos_lite.branch.BranchRepository;
import com.Gdev.pos_lite.security.JwtService;
import com.Gdev.pos_lite.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Rol + tenant: el rol autoriza la acción, el tenant del JWT acota el recurso. */
@WebMvcTest(controllers = ProductController.class)
@Import(SecurityConfig.class)
class ProductRoleTenantTest {

    private static final String BODY = """
            {"name":"Agua","barcode":"7501","stock":5,"minStock":1,"price":10.00,"categoryId":2}
            """;

    @Autowired MockMvc mockMvc;
    @MockBean ProductRepository productRepo;
    @MockBean CategoryRepository categoryRepo;
    @MockBean ProductService productService;
    @MockBean BranchRepository branchRepo;
    @MockBean JwtService jwtService;

    @Test
    void cashierDelMismoTenantNoPuedeModificarProductos() throws Exception {
        mockMvc.perform(put("/api/products/1").contentType(MediaType.APPLICATION_JSON).content(BODY)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CASHIER"))
                                .jwt(t -> t.claim("tenant_id", "tenant-a"))))
                .andExpect(status().isForbidden());
        verifyNoInteractions(productRepo);
    }

    @Test
    void managerDeOtroTenantRecibe404SinFiltrarExistencia() throws Exception {
        when(productRepo.findByIdAndTenantId(1L, "tenant-b")).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/products/1").contentType(MediaType.APPLICATION_JSON).content(BODY)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))
                                .jwt(t -> t.claim("tenant_id", "tenant-b"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void managerDelTenantDuenoSiPuedeModificar() throws Exception {
        Category category = Category.builder().name("Bebidas").tenantId("tenant-a").build();
        Product product = Product.builder().name("Agua").barcode("7501").category(category)
                .tenantId("tenant-a").price(BigDecimal.TEN).stock(5).minStock(1).active(true).build();
        when(productRepo.findByIdAndTenantId(1L, "tenant-a")).thenReturn(Optional.of(product));
        when(categoryRepo.findByIdAndTenantId(2L, "tenant-a")).thenReturn(Optional.of(category));
        when(productRepo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(put("/api/products/1").contentType(MediaType.APPLICATION_JSON).content(BODY)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))
                                .jwt(t -> t.claim("tenant_id", "tenant-a"))))
                .andExpect(status().isOk());
    }
}
