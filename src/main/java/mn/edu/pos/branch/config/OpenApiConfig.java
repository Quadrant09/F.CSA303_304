package mn.edu.pos.branch.config;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import org.springframework.context.annotation.*;
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
            .title("POS Branch Server API")
            .version("1.0.0")
            .description("RESTful API for POS branch server - CSA303 prj1"));
    }
}