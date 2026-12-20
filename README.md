# BrewCraft POS

A dark-themed Point of Sale (POS) and inventory management desktop application built with **Java, JavaFX, and SQL**. Designed for artisanal cafés, BrewCraft streamlines customer menu browsing, role-based staff/admin workflows, real-time order billing, and multi-ingredient inventory tracking.

![BrewCraft POS Terminal](Screenshots/order.png)

## Features

- **Customer Menu View:** Clean public-facing menu with real-time search, category filters, pricing, and availability status.
- **Role-Based Authentication:** Separate login access for **Admin** (full management) and **Cashier/Staff** (order & billing operations).
- **Order & Billing Terminal:** Add items with quantity controls, calculate subtotals dynamically, choose payment modes (Cash/Card/UPI), and generate invoices.
- **Multi-Ingredient Inventory Linking:** Tracks raw stock levels and automatically ties menu items to ingredient consumption.
- **Menu & Staff Management:** Admin tabs to add/update menu items, toggle availability, and manage user accounts.
- **Invoice Viewer:** Keeps a record of completed orders and generated receipts.

## Screenshots

|              Customer Menu              |          Staff / Admin Login          |
| :-------------------------------------: | :-----------------------------------: |
| ![Customer Menu](Screenshots/guest.png) | ![Login Modal](Screenshots/login.png) |

## Tech Stack

- **Language:** Java
- **UI Framework:** JavaFX (Custom Dark Theme CSS)
- **Database:** SQL (MySQL)
- **Architecture:** MVC-style separation with role-based access control

## Getting Started

### Prerequisites

- JDK 17+
- JavaFX SDK
- MySQL 8.0+
- MySQL Connector/J (JDBC Driver) - add the `.jar` to 'lib/' folder

### Setup Instructions

1. **Clone the repository:**
   ```bash
   git clone https://github.com/333BlackOut/BrewCraft-POS.git
   cd BrewCraft-POS
   ```
2. **Import the database schema:**
   Run `database/brewcraft.sql` in your SQL client to create the tables and load sample menu items.
3. **Configure database credentials:**
   Update the URL, username, and password in `src/dao/DatabaseConnection.java`.
4. **Run the application:**
   Open the project in IntelliJ IDEA / Eclipse / VS Code with **JavaFX SDK** and **MySQL Connector/J** configured, and run your main `MainApp` class.

### Default Demo Credentials

- **Admin:** `admin1` / `admin123`
- **Cashier:** `staff1` / `staff123`

## Architecture

```mermaid
flowchart TB
    subgraph View ["View Layer (FXML & CSS)"]
        CSS["cafe-theme.css"]
        MenuView["MenuBrowseView.fxml"]
        LoginView["LoginView.fxml"]
        PosView["MainPosView.fxml"]

        CSS -.-> MenuView
        CSS -.-> LoginView
        CSS -.-> PosView
    end

    subgraph Controller ["Controller Layer"]
        MenuCtrl["MenuBrowseController"]
        LoginCtrl["LoginController"]
        PosCtrl["MainPosController"]
    end

    subgraph DAO ["Data Access Layer (DAO & JDBC)"]
        MenuDAO["MenuDAO"]
        UserDAO["UserDAO"]
        OrderDAO["OrderDAO"]
        InvDAO["InventoryDAO"]
        DBConn["DatabaseConnection"]

        MenuDAO --> DBConn
        UserDAO --> DBConn
        OrderDAO --> DBConn
        InvDAO --> DBConn
    end

    subgraph DB ["Model & Database Layer"]
        MySQL[("MySQL Database:<br/>brewcraft<br/>(8 Relational Tables)")]
        Models["Models: User, Category,<br/>MenuItem, RecipeIngredient,<br/>Order, OrderItem, Invoice"]
    end

    MenuView --> MenuCtrl
    LoginView --> LoginCtrl
    PosView --> PosCtrl

    MenuCtrl --> MenuDAO
    LoginCtrl --> UserDAO
    PosCtrl --> MenuDAO
    PosCtrl --> UserDAO
    PosCtrl --> OrderDAO
    PosCtrl --> InvDAO

    DBConn --> MySQL
    MenuDAO -.-> Models
    UserDAO -.-> Models
    OrderDAO -.-> Models
    InvDAO -.-> Models
```

## Data Flow (Context Diagram)

```mermaid
flowchart TB
    Customer["Customer / Guest"]
    System(("0.0<br/>BrewCraft POS<br/>System"))
    Cashier["Cashier<br/>(CASHIER)"]
    Admin["Administrator<br/>(ADMIN)"]

    Customer -->|"Browse & search menu items"| System
    System -->|"Menu catalog, prices &<br/>availability"| Customer

    Cashier -->|"Login credentials, cart items,<br/>payment mode & invoice search"| System
    System -->|"Role workspace, checkout status,<br/>invoice & line-item details"| Cashier

    Admin -->|"Login credentials, stock/restock,<br/>menu/recipes & user CRUD"| System
    System -->|"Inventory, menu, recipe & user<br/>updates & confirmations"| Admin
```

## Author

**Siddharth Soni**

- [LinkedIn](https://www.linkedin.com/in/siddharth-soni-471430215/)
- [GitHub](https://github.com/333BlackOut)
