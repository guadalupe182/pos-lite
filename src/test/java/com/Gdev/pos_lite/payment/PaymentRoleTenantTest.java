package com.Gdev.pos_lite.payment;

import com.Gdev.pos_lite.payment.controller.PaymentController;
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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sin rol conocido o sin tenant no se crean preferencias de pago (no se llama al proveedor). */
@WebMvcTest(controllers = PaymentController.class)
@Import(SecurityConfig.class)
class PaymentRoleTenantTest {

    private static final String BODY = "{\"items\":[{\"name\":\"Agua\",\"quantity\":1,\"price\":10}]}";

    @Autowired MockMvc mockMvc;
    @MockBean JwtService jwtService;

    @Test
    void autenticadoSinRolConocidoRecibe403() throws Exception {
        mockMvc.perform(post("/api/payments/create-preference")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY)
                        .with(jwt().jwt(t -> t.claim("tenant_id", "tenant-a"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void rolConocidoSinTenantRecibe403() throws Exception {
        mockMvc.perform(post("/api/payments/create-preference")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }
}
