import java.io.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
      static Map<String,User> users = new HashMap<>();
      static List<Transaction> pendingTransaction = new ArrayList<>();
      static List<Transaction> allTransactions = new ArrayList<>();
      static boolean internet = false;
      static String currentUser = null;
    public static void main(String[] args) {
        loadPending();
        loadUsers();
        loadTransactions();
        loadInternetStatus();


        if (args.length > 0) {
            String action = args[0];

            if (action.equals("login")) {
                String upiId = args[1].toLowerCase().trim();
                String pin = args[2];

                if (login(upiId, pin)) {
                    System.out.println("SUCCESS");
                } else {
                    System.out.println("FAIL");
                }
                return;
            }

            if (action.equals("signup")) {
                String name = args[1].toLowerCase().trim();
                int balance = Integer.parseInt(args[2]);
                String pin = args[3];
                if (signup(name, balance, pin)) {
                    System.out.println("SUCCESS");
                } else {
                    System.out.println("FAIL");
                }
                return;
            }
            if(action.equals("balance")){
                  String upiId = args[1];
                  User u = users.get(upiId);

                  if(u == null){
                      System.out.println("0");
                  }else{
                      System.out.println(u.balance);
                  }
                  return;
            }
            if(action.equals("send")){
                  String from = args[1];
                  String to = args[2];
                  int amount = Integer.parseInt(args[3]);
                  String pin = args[4];
                // Main method ke andar jahan action.equals("send") hai:
                sendMoney(from,to,amount,pin);
                return;
            }
            if(action.equals("status")){
                System.out.print(internet ? "ON" : "OFF");
                return;
            }
            if(action.equals("toggle")){
                internet = !internet;
//                int processed = 0;
           saveInternetStatus();
                // optional: pending process
                if(internet){
//                    loadPending();
                List<Transaction> done  = processPending();
                   StringBuilder sb = new StringBuilder();
                    sb.append("{\"status\":\"ON\",\"transactions\":[");

                    for(int i = 0; i<done.size(); i++){
                        Transaction t = done.get(i);

                        sb.append("{")
                                .append("\"type\":\"PENDING_PROCESSED\",")
                                .append("\"txnId\":\"").append(t.txnId).append("\",")
                                .append("\"from\":\"").append(t.from).append("\",")
                                .append("\"to\":\"").append(t.to).append("\",")
                                .append("\"amount\":").append(t.amount).append(",")
                                .append("\"time\":\"").append(t.time).append("\",")
                                .append("\"status\":\"").append(t.status).append("\"")
                                .append("}");

                        if(i < done.size()-1){
                            sb.append(",");
                        }
                    }

                    sb.append("]}");

                    System.out.println(sb.toString());
                }else {
                    System.out.println("{\"status\":\"OFF\",\"transactions\":[]}");
                }

//                System.out.print((internet ? "ON" : "OFF") + ":" + processed);
                return;
            }

            if (action.equals("history")){
                String upiId = args[1];
                 StringBuilder sb = new StringBuilder();
                 sb.append("{\"transactions\":[");
                  int count = 0;

                  for(Transaction t: allTransactions){
                      if(t.from.equals(upiId) || t.to.equals(upiId)){
                          if(count > 0){
                              sb.append(",");
                          }
                          sb.append("{")
                                  .append("\"txnId\":\"")
                                  .append(t.txnId != null ? t.txnId : "NA")
                                  .append("\",")
                                  .append("\"from\":\"").append(t.from).append("\",")
                                  .append("\"to\":\"").append(t.to).append("\",")
                                  .append("\"amount\":").append(t.amount).append(",")
                                  .append("\"time\":\"")
                                  .append(t.time != null ? t.time : "N/A")
                                  .append("\",")
                                  .append("\"status\":\"").append(t.status).append("\"")
                                  .append("}");

                          count++;
                      }
                  }
                sb.append("]}");

                System.out.println(sb.toString());
                return;
            }
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        Scanner sc = new Scanner(System.in);

        while (true){
            System.out.println("\n1. sendMoney");
            System.out.println("2. Check-Balance");
            System.out.println("3. Toggle Internet");
            System.out.println("4. Exit");
            System.out.println("5. show all transaction History");
            System.out.println("6. Create new Account");
            System.out.println("7. Delete All Previous Transaction History!");
            System.out.println("8. Login");
            System.out.println("9. Logout");
//            System.out.println();
             int choice = sc.nextInt();
             sc.nextLine();

            if (choice == 1) {
                if(currentUser == null){
                    System.out.println("❌ Please login first");
                    continue;
                }
                System.out.println("To: (TO UPI ID)");
                String To = sc.nextLine().toLowerCase().trim();

                if( To.isEmpty()){
                    System.out.println("❌ Input cannot be empty");
                    continue;
                }

                if(!To.contains("@upi")){
                    System.out.println("❌ Invalid UPI ID");
                    continue;
                }

                System.out.println("Amount: ");
                int amount = sc.nextInt();
                sc.nextLine();

                System.out.println("Pin: ");
                String pin = sc.nextLine().trim();

                sendMoney(currentUser,To, amount, pin);
            }else if(choice == 2) {
                if(currentUser == null){
                    System.out.println("❌ Please login first");
                    continue;
                }

                User u = users.get(currentUser);
                int attempt = 3;

                while (attempt > 0) {
                    System.out.print("Enter your MPIN: ");
                    String pin = sc.nextLine();
                  if (u.pin.equals(hashPin(pin))) {
                        System.out.println("💰 Account Balance: ₹" + u.balance);
                                break;
                    } else {
                        attempt--;
                        System.out.println("❌ Wrong PIN. Attempt left:- " + attempt);
                    }
                }
                  if(attempt == 0){
                      System.out.println("🔒 Too many failed attempts!");
                  }
            }else if (choice == 3) {
                  internet = !internet;
                System.out.println("Internet is now:- "+internet);
                if(internet){
                    processPending();
                }
            } else if (choice == 5) {
                if(currentUser == null){
                    System.out.println("❌ Please login first");
                    continue;
                }
                   if(allTransactions.isEmpty()){
                       System.out.println("No Transactions History yet!");
                   }else{
                       for(Transaction t: allTransactions){
                           System.out.println("from: "+t.from+" -> "+" to: "+t.to+ " amount: "+t.amount+" ["+t.status+"]"+" payment-Time: "+t.time.format(formatter));
                       }
                   }
            } else if (choice == 6) {
                System.out.print("Enter Your Name : ");
                 String name = sc.nextLine().toLowerCase().trim();
                   if(name.isEmpty()|| !name.matches("[a-zA-Z][a-zA-Z0-9]*")){
                       System.out.println("❌ Name must start with letter and contain only letters/numbers");
                       continue;
                   }

                   String upiId = name.toLowerCase()+"@upi";
                   if(users.containsKey(upiId)){
                       System.out.println("⚠️ User already exists!");
                       continue;
                   }
                System.out.print("Enter Balance : ");
                    if(!sc.hasNextInt()){
                        System.out.println("❌ Enter valid Balance");
                            sc.nextLine();
                            continue;
                     }
                 int balance = sc.nextInt();
                 sc.nextLine();
                if(balance <= 0){
                    System.out.println("❌ Invalid balance");
                    continue;
                }
                if(balance > 10000000){
                    System.out.println("❌ Balance too large");
                    continue;
                }
                System.out.print("Set Your MPIN :");
                  String pin = sc.nextLine();
                    String hashedPin = hashPin(pin);
                  User userObj = new User(name,balance,hashedPin);
               users.put(userObj.upiId, userObj);
                System.out.println("✅ Your UPI account registered successfully!");
                System.out.println("UPI ID: " +userObj.upiId);
                System.out.println("You can now send and receive money.");

            } else if (choice == 7) {
                    File f1 = new File("Transactions.txt");
                    File f2 = new File("users.txt");
                    if(f1.exists()){
                        f1.delete();
                    }
                    if(f2.exists()){
                        f2.delete();
                    }
                    allTransactions.clear();
                    users.clear();
                System.out.println("✅ All users & transactions deleted!");
            } else if (choice == 8) {

                System.out.println("Enter upi ID");
                  String upiId =  sc.nextLine().toLowerCase().trim();

                System.out.println("Enter pin");
                  String pin = sc.nextLine();

                  if(login(upiId, pin)){
                      currentUser = upiId;
                       System.out.println("✅ Login Successful!");
                System.out.println("👤 Logged in as: " + currentUser);
                  }else{
                      System.out.println("❌ Invalid UPI ID or PIN");
                  }
            } else if (choice == 9) {
                   currentUser = null;
                System.out.println("👋 Logged out successfully");
            } else {
                saveUsers();
                saveTransactions();
                System.out.println("✅ Data saved permanent!");
                break;
            }
        }
    }

      public static String hashPin(String pin){
           try{
               MessageDigest md = MessageDigest.getInstance("SHA-256");
              byte []hash = md.digest(pin.getBytes());

              StringBuilder hex = new StringBuilder();
                for(byte b: hash){
                    hex.append(String.format("%02x",b));
                }

                return hex.toString();
           }catch(Exception e){
               return null;
           }
      }
       public static boolean signup(String name, int balance, String pin){

             name = name.toLowerCase().trim();
           if(name.isEmpty()|| !name.matches("[a-zA-Z][a-zA-Z0-9]*")){
               return false;
           }

           String upiId = name.toLowerCase()+"@upi";
           if(users.containsKey(upiId)){
               return false;
           }

           if(balance<=0){
               return false;
           }

           if(balance > 10000000){
               return false;
           }
           String hashedPin = hashPin(pin);
           User userObj = new User(name,balance,hashedPin);
           users.put(userObj.upiId, userObj);
           saveUsers();
           return true;
       }

        public static boolean login(String upiId, String pin){
                User u = users.get(upiId);
                if(u == null){
                    return false;
                }

                return u.pin.equals(hashPin(pin));
        }


    public static boolean sendMoney(String from, String to, int amount, String pin){
        loadInternetStatus();
//        System.err.println("Internet status: " + internet);
        User sender = users.get(from);
        User receiver = users.get(to);

        if(sender == null || receiver == null){
            return false;
        }

        if(amount <= 0){
            return false;
        }

        if(!sender.pin.equals(hashPin(pin))){
            return false;
        }

        if(!internet){
            loadPending();
            Transaction t = new Transaction(from,to,amount,"PENDING");
            pendingTransaction.add(t);
            t.time = LocalDateTime.now();
            savePending();
            System.out.println(
                    "{ \"status\":\"PENDING\", " +
                            "\"txnId\":\"" + t.txnId + "\"," +
                            "\"from\":\"" + t.from + "\"," +
                            "\"to\":\"" + t.to + "\"," +
                            "\"amount\":" + t.amount + "," +
                            "\"time\":\"" + t.time + "\" }"
            );

            return true;
        }

        if(sender.balance >= amount){
            sender.balance -= amount;
            receiver.balance += amount;

            Transaction t = new Transaction(from, to, amount, "SUCCESS");
            t.time = LocalDateTime.now();
//            System.out.print("SUCCESS");
            allTransactions.add(t);
//            System.err.println("sender: "+ sender.balance);
//            System.err.println("receiver: "+ receiver.balance);
            saveUsers();
            saveTransactions();
            System.out.println(
                    "{ \"status\":\"SUCCESS\", " +
                            "\"txnId\":\"" + t.txnId + "\"," +
                            "\"from\":\"" + t.from + "\"," +
                            "\"to\":\"" + t.to + "\"," +
                            "\"amount\":" + t.amount + "," +
                            "\"time\":\"" + t.time + "\" }"
            );
            return true;
        }
        System.out.println("{\"status\":\"FAIL\"}");
        return false;
    }










//    public static boolean sendMoney(String to, int amount, String pin){
//                  if(currentUser == null){
//                      System.out.println("❌ Please login first");
//                      return;
//                  }
//         String from = currentUser;
//           User sender = users.get(from);
//           User receiver = users.get(to);
//
//             if(sender == null || receiver == null){
//                 System.out.println("User is Not Found");
//             }
//
//        if(amount<=0){
//            System.out.println("Invalid Amount");
//            return false;
//        }
//            if(!sender.pin.equals(hashPin(pin))){
//                System.out.println("Wrong PIN");
//
//             }
//            if(!internet){
//                pendingTransaction.add(new Transaction(from,to,amount,"PENDING"));
//                System.out.println("SAVED offline");
//
//            }
//
//            if(sender.balance >= amount){
//                sender.balance = sender.balance - amount;
//                receiver.balance = receiver.balance + amount;
//                System.out.println("Success");
//                Transaction t = new Transaction(from, to, amount, "SUCCESS");
//                allTransactions.add(t);
//                printReceipt(t);
//            }
//            else{
//                System.out.println("Insufficient balance");
//            }
;
//    }










    public static void printReceipt(Transaction t){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.err.println("\n-----------------RECEIPT-------------------------");
        System.err.println("txnID: "+t.txnId);
        System.err.println("From: "+ t.from);
        System.err.println("To: "+t.to);
        System.err.println("Amount: ₹"+t.amount);
        System.err.println("Status: "+t.status);
        System.err.println("Time: "+t.time.format(formatter));
        System.err.println("--------------------------------------------------\n");
    }


    public static List<Transaction> processPending(){
        ArrayList<Transaction> processList = new ArrayList<>();

          int count = 0;

           for(Transaction t : pendingTransaction){
               User sender = users.get(t.from);
               User receiver = users.get(t.to);

               if(sender.balance >= t.amount){
                   sender.balance = sender.balance - t.amount;
                   receiver.balance = receiver.balance + t.amount;
                   t.status = "SUCCESS";
                   allTransactions.add(t);
                   printReceipt(t);
//                   System.err.println("Processed : "+ t.from +" -> "+ t.to);
//                   System.err.println("Sender "+sender.upiId+" Account balance After money is send:- "+sender.balance);
//                   System.err.println("Receiver "+receiver.upiId+" Account balance After money receive:- "+receiver.balance);
                    processList.add(t);
                   count++;
               }
           }
           pendingTransaction.clear();
           savePending();
           saveUsers();
           saveTransactions();
           return processList;
    }

           ///  save Users;
    public static void saveUsers(){
          try {
              BufferedWriter bw = new BufferedWriter( new FileWriter("users.txt"));

                  for(User u : users.values()){
                      bw.write(u.name +","+u.balance+","+u.pin+","+u.upiId);
                      bw.newLine();
                  }
                  bw.close();

          }catch (Exception e){
              System.out.println("Error Saving on Users");
          }
    }

            ///  load Users;
    public static void loadUsers(){
        try{
            File file = new File("users.txt");
            if (!file.exists()) return;
         BufferedReader br = new BufferedReader(new FileReader(file));
         String line;
         while ((line = br.readLine())!= null){
             String parts[] = line.split(",");
             String name = parts[0];
             int balance = Integer.parseInt(parts[1]);
             String pin = parts[2];
             String upiId = parts[3];

               User userObj = new User(name,balance,pin);
               userObj.upiId = upiId;
             users.put(userObj.upiId,userObj);
         }
         br.close();
    } catch (Exception e) {
             System.out.println("Error loading Users");
         }
    }

           ///  save Transactions
    public static void saveTransactions(){
        try {
            BufferedWriter bw = new BufferedWriter( new FileWriter("Transactions.txt"));

            for(Transaction t : allTransactions){
                bw.write( t.txnId + "," +t.from +","+t.to+","+t.amount+","+t.status + "," +
                        t.time);
                bw.newLine();
            }
            bw.close();

        }catch (Exception e){
            System.out.println("Error Saving Transactions");
        }
    }

    ///  loading Transactions;
    public static void loadTransactions(){
        try{
            File file = new File("Transactions.txt");
            if (!file.exists()) return;
        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;
            while ((line = br.readLine())!= null) {
                String parts[] = line.split(",");

                Transaction t;

                if (parts.length == 4) {
                    // 🔥 old data
                    String from = parts[0];
                    String to = parts[1];
                    int amount = Integer.parseInt(parts[2]);
                    String status = parts[3];

                    t = new Transaction(from, to, amount, status);
                    t.txnId = UUID.randomUUID().toString();
                    t.time = null; // fallback
                } else {
                    // 🔥 new data
                    String txnId = parts[0];
                    String from = parts[1];
                    String to = parts[2];
                    int amount = Integer.parseInt(parts[3]);
                    String status = parts[4];

                    t = new Transaction(from, to, amount, status);
                    t.txnId = txnId;

                    if (parts.length > 5) {
                        t.time = LocalDateTime.parse(parts[5]);
                    }
                }

                allTransactions.add(t);
            }
            br.close();
        } catch (Exception e) {
            System.out.println("Error loading Transactions");
        }
    }

    public static void saveInternetStatus(){
         try{
             BufferedWriter bw = new BufferedWriter(new FileWriter("internet.txt"));
              bw.write(internet?"ON":"OFF");
              bw.close();
         } catch (Exception e) {
             System.out.println("error saving internet");
         }
    }

    public static void loadInternetStatus(){
          try{
              File file = new File("internet.txt");
              if(!file.exists()){
                  return;
              }
              BufferedReader br = new BufferedReader(new FileReader(file));
                 String status = br.readLine();
                 internet = status.equals("ON");
                 br.close();
          } catch (Exception e){
              System.out.println("Error loading internet");
          }

    }

    public static void savePending(){
          try{
              BufferedWriter bw = new BufferedWriter(new FileWriter("pending.txt"));
              for(Transaction t: pendingTransaction){
                  bw.write(
                          t.txnId + "," +
                                  t.from + "," +
                                  t.to + "," +
                                  t.amount + "," +
                                  t.status + "," +
                                  t.time
                  );
                  bw.newLine();
              }
              bw.close();
          } catch (Exception e) {
              System.out.println("Error save pending");
          }
    }
    public static void loadPending(){
        try{
            File file = new File("pending.txt");
            if(!file.exists())return;
            pendingTransaction.clear();
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine())!= null){
                String parts[] = line.split(",");
                String txnId = parts[0];
                String from = parts[1];
                String to = parts[2];
                int amount = Integer.parseInt(parts[3]);
                String status = parts[4];

                Transaction t = new Transaction(from, to, amount, status);

                t.txnId = txnId;

                if(parts.length > 5){
                    t.time = LocalDateTime.parse(parts[5]);
                }
                pendingTransaction.add(t);
            }
            br.close();
        }catch (Exception e){
            System.out.println("Error load pending");
        }
    }

}