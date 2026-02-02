package banking.exceptions;

public class NegativeOrZeroAmountException extends Exception {
    public NegativeOrZeroAmountException(String msg) { super(msg); }
}
