package mn.edu.pos.branch.dto.response;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
public class ErrorResponse {
    private String error;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime timestamp;
    public ErrorResponse(String error) {
        this.error = error;
        this.timestamp = LocalDateTime.now();
    }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}