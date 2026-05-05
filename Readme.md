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

- Dashboard → `screenshots/dashboard.png`  
- Send Money → `screenshots/send.png`  
- Pending → `screenshots/pending.png`  
- Receipt → `screenshots/receipt.png`  
- History → `screenshots/history.png`  

---


## ⚠️ Disclaimer (Repeated for clarity)

This is a **simulation project only** and is not integrated with real financial systems.
It is built to demonstrate backend logic, system design, and offline transaction handling concepts.

---
