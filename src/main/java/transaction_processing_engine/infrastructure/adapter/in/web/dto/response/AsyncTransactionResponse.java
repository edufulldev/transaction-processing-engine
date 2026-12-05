package transaction_processing_engine.infrastructure.adapter.in.web.dto.response;

import java.util.UUID;

public record AsyncTransactionResponse(

        UUID transactionId,
        String status,
        String message
) {
}
