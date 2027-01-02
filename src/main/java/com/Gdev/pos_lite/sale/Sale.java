package com.Gdev.pos_lite.sale;

import com.Gdev.pos_lite.cash.CashSession;
import com.Gdev.pos_lite.user.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sale", uniqueConstraints = @UniqueConstraint(name = "uk_sale_tenant_client_sale", columnNames = {"tenant_id", "client_sale_id"}))
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant saleDate = Instant.now();

    @Column(name = "tenant_id", length = 120)
    private String tenantId;

    @Column(name = "client_sale_id", length = 36)
    private String clientSaleId;

    @Column(name = "stock_review_required", nullable = false, columnDefinition = "boolean default false")
    private boolean stockReviewRequired;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleDetail> details = new ArrayList<>();

    @Column(nullable = false)
    private Double total;

    @Column(length = 254)
    private String customerEmail;

    @Column(nullable = false, columnDefinition = "bigint default 0")
    private long pointsEarned;

    @Column(nullable = false, columnDefinition = "bigint default 0")
    private long pointsRedeemed;

    @Column(nullable = false, columnDefinition = "float8 default 0.0")
    private double loyaltyDiscount;

    @Column(nullable = true)
    private String //"CASH", "CARD DEBIT". "CARD_CREDIT_MSI", "MERCADO_PAGO//"
    paymentMethod;

    //Only Cash
    private Double cashReceived;

    //Only Cash
    private Double cashChange;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_session_id")
    private CashSession cashSession;

    public CashSession getCashSession() {
        return cashSession;
    }

    public void setCashSession(CashSession cashSession) {
        this.cashSession = cashSession;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public long getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(long pointsEarned) {
        this.pointsEarned = pointsEarned;
    }

    public long getPointsRedeemed() {
        return pointsRedeemed;
    }

    public void setPointsRedeemed(long pointsRedeemed) {
        this.pointsRedeemed = pointsRedeemed;
    }

    public double getLoyaltyDiscount() {
        return loyaltyDiscount;
    }

    public void setLoyaltyDiscount(double loyaltyDiscount) {
        this.loyaltyDiscount = loyaltyDiscount;
    }

    // Getters y Setters
    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Double getCashReceived() {
        return cashReceived;
    }

    public void setCashReceived(Double cashReceived) {
        this.cashReceived = cashReceived;
    }

    public Double getCashChange() {
        return cashChange;
    }

    public void setCashChange(Double cashChange) {
        this.cashChange = cashChange;
    }

    public String getClientSaleId() { return clientSaleId; }
    public void setClientSaleId(String clientSaleId) { this.clientSaleId = clientSaleId; }
    public boolean isStockReviewRequired() { return stockReviewRequired; }
    public void setStockReviewRequired(boolean stockReviewRequired) { this.stockReviewRequired = stockReviewRequired; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(Instant saleDate) {
        this.saleDate = saleDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<SaleDetail> getDetails() {
        return details;
    }

    public void setDetails(List<SaleDetail> details) {
        this.details = details;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}
