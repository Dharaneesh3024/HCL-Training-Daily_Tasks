package studentquality;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name must be at most 100 characters")
        String name,

        @NotNull(message = "marks is required")
        @Min(value = 0, message = "marks cannot be negative")
        @Max(value = 100, message = "marks cannot be more than 100")
        Integer marks) {
}
