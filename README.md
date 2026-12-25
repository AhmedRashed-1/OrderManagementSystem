# ShopEase Order Management System

A console-based Java application for managing a small shop's product catalog, customer orders, simulated payments, and order status.

## Requirements
- Java JDK 17 or later
- Command Prompt or Terminal

## Compile and Run
Open a terminal in the project folder and run:

```bash
javac *.java
java Main
```

## Features
- View the fixed product catalog.
- Create orders with automatically generated IDs.
- Add and remove products from pending orders.
- Calculate regular, bulk-discount, and fragile-product prices using inheritance and method overriding.
- Pay using Cash on Delivery, Card, or Wallet.
- Ship, deliver, and cancel orders according to the allowed status transitions.
- Validate user input and display clear error messages.

## Notes
- This project uses Java 17.
- All data is stored in memory and is cleared when the program closes.
- Payments are simulated; no real money is transferred.
- `sample-run.txt` contains a sample session covering all three payment methods, a declined payment, a refund, and input errors.
