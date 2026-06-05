# Order Book Matching Engine

## Overview

A multi-threaded Order Book Matching Engine implemented in Java.

The system simulates traders submitting BUY and SELL orders concurrently, matches compatible orders, records completed trades, and sends asynchronous trade confirmations.

The project demonstrates practical usage of Java concurrency utilities including ExecutorService, BlockingQueue, and CompletableFuture.

---

## Features

* Concurrent order submission by multiple traders
* Buy/Sell order matching engine
* Trade generation and recording
* Asynchronous trade confirmations
* Thread pool management using ExecutorService
* Demonstration of common concurrency pitfalls

---

## Project Structure

```text
src
├── confirmation
│   └── TradeConfirmer.java
├── engine
│   └── MatchingEngine.java
├── model
│   ├── Order.java
│   └── Trade.java
├── pitfalls
│   └── Pitfalls.java
├── trader
│   ├── NaiveTrader.java
│   └── TraderTask.java
└── Main.java
```

---

## Sample Input

```text
Alice BUY 100 10
Bob SELL 100 10
Charlie BUY 105 5
David SELL 105 5
```

---

## Sample Output

```text
Trader Alice submitted BUY order.

Trader Bob submitted SELL order.

TRADE MATCHED
Buyer  : Alice
Seller : Bob
Price  : 100
Qty    : 10

Trader Charlie submitted BUY order.

Trader David submitted SELL order.

TRADE MATCHED
Buyer  : Charlie
Seller : David
Price  : 105
Qty    : 5

Confirmation sent for trade:
Alice <-> Bob

Confirmation FAILED:
Charlie <-> David
Reason: Simulated network failure

========== FINAL SUMMARY ==========
Orders Processed        : 4
Trades Matched          : 2
Successful Confirmations: 1
Failed Confirmations    : 1
===================================
```

---

## Concurrency Concepts Used

| Class          | Concurrency Topic                                       |
| -------------- | ------------------------------------------------------- |
| Main           | Application coordination and ExecutorService management |
| TraderTask     | Runnable task execution                                 |
| NaiveTrader    | Concurrent trader simulation                            |
| MatchingEngine | Shared resource processing                              |
| TradeConfirmer | CompletableFuture asynchronous processing               |
| Order          | Immutable data object                                   |
| Trade          | Shared result object                                    |
| Pitfalls       | Concurrency and synchronization pitfalls                |

---

## Technologies

* Java 17
* ExecutorService
* CompletableFuture
* Collections Framework
* OOP Principles

---

## How to Run

Compile and run the application:

```bash
javac Main.java
java Main
```

The engine will load orders, process them concurrently, perform matching, send confirmations asynchronously, and print a final execution summary.
