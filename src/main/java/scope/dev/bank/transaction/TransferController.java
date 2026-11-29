package scope.dev.bank.transaction;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import scope.dev.bank.auth.CurrentUser;
import scope.dev.bank.common.Money;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {
    private final TransferService transferService;



    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse transfer(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody TransferRequest request,
                                        @RequestHeader(value = "Idempotency-Key", required = false) @Size(min = 8, max = 64) String idempotencyKey) {
        return TransactionResponse.from(transferService.transfer(CurrentUser.id(jwt), request.fromAccountNumber(), request.toAccountNumber(), Money.of(request.amount()), idempotencyKey));
    }
}
