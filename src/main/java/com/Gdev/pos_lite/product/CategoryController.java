package com.Gdev.pos_lite.product;
import com.Gdev.pos_lite.security.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/api/categories")
@Tag(name = "Product", description = "Endpoints para la gestión de product")
public class CategoryController {
    private final CategoryRepository repo;
    public CategoryController(CategoryRepository repo) { this.repo = repo; }
    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER','USER')")
    public List<Category> list(@AuthenticationPrincipal Jwt jwt) { return repo.findByTenantIdOrderByIdAsc(TenantContext.requireTenantId(jwt)); }
    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Category> create(@RequestBody Category input, @AuthenticationPrincipal Jwt jwt) {
        if (input.getName() == null || input.getName().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name requerido");
        Category category = Category.builder().name(input.getName().trim()).tenantId(TenantContext.requireTenantId(jwt)).build();
        Category saved = repo.save(category);
        return ResponseEntity.created(URI.create("/api/categories/" + saved.getId())).body(saved);
    }
    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER','USER')")
    public ResponseEntity<Category> get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return repo.findByIdAndTenantId(id, TenantContext.requireTenantId(jwt)).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        var category = repo.findByIdAndTenantId(id, TenantContext.requireTenantId(jwt));
        if (category.isEmpty()) return ResponseEntity.notFound().build();
        repo.delete(category.get()); return ResponseEntity.noContent().build();
    }
}
