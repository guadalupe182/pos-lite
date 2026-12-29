package com.Gdev.pos_lite.product;

import com.Gdev.pos_lite.product.dto.ProductCreateDto;
import com.Gdev.pos_lite.product.dto.ProductUpdateDto;
import com.Gdev.pos_lite.product.dto.ProductDto;
import com.Gdev.pos_lite.branch.BranchRepository;
import com.Gdev.pos_lite.product.dto.ProductAdjustDto;
import com.Gdev.pos_lite.security.TenantContext;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Product", description = "Endpoints para la gestión de product")
public class ProductController {

    private final ProductRepository productRepo;

    private final CategoryRepository categoryRepo;

    private final ProductService productService;
    private final BranchRepository branchRepo;

    public ProductController(ProductRepository productRepo, CategoryRepository categoryRepo, ProductService productService, BranchRepository branchRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.productService = productService;
        this.branchRepo = branchRepo;
    }

    // === GET: lista (DTO + fetch join) ===
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER','USER')")
    @Operation(summary = "list", description = "Endpoint para list")
    public List<ProductDto> list(@AuthenticationPrincipal Jwt jwt) {
        return productRepo.findAllWithCategoryByTenantId(TenantContext.requireTenantId(jwt), Sort.by("id").ascending()).stream().map(ProductDto::from).toList();
    }

    // === POST: crear ===
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "create", description = "Endpoint para create")
    public ProductDto create(@Valid @RequestBody ProductCreateDto in, @AuthenticationPrincipal Jwt jwt) {
        String tenantId = TenantContext.requireTenantId(jwt);
        var category = categoryRepo.findByIdAndTenantId(in.categoryId(), tenantId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        var branch = branchRepo.findByIdAndTenantId(in.branchId(), tenantId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found"));
        var entity = Product.builder().name(in.name()).barcode(in.barcode()).category(category).branch(branch).tenantId(tenantId).price(in.price()).stock(in.stock()).minStock(in.minStock()).build();
        return ProductDto.from(productRepo.save(entity));
    }

    // === PUT: actualizar ===
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "update", description = "Endpoint para update")
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductUpdateDto in, @AuthenticationPrincipal Jwt jwt) {
        String tenantId = TenantContext.requireTenantId(jwt);
        var db = productRepo.findByIdAndTenantId(id, tenantId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        db.setName(in.name());
        db.setBarcode(in.barcode());
        db.setPrice(in.price());
        db.setStock(in.stock());
        db.setMinStock(in.minStock());
        if (in.categoryId() != null) {
            var category = categoryRepo.findByIdAndTenantId(in.categoryId(), tenantId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
            db.setCategory(category);
        }
        return ProductDto.from(productRepo.save(db));
    }

    // === DELETE ===
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "delete", description = "Endpoint para delete")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        var db = productRepo.findByIdAndTenantId(id, TenantContext.requireTenantId(jwt)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        productRepo.delete(db);
        return ResponseEntity.noContent().build();
    }

    // === GET por código de barras (DTO) ===
    @GetMapping("/barcode/{code}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER','USER')")
    @Operation(summary = "getByBarcode", description = "Endpoint para getbybarcode")
    public ResponseEntity<ProductDto> getByBarcode(@PathVariable String code, @AuthenticationPrincipal Jwt jwt) {
        return productRepo.findByBarcodeAndTenantId(code, TenantContext.requireTenantId(jwt)).map(ProductDto::from).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // === Low stock ===
    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER','USER')")
    @Operation(summary = "lowStock", description = "Endpoint para lowstock")
    public List<ProductDto> lowStock(@RequestParam(required = false) Integer threshold, @AuthenticationPrincipal Jwt jwt) {
        return productRepo.findLowStockByTenantId(TenantContext.requireTenantId(jwt), threshold).stream().map(ProductDto::from).toList();
    }

    // === Descuento directo por ID (legacy helper) ===
    @PatchMapping("/{id}/decrement")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "decrement", description = "Endpoint para decrement")
    public ProductDto decrement(@PathVariable Long id, @RequestParam(defaultValue = "1") int qty, @AuthenticationPrincipal Jwt jwt) {
        if (qty <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "qty debe ser > 0");
        var p = productRepo.findByIdAndTenantId(id, TenantContext.requireTenantId(jwt)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        var current = p.getStock() == null ? 0 : p.getStock();
        if (current < qty)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sin stock suficiente");
        p.setStock(current - qty);
        return ProductDto.from(productRepo.save(p));
    }

    // === Ajuste por barcode (IN/OUT) ===
    @PostMapping("/adjust-by-barcode")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "adjustOne", description = "Endpoint para adjustone")
    public ProductDto adjustOne(@Valid @RequestBody ProductAdjustDto req, @AuthenticationPrincipal Jwt jwt) {
        var saved = productService.adjustByBarcode(req, TenantContext.requireTenantId(jwt));
        return ProductDto.from(saved);
    }

    // === Ajuste batch por barcode ===
    @PostMapping("/adjust-batch")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "adjustBatch", description = "Endpoint para adjustbatch")
    public List<ProductDto> adjustBatch(@Valid @RequestBody List<ProductAdjustDto> items, @AuthenticationPrincipal Jwt jwt) {
        String tenantId = TenantContext.requireTenantId(jwt);
        var out = new java.util.ArrayList<ProductDto>();
        for (var it : items) {
            var saved = productService.adjustByBarcode(it, tenantId);
            out.add(ProductDto.from(saved));
        }
        return out;
    }
}