package mn.edu.pos.branch.pos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * POS терминалын SQLite-д хадгалагдах борлуулалтын локал мэдээлэл.
 * Branch server унтарсан үед энд хадгалаад, серверт хүрэхэд sync хийнэ.
 */
public class PosLocalSale {

    private UUID id;
    private Integer branchId;
    private Integer posId;
    private Integer paymentTypeId;
    private BigDecimal totalAmount;
    private String itemsJson;        // JSON string хэлбэрээр хадгална
    private LocalDateTime createdAt;
    private boolean synced;
    private int retryCount;

    public PosLocalSale() {}

    public PosLocalSale(UUID id, Integer branchId, Integer posId,
                        Integer paymentTypeId, BigDecimal totalAmount,
                        String itemsJson) {
        this.id = id;
        this.branchId = branchId;
        this.posId = posId;
        this.paymentTypeId = paymentTypeId;
        this.totalAmount = totalAmount;
        this.itemsJson = itemsJson;
        this.createdAt = LocalDateTime.now();
        this.synced = false;
        this.retryCount = 0;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Integer getBranchId() { return branchId; }
    public void setBranchId(Integer branchId) { this.branchId = branchId; }
    public Integer getPosId() { return posId; }
    public void setPosId(Integer posId) { this.posId = posId; }
    public Integer getPaymentTypeId() { return paymentTypeId; }
    public void setPaymentTypeId(Integer paymentTypeId) { this.paymentTypeId = paymentTypeId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getItemsJson() { return itemsJson; }
    public void setItemsJson(String itemsJson) { this.itemsJson = itemsJson; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isSynced() { return synced; }
    public void setSynced(boolean synced) { this.synced = synced; }
    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
}