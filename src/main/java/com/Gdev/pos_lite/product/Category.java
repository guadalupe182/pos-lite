package com.Gdev.pos_lite.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "category", uniqueConstraints = @UniqueConstraint(name = "uk_category_tenant_name", columnNames = {"tenant_id", "name"}))
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler", "tenantId" })
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "tenant_id", length = 120)
    private String tenantId;
}
