# Banking Service

Simple CLI banking service project skeleton.

Project structure:

banking-service/
├─ src/
│  ├─ presentation/
│  │  └─ BankingApp.java
│  ├─ service/
│  │  ├─ BankService.java
│  │  └─ BankServiceImpl.java
│  ├─ repository/
│  │  ├─ BankRepository.java
│  │  └─ BankRepositoryImpl.java
│  ├─ models/
│  │  ├─ Customer.java
│  │  ├─ Account.java
│  │  └─ Transaction.java
│  ├─ exceptions/
│  │  ├─ InvalidAccountException.java
│  │  ├─ InsufficientFundsException.java
│  │  ├─ NegativeOrZeroAmountException.java
│  │  └─ DuplicateCustomerAccountException.java
│  ├─ util/
│  │  ├─ SampleDataUtil.java
│  │  └─ ValidationUtil.java

├─ tests/
│  ├─ TestCase.java
│  └─ TestRunner.java


Usage:
- Open project in your IDE and implement service logic.
