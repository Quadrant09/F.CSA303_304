package mn.edu.pos.branch.dto.response;
public class SyncResponse {
    private Integer branchId;
    private Integer savedCount;
    private Integer skippedCount;
    private String status;
    public SyncResponse() {}
    public SyncResponse(Integer branchId, Integer savedCount, Integer skippedCount, String status) {
        this.branchId = branchId; this.savedCount = savedCount;
        this.skippedCount = skippedCount; this.status = status;
    }
    public Integer getBranchId() { return branchId; }
    public void setBranchId(Integer branchId) { this.branchId = branchId; }
    public Integer getSavedCount() { return savedCount; }
    public void setSavedCount(Integer savedCount) { this.savedCount = savedCount; }
    public Integer getSkippedCount() { return skippedCount; }
    public void setSkippedCount(Integer skippedCount) { this.skippedCount = skippedCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}