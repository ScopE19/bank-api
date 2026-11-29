package scope.dev.bank.transaction;

public class IdempotencyKeyReuseException extends RuntimeException {
  public IdempotencyKeyReuseException(String message) {
    super(message);
  }
}
