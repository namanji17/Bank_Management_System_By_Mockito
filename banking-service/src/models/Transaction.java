package models;
 
import java.util.Date;
import java.util.UUID;
 
public class Transaction {
 
    public enum TransactionType {
        DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT
    }
 
    private final String transactionId;
    private final TransactionType type;
    private final double amount;
    private final Date timestamp;
    private final String sourceAccountId;
    private final String targetAccountId;
    private final double balanceAfter;
 
    public Transaction(TransactionType type, double amount,
                       String sourceAccountId, String targetAccountId,
                       double balanceAfter) {
 
        this.transactionId = UUID.randomUUID().toString();
        this.type = type;
        this.amount = amount;
        this.timestamp = new Date();
        this.sourceAccountId = sourceAccountId;
        this.targetAccountId = targetAccountId;
        this.balanceAfter = balanceAfter;
    }
 
    public String getTransactionId() { return transactionId; }
    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public Date getTimestamp() { return timestamp; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getTargetAccountId() { return targetAccountId; }
    public double getBalanceAfter() { return balanceAfter; }
}