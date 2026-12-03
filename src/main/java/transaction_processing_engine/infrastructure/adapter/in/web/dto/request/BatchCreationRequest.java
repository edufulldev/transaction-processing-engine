package transaction_processing_engine.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BatchCreationRequest(

        @NotNull(message = "A quantidade é obrigatória")
        @Min(value = 1, message = "A quantidade mínima é 1")
        @Max(value = 1000, message = "A quantidade máxima é 1000")
        Integer quantity
) {
}
