public class User {
    String name;
    int balance;
    String pin;
   String upiId;
    User(String name, int balance, String pin){
          this.name = name;
          this.balance = balance;
          this.pin = pin;
          this.upiId = name.toLowerCase()+"@upi";
    }

}
