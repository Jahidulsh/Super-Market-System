# SmartBill — SuperMarket Management System

A console-based Java retail billing and inventory management system developed for **CSE-342 (Advance Programming Lab)** at BUBT.

## Key Features
- **Object-Oriented Design:** Uses abstraction (`Customer`), interfaces (`Discountable`), inheritance (`RegularCustomer`, `PremiumCustomer`), and runtime/compile-time polymorphism.
- **Dynamic Discounts:** Automatically applies 5% (Regular) or 15% (Premium) discounts for purchases of 150 Tk or more.
- **Persistent Inventory:** Loads and updates product stock in real time via `inventory.txt`.
- **Automated Receipts:** Formats itemized receipts in the console and saves them to timestamped `.txt` files.
- **Exception Handling:** Safely handles invalid inputs, negative quantities, stock shortages, and file I/O errors.

## How to Run Locally
1. Ensure **JDK (Java)** is installed.
2. Compile and run:

    javac SuperMarketSystem.java
    java SuperMarketSystem
