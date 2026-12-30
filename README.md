<a href="https://jahidulsh.github.io/#smartbill"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/desk-dark.webp"><img src="docs/desk-light.webp" alt="A receipt printer with an example bill" width="100%"></picture></a>

# SmartBill

A supermarket billing and stock program for the console, written in Java. It sells products from a stock list, applies customer discounts and saves a receipt for every sale.

Team university project (CSE-342, Advanced Programming Lab, BUBT), 2025.

**Team of 4:** Md. Jahidul Islam Shihab, Md. Al Nasir Uddin Siam, Munim Halder, Yeasir Ibna Hasibur Rahman

## Features

- Loads products from `inventory.txt` and updates the stock after each sale
- Gives regular customers 5% off and premium customers 15% off when the bill is 150 Tk or more
- Prints each receipt and saves it as a text file
- Handles wrong input, low stock and file errors

## Java ideas used

| Idea | Where |
| :-- | :-- |
| Interface | `Discountable` |
| Abstract class | `Customer` |
| Inheritance and overriding | `RegularCustomer`, `PremiumCustomer` |
| Overloading | `Product.calculateCost` |
| File handling | Stock list and receipts |

## Run it on Windows

You need a Java JDK.

```powershell
javac -encoding UTF-8 SuperMarketSystem.java
java SuperMarketSystem
```

The project report is in `docs/`.
