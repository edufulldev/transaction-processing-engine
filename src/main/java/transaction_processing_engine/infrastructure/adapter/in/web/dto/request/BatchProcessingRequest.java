package transaction_processing_engine.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BatchProcessingRequest(

        @NotNull(message = "O limite é obrigatório")
        @Min(value = 1, message = "O limite mínimo é 1")
        @Max(value = 1000, message = "O limite máximo é 1000")
        Integer limit
) {
}
