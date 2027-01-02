package com.Gdev.pos_lite.sale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

@Schema(description = "DTO para SaleRequest")
public class SaleRequest {

    @Schema(description = "Campo items", example = "ejemplo")
    private List<SaleItemRequest> items;

    @Schema(description = "Campo cashReceived", example = "ejemplo")
    private Double cashReceived;

    @Schema(description = "Campo change", example = "ejemplo")
    private Double change;

    // ← Campo para email del comprador
    @Schema(description = "Campo customerEmail", example = "ejemplo")
    private String customerEmail;

    @Schema(description = "Campo paymentMethod", example = "ejemplo")
    private String paymentMethod;

    @Schema(description = "Puntos a canjear; cada punto equivale a $1.00 MXN de descuento", example = "20")
    private Long pointsToRedeem;

    @Schema(description = "UUID generado por el cliente para idempotencia offline")
    private String clientSaleId;

    @Schema(description = "Momento real de la venta offline (ISO-8601)")
    private Instant soldAt;

    // Getters y Setters
    public List<SaleItemRequest> getItems() {
        return items;
    }

    public void setItems(List<SaleItemRequest> items) {
        this.items = items;
    }

    public Double getCashReceived() {
        return cashReceived;
    }

    public void setCashReceived(Double cashReceived) {
        this.cashReceived = cashReceived;
    }

    public Double getChange() {
        return change;
    }

    public void setChange(Double change) {
        this.change = change;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getClientSaleId() { return clientSaleId; }
    public void setClientSaleId(String clientSaleId) { this.clientSaleId = clientSaleId; }
    public Instant getSoldAt() { return soldAt; }
    public void setSoldAt(Instant soldAt) { this.soldAt = soldAt; }
    public Long getPointsToRedeem() {
        return pointsToRedeem;
    }

    public void setPointsToRedeem(Long pointsToRedeem) {
        this.pointsToRedeem = pointsToRedeem;
    }
}
