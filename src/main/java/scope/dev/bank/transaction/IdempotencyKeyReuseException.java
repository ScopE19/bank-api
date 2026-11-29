package scope.dev.bank.transaction;

import scope.dev.bank.common.DomainException;

public class IdempotencyKeyReuseException extends DomainException {
    public IdempotencyKeyReuseException() {
        super("Idempotency-Key was already used with a different request");
    }
}
