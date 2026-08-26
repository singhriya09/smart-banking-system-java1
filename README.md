# 🏦 Smart Banking & Transaction Management System

A robust, console-based Banking Application built using **Core Java** that demonstrates object-oriented design principles, custom exception handling, Java Collections Framework, and file-based transaction logging.

---

## 🌟 Key Features

* **Account Management:** Open and manage Savings and Current accounts with unique account IDs.
* **Secure Operations:** PIN-protected withdrawals and funds transfers.
* **Overdraft & Minimum Balance Rules:** 
  * Savings Account: Enforces minimum balance requirement (₹1,000) and interest calculation (4.5% p.a.).
  * Current Account: Allows overdraft facilities up to ₹20,000.
* **Direct Funds Transfer:** Secure peer-to-peer balance transfer between registered accounts.
* **Audit Logging:** Automatically writes every transaction with timestamps to `bank_audit_log.txt`.

---

## 🧩 OOPs Concepts Demonstrated

| Concept | Implementation Details |
| :--- | :--- |
| **Abstraction** | Defined business operations via the `IAccountOperations` interface and abstract `Account` base class. |
| **Encapsulation** | Sensitive fields (`pin`, `balance`, `transactionHistory`) are declared private with controlled access methods. |
| **Inheritance** | `SavingsAccount` and `CurrentAccount` extend the base `Account` class. |
| **Polymorphism** | Overridden `withdraw()` and `calculateInterest()` methods tailored to specific account types. |
| **Exception Handling** | Custom exceptions: `InsufficientFundsException` and `InvalidPinException`. |
| **Collections Framework** | `HashMap` for account lookups and `ArrayList` for managing in-memory transaction histories. |
| **File I/O** | `FileWriter` and `PrintWriter` append transactions directly to an audit text file. |

---

## 🚀 Getting Started

### Prerequisites
* Java Development Kit (JDK 8 or higher)

### Run Locally
1. Clone the repository:
   ```bash
   git clone [https://github.com/singhriya09/smart-banking-system-java1.git](https://github.com/singhriya09/smart-banking-system-java1.git)
   cd smart-banking-system-java1
