# PykeR

PykeR is a Web-Based Personal Finance Application for Everyday Users

## Introduction

Managing personal finances is a daily struggle for many people. Even with steady incomes, it's common to feel uncertain about where money has gone by the end of the month. Rising costs of living, unexpected expenses, and limited visibility into spending habits often lead to financial stress and insecurity.

To address these challenges, this project introduces a simple and user-friendly web-based application designed to help users take control of their finances. The main goal is to offer a clear and real-time overview of income, expenses, and balance all in one place. Users can log transactions, categorize them, and monitor their financial habits over time.


## Project Set Up Instruction

This project is a Java-based personal finance tracker developed with Maven and OpenJDK 17. Please follow the instructions below to run it successfully on your machine.

## Requirements
- Java Development Kit (JDK) version 17.0.12
- Maven (for dependency management)
- An IDE like IntelliJ IDEA (recommended)
## Installation

If you want to run the web-application on your own computer, please follow these steps and create a pull request when you're done:


1. Clone the Repository with HTTPS:

```bash
  git clone https://gitlab.rz.htw-berlin.de/s0592272/Pyker_info3.git
  cd Pyker_info3
```

2. Open in IntelliJ IDEA

- Go to File → Open and select the cloned folder.
- Make sure the SDK is set to OpenJDK 17 (File → Project Structure).
- If you're asked to import the Maven project, click the blue refresh button in the top-right corner of pom.xml to load all dependencies.

3. Run the Application

- Locate the MainApp package inside.
- Go to src -> main -> java -> MainApp -> Main.java
- Right-click → Run MainApp.main().

## Troubleshooting
If SLF4J warnings appear during startup, they can usually be ignored unless logging is critical to your use case.
    
## Access to Database

To be able to use a database in our application, we used a free database server from Render.com that allows us to use it on pgAdmin4. However, it only lasts for a limited period of time. 

To access the database on pgAdmin4, 
- In pgAdmin, right-click Servers -> register -> Server
- Go to the General tab and name it PykeR
- Go to the Connection tab and fill in these informations:
    - Host Name / Address : dpg-d1gk0n7fte5s738oc6h0-a.oregon-postgres.render.com
    - Port : 5432
    - ⁠Maintenance Database: pykerdb_mpcs
    - Username : pykerdb_user
    - Password : m76Sp5pKMVdA0eZKQZqtTGGZIpcYI51h

To see the tables on the server: 
- Go to the Query Tool or Option + Shift + Q
- This will return the lists of all users who are signed up: Select * from public.users
- This will return the lists of all transactions added with the ID of each user: Select * from public.transactions

## Authors

- Ritch Nathan Wijaya (s0594580)
- Thu Thao Anna Dang (0592272)
