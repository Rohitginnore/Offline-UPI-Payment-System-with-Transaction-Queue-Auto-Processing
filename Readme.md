# 💸 Offline UPI Payment System

## ⚠️ Disclaimer

This project is created for **learning and demonstration purposes only**.
It is **not connected to any real UPI or banking system**.

However, it implements real-world concepts such as:

* Offline transaction queuing
* Retry mechanisms
* Idempotent processing

---

## 🚀 Overview

This project is an **offline-capable UPI payment system** that allows users to initiate transactions even without an active internet connection.

When the network becomes available again, all pending transactions are **automatically processed**, ensuring a seamless payment experience.

---

## 🎯 Problem Statement

In real-world UPI systems, payments depend heavily on internet connectivity. When the network is unavailable:

* ❌ Payments fail
* ❌ Poor user experience

---

## ✅ Solution

This project introduces an **offline-first payment mechanism**:

* Transactions are queued when offline
* Automatically processed when network is restored
* Complete flow:
  **Send → Pending → Success → Receipt → History**

---

## ⚙️ How It Works

### 📡 Offline Mode

* Internet is OFF
* Transaction is stored in `pending.txt`
* User sees status as **Pending**

---

### 🔄 Online Mode

* Internet is ON
* All pending transactions are processed
* Balance is updated
* Receipt is generated
* History is updated

---

## 🔥 Key Features

### 💰 Send Money

* UPI ID-based transfer
* PIN authentication
* Balance validation

### 📡 Offline Payment System ⭐

* Payments do not fail when offline
* Transactions are stored in a pending queue

### 🔄 Auto Processing Engine

* Processes pending transactions automatically
* Prevents duplicate execution using txnId

### 📜 Transaction History

* Sent / Received classification
* Timestamp, amount, status

### 🧾 Receipt System

* Txn ID, From/To, Amount, Timestamp, Status

### 🔐 Authentication

* Signup & Login with PIN
* Session via localStorage

### 🌐 Internet Simulation

* Custom ON/OFF toggle

---

## 🔒 Security Features

* SHA-256 PIN hashing
* Unique transaction ID
* Duplicate prevention
* Input validation
* Idempotent processing

---

## 🧠 Tech Concepts

* File Handling (Java)
* REST API (Node.js)
* Async JS (fetch)
* Local Storage
* System Design Concepts

---

## 🛠 Tech Stack

| Layer      | Technology            |
| ---------- | --------------------- |
| Frontend   | HTML, CSS, JavaScript |
| Backend    | Node.js (Express)     |
| Core Logic | Java                  |
| Storage    | File System           |

---

## ▶️ Run Locally

```bash
git clone <repo-link>
cd OfflineUPI
node app.js
javac Main.java
java Main
```

Open `index.html`

---


## 📸 Screenshots

- sign-up Page → <img width="1919" height="921" alt="Screenshot 2026-05-05 135555" src="https://github.com/user-attachments/assets/b536a899-1cfc-497c-af32-cb1e4f1c535c" />
- Login Page → <img width="1919" height="919" alt="Screenshot 2026-05-05 135522" src="https://github.com/user-attachments/assets/547f2d84-684f-415a-9d96-18f21236f100" />
- After sign-up → <img width="1919" height="923" alt="Screenshot 2026-05-05 135642" src="https://github.com/user-attachments/assets/6e211562-34e3-4dac-99ad-9cbf759d8b03" />  
- Dashboard → <img width="1919" height="921" alt="Screenshot 2026-05-05 135722" src="https://github.com/user-attachments/assets/9db2752f-9f43-4fdc-bd01-cf7fc4d9d74a" />  
- Send Money → <img width="1919" height="922" alt="Screenshot 2026-05-05 135746" src="https://github.com/user-attachments/assets/4b863217-e4b1-424e-a95c-4fc8165cf561" />
- After send Money Transaction Receipt → <img width="1919" height="917" alt="Screenshot 2026-05-05 135816" src="https://github.com/user-attachments/assets/290e3dd2-19de-4068-a9b3-e26755bdc431" />
- After send Money Dashboard → <img width="1919" height="917" alt="Screenshot 2026-05-05 135842" src="https://github.com/user-attachments/assets/9526abff-2049-4807-bbba-9055bb7e2668" />
- Toggle Internet OFF Dashboard → <img width="1919" height="912" alt="Screenshot 2026-05-05 135946" src="https://github.com/user-attachments/assets/9dd9185a-789f-40c2-8d51-804e97949000" />
- Pending Transaction saved Offline → <img width="1919" height="913" alt="Screenshot 2026-05-05 140018" src="https://github.com/user-attachments/assets/74907390-4ac7-4405-b000-33e9fe2f5bbe" />  
- After Pending Transaction completed transaction Receipt → <img width="1915" height="910" alt="Screenshot 2026-05-05 140104" src="https://github.com/user-attachments/assets/2489f01b-1427-4f5c-8d6e-d1e088b502c9" />  
- All Transactions History → <img width="1919" height="928" alt="Screenshot 2026-05-05 135904" src="https://github.com/user-attachments/assets/dec5d637-be35-4779-92e0-1a7bc66d4db0" />
- <img width="1919" height="848" alt="Screenshot 2026-05-05 135927" src="https://github.com/user-attachments/assets/2eb129d8-0c47-4308-99cc-bbd505c50347" />  

---
## Video Demo: [https://drive.google.com/file/d/1lq3ksukES91-11QxYi2stwaobHyjtraY/view?usp=drive_link]

## ⚠️ Disclaimer (Repeated for clarity)

This is a **simulation project only** and is not integrated with real financial systems.
It is built to demonstrate backend logic, system design, and offline transaction handling concepts.

---
