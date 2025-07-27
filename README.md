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
  git clone https://gitlab.rz.htw-berlin.de/s0592272/Pyker_Info3.git
  cd Pyker_Info3
```
- When using terminal to clone, please enter your github username.
- Enter the token as the password to clone: sacWt8tBr_1nxUKscT5o

2. Open in IntelliJ IDEA

- Go to File → Open and select the cloned folder.
- After cloning this repository, a prompt may appear asking you to enter a personal access token. Please enter this token: sacWt8tBr_1nxUKscT5o
- Make sure the SDK is set to OpenJDK 17 (File → Project Structure).
- If you're asked to import the Maven project, click the blue refresh button in the top-right corner of pom.xml to load all dependencies.

3. Run the Application

- Locate the MainApp package inside.
- Go to src -> main -> java -> MainApp -> Main.java
- Right-click → Run MainApp.main().
- Go to your local web server (Chrome/Safari) and type http://localhost:4567/signup in the URL and you can start using PykeR.

## Troubleshooting
If SLF4J warnings appear during startup, they can usually be ignored unless logging is critical to your use case.

## Note
The free PostgreSQL database used in this project is hosted on Render and is only guaranteed to remain active until 20 August 2025. After this date, the database instance may be automatically deactivated due to plan limitations and the web application won't run. If this occurs, a new database server must be created and properly reconnected to the application to ensure full functionality.

## Documentation
You can find the full documentation for PykeR in the Git repository.
    
## Access to Database

To connect our application to a database, we used a free PostgreSQL database server provided by Render.com, which is compatible with pgAdmin 4. However, this database is only available for a limited time (1 month). 

To access the database on pgAdmin4, 
- In pgAdmin, right-click Servers -> register -> Server
- Go to the General tab and name it PykeR
- Go to the Connection tab and fill in this information:
    - Host Name / Address : dpg-d1ukv46r433s73esmvc0-a.oregon-postgres.render.com
    - Port : 5432
    - ⁠Maintenance Database: pykerdb_zlo6
    - Username : pykerdb_user
    - Password : 8GWVksaTcQfXQiISQdD73PXU8GoovkHN

To see the tables on the server: 
- Go to the Query Tool or Option + Shift + Q
- This will return the lists of all users who are signed up: Select * from public.users
- This will return the lists of all transactions added with the ID of each user: Select * from public.transactions

## Authors

- Ritch Nathan Wijaya (s0594580)
- Thu Thao Anna Dang (s0592272)
