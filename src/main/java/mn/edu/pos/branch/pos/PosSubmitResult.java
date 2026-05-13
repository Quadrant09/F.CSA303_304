package mn.edu.pos.branch.pos;

import java.util.UUID;

/** POS борлуулалт илгээсний үр дүн */
public class PosSubmitResult {
    private UUID saleId;
    private String status;       // stored / already_stored / queued_offline / error
    private boolean syncedNow;   // тэр дороо sync хийгдсэн үү
    private String errorMessage;

    private PosSubmitResult() {}

    public static PosSubmitResult success(UUID id, String status, boolean syncedNow) {
        PosSubmitResult r = new PosSubmitResult();
        r.saleId = id; r.status = status; r.syncedNow = syncedNow;
        return r;
    }

    public static PosSubmitResult error(String msg) {
        PosSubmitResult r = new PosSubmitResult();
        r.status = "error"; r.errorMessage = msg;
        return r;
    }

    public UUID getSaleId() { return saleId; }
    public String getStatus() { return status; }
    public boolean isSyncedNow() { return syncedNow; }
    public String getErrorMessage() { return errorMessage; }
}