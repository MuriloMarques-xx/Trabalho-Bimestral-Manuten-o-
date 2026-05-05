# 📦 Inventory Management System in Java

A complete inventory management system built in Java using Object-Oriented Programming (OOP). It allows you to register, update, and track product movements, generate reports, and store data persistently in a `.csv` file.

![Java Badge](https://img.shields.io/badge/Made%20with-Java-blue)  
![Status](https://img.shields.io/badge/status-in%20development-orange)

![preview](preview.png)

## 🔍 Features

- Register new products
- Update existing product information
- Record stock entries and exits
- Check products with low stock
- Alert for products near expiration
- Full movement history with timestamp and responsible person
- Calculate total stock value
- Generate reports saved as `.txt`
- Auto-save data on program shutdown

## 🛠️ How to Open the Project

```bash
# Clone the repository
git clone https://github.com/bruno-moura-2804/ControleDeSistemaDeEstoque.git

# Navigate into the project folder
cd ControleDeSistemaDeEstoque

# Compile the code
javac SistemaEstoque.java

# Run the program
java SistemaEstoque
````

## 🧱 Class Structure
Produto (Product): represents each item in the inventory with name, ID, price, quantity, expiration, and minimum stock

Movimentacao (Movement): records entry/exit events with timestamps and responsible users

Estoque (Inventory): manages product list, movements, and report generation

SistemaEstoque: main class with command-line interface

## 📂 Files
SistemaEstoque.java: the main program file

estoque.csv: stores persisted product data between sessions

## 💡 Technologies Used

Java 17+

Object-Oriented Programming

File I/O with BufferedReader and PrintWriter

Java Time API (LocalDate, LocalDateTime)

Data structures (HashMap, ArrayList, Stream API)

## 📌 Usage Example
Register product: enter ID, name, quantity, price, expiration, and minimum stock

Record movement: choose a product and input quantity for entry or exit

Generate report: save the current inventory to a .txt file

View history: see the log of all product movements

## 📌 Notes
The estoque.csv file is auto-created on first run

Data is saved automatically on program exit using a Shutdown Hook

Dates must be entered in the format DD/MM/YYYY
