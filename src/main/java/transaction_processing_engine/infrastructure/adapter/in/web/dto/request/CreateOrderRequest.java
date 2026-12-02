package transaction_processing_engine.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateOrderRequest(

        @NotBlank(message = "O identificador externo é obrigatório")
        @Size(max = 100, message = "O identificador externo deve possuir até 100 caracteres")
        String externalId,

        @NotNull(message = "O valor do pedido é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor mínimo do pedido é 0,01")
        @Digits(integer = 17, fraction = 2, message = "O valor do pedido possui formato inválido")
        BigDecimal amount
) {
}
