package com.Gdev.pos_lite.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

/** Tenant derivado solo del JWT autenticado; nunca de body/query/header del cliente. */
public final class TenantContext {
    private TenantContext() {}
    public static String requireTenantId(Jwt jwt) {
        String tenantId = jwt == null ? null : jwt.getClaimAsString("tenant_id");
        if (tenantId == null || tenantId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El JWT no contiene tenant_id");
        }
        return tenantId.trim();
    }
}
