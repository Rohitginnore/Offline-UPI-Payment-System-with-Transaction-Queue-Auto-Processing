import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    String from;
    String to;
    int amount;
    String status;
    String txnId;
    LocalDateTime time;
    Transaction(String from, String to, int amount, String status){
                 this.from = from;
                 this.to = to;
                 this.amount = amount;
                 this.status = status;
                 this.txnId = UUID.randomUUID().toString();
//                 this.time = LocalDateTime.now();
    }
}
