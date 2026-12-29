package com.Gdev.pos_lite.branch;

import com.Gdev.pos_lite.branch.dto.BranchRequest;
import com.Gdev.pos_lite.branch.dto.BranchResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.Gdev.pos_lite.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/branches")
@RequiredArgsConstructor
@Tag(name = "Branch", description = "Endpoints para la gestión de sucursales")
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER','USER')")
    @Operation(summary = "Obtener todas las sucursales activas")
    public ResponseEntity<List<BranchResponse>> getAllBranches(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(branchService.findAll(TenantContext.requireTenantId(jwt)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER','USER')")
    @Operation(summary = "Obtener una sucursal por ID")
    public ResponseEntity<BranchResponse> getBranchById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(branchService.findById(id, TenantContext.requireTenantId(jwt)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Crear una nueva sucursal")
    public ResponseEntity<BranchResponse> createBranch(@Valid @RequestBody BranchRequest request, @AuthenticationPrincipal Jwt jwt) {
        return new ResponseEntity<>(branchService.create(request, TenantContext.requireTenantId(jwt)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Actualizar una sucursal existente")
    public ResponseEntity<BranchResponse> updateBranch(
            @PathVariable Long id, 
            @Valid @RequestBody BranchRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(branchService.update(id, request, TenantContext.requireTenantId(jwt)));
    }

    @PatchMapping("/{id}/toggle-active")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Activar/Desactivar una sucursal")
    public ResponseEntity<BranchResponse> toggleBranchActive(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(branchService.toggleActive(id, TenantContext.requireTenantId(jwt)));
    }
}
