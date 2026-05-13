package mn.edu.pos.branch.pos;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class PosSubmitResultTest {

    @Test
    void success_syncedNow_true() {
        UUID id = UUID.randomUUID();
        PosSubmitResult result = PosSubmitResult.success(id, "stored", true);

        assertThat(result.getSaleId()).isEqualTo(id);
        assertThat(result.getStatus()).isEqualTo("stored");
        assertThat(result.isSyncedNow()).isTrue();
        assertThat(result.getErrorMessage()).isNull();
    }

    @Test
    void success_queuedOffline_notSynced() {
        UUID id = UUID.randomUUID();
        PosSubmitResult result = PosSubmitResult.success(id, "queued_offline", false);

        assertThat(result.getSaleId()).isEqualTo(id);
        assertThat(result.getStatus()).isEqualTo("queued_offline");
        assertThat(result.isSyncedNow()).isFalse();
        assertThat(result.getErrorMessage()).isNull();
    }

    @Test
    void success_alreadyStored_status() {
        UUID id = UUID.randomUUID();
        PosSubmitResult result = PosSubmitResult.success(id, "already_stored", true);

        assertThat(result.getStatus()).isEqualTo("already_stored");
        assertThat(result.getSaleId()).isEqualTo(id);
    }

    @Test
    void error_setsStatusAndMessage() {
        PosSubmitResult result = PosSubmitResult.error("JSON serialize алдаа: parse failed");

        assertThat(result.getSaleId()).isNull();
        assertThat(result.getStatus()).isEqualTo("error");
        assertThat(result.isSyncedNow()).isFalse();
        assertThat(result.getErrorMessage()).isEqualTo("JSON serialize алдаа: parse failed");
    }

    @Test
    void error_nullSaleId() {
        PosSubmitResult result = PosSubmitResult.error("some error");
        assertThat(result.getSaleId()).isNull();
    }
}
