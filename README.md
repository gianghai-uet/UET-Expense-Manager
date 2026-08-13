# UET Expense Manager – Phần Mềm Quản Lý Chi Tiêu Cá Nhân

Ứng dụng quản lý tài chính cá nhân trên desktop, xây dựng bằng **Java & JavaFX**, áp dụng chuẩn mực lập trình hướng đối tượng (OOP) và các mẫu thiết kế (Design Patterns) trong suốt vòng đời phát triển.


## Mục lục

1. [Tính năng chính](#1-tính-năng-chính)
2. [Kiến trúc hệ thống](#2-kiến-trúc-hệ-thống)
3. [Design Patterns đã áp dụng](#3-design-patterns-đã-áp-dụng)
4. [Công nghệ sử dụng](#4-công-nghệ-sử-dụng)
5. [Cấu trúc thư mục](#5-cấu-trúc-thư-mục)
6. [Hướng dẫn cài đặt và chạy](#6-hướng-dẫn-cài-đặt-và-chạy)
7. [Ảnh chụp màn hình](#7-ảnh-chụp-màn-hình)
8. [Sơ đồ UML / Class Diagram](#8-sơ-đồ-uml--class-diagram)
9. [Kiểm thử (Testing)](#9-kiểm-thử-testing)
10. [Nhóm phát triển](#10-nhóm-phát-triển)
11. [License](#11-license)

---

## 1. Tính năng chính

### 1.1. Xác thực và Bảo mật
- Đăng ký / Đăng nhập nhiều người dùng (multi-user), mỗi người có dữ liệu giao dịch riêng biệt.
- Mật khẩu được băm (hash) bằng SHA-256 kèm salt ngẫu nhiên cho từng tài khoản — không lưu mật khẩu dạng thô.
- Mã hóa dữ liệu AES trước khi ghi xuống file lưu trữ, chỉ giải mã được khi đăng nhập đúng.

### 1.2. Quản lý Giao dịch
- Ghi nhận giao dịch Thu (Income) và Chi (Expense), mỗi loại có thuộc tính đặc thù riêng (nguồn thu / phương thức thanh toán).
- Hỗ trợ đa tiền tệ (currency) trên mỗi giao dịch.
- Giao dịch định kỳ (Recurring Expense) với chu kỳ Ngày/Tuần/Tháng/Năm, tự tính ngày đến hạn tiếp theo.
- Nhắc hóa đơn sắp đến hạn / quá hạn dựa trên danh sách giao dịch định kỳ.

### 1.3. Quản lý Ví (Wallet)
- Hỗ trợ nhiều loại ví: Ví tiền mặt (Cash) và Tài khoản ngân hàng (Bank Account).
- Nạp / Rút tiền có kiểm tra số dư, chặn giao dịch vượt quá số dư hiện có.

### 1.4. Mục tiêu Tiết kiệm (Saving Goals)
- Tạo mục tiêu tiết kiệm với số tiền mục tiêu và hạn chót.
- Trích tiền trực tiếp từ Ví vào Mục tiêu, tự động cập nhật phần trăm hoàn thành.
- Cảnh báo mục tiêu quá hạn khi chưa đạt đủ số tiền.

### 1.5. Quản lý Ngân sách (Budget)
- Thiết lập hạn mức chi tiêu theo từng danh mục, theo chu kỳ (tháng/tuần/năm).
- Tự động tính tổng đã chi và cảnh báo khi vượt ngân sách.

### 1.6. Quản lý Danh mục (Category)
- Tạo danh mục Thu/Chi tùy chỉnh, có sẵn danh mục mặc định (Lương, Ăn uống, Đi lại, Giải trí...).

### 1.7. Dashboard và Báo cáo
- Tổng quan Thu / Chi / Số dư theo thời gian thực.
- Biểu đồ cột (Bar Chart) biến động Thu–Chi theo tháng.
- Biểu đồ tròn (Pie Chart) cơ cấu chi tiêu theo danh mục.
- Xuất báo cáo ra file CSV/Excel (chuẩn UTF-8 BOM, hiển thị đúng tiếng Việt trên Excel).

### 1.8. Lưu trữ dữ liệu linh hoạt
- Hỗ trợ lưu trữ dưới nhiều định dạng: CSV, JSON, và CSV mã hóa (Secure CSV).
- Tự động lưu dữ liệu ngầm (background thread) khi đóng ứng dụng.

---

## 2. Kiến trúc hệ thống

Dự án được tổ chức theo mô hình phân lớp kiểu MVC (Model – View – Controller), tách biệt rõ dữ liệu, giao diện và logic nghiệp vụ:

```
┌─────────────────────────────────────────────────────────┐
│                        VIEW LAYER                        │
│   FXML (giao diện) + Controller (xử lý sự kiện người dùng)│
└───────────────────────────┬────────────────────────────┘
                             │
┌───────────────────────────▼────────────────────────────┐
│                      SERVICE LAYER                       │
│  ExpenseManager (điều phối trung tâm) · AuthService       │
│  EncryptionService · BillReminderService · ExchangeRate   │
└───────────────────────────┬────────────────────────────┘
                             │
┌───────────────────────────▼────────────────────────────┐
│                       MODEL LAYER                         │
│   Transaction (Income/Expense) · Wallet (Cash/Bank)        │
│   Budget · Category · SavingGoal · User · RecurringExpense │
└───────────────────────────┬────────────────────────────┘
                             │
┌───────────────────────────▼────────────────────────────┐
│                      STORAGE LAYER                         │
│    Storage (interface) → CsvStorage / JsonStorage /        │
│                           SecureCsvStorage                 │
└─────────────────────────────────────────────────────────┘
```

### 2.1. Cây kế thừa cốt lõi (OOP)

```
Transaction (abstract)
 ├── Income
 └── Expense
      └── RecurringExpense

Wallet (abstract)
 ├── CashWallet
 └── BankAccount

Storage (interface)
 ├── CsvStorage
 ├── JsonStorage
 └── SecureCsvStorage
```

---

## 3. Design Patterns đã áp dụng

| STT | Pattern | Vị trí áp dụng | Lý do sử dụng |
|---|---|---|---|
| 3.1 | Singleton | `ExpenseManager` | Đảm bảo trong suốt vòng đời ứng dụng chỉ có duy nhất một bộ điều phối dữ liệu (transactions, wallets, budgets, categories, saving goals), tránh tình trạng nhiều nơi giữ các bản dữ liệu khác nhau gây mất đồng bộ. |
| 3.2 | Factory Method | Khởi tạo `Transaction` (Income/Expense) và `Wallet` (Cash/Bank) | Gom logic khởi tạo đối tượng con của lớp trừu tượng vào một nơi duy nhất, tránh rải rác các khối if-else khởi tạo đối tượng ở nhiều Controller khác nhau, dễ mở rộng khi thêm loại giao dịch/ví mới. |
| 3.3 | Strategy | `Storage` (interface) → `CsvStorage` / `JsonStorage` / `SecureCsvStorage` | Cho phép thay đổi định dạng/thuật toán lưu trữ dữ liệu linh hoạt tại runtime mà không cần sửa code ở nơi gọi — mỗi định dạng lưu trữ là một "chiến lược" (strategy) độc lập, cùng tuân theo một interface chung. |

---

## 4. Công nghệ sử dụng

| STT | Thành phần | Công nghệ |
|---|---|---|
| 4.1 | Ngôn ngữ | Java |
| 4.2 | Giao diện | JavaFX (FXML + CSS tùy chỉnh) |
| 4.3 | Build tool | Apache Maven |
| 4.4 | Serialize/Deserialize JSON | Gson |
| 4.5 | Mã hóa dữ liệu | Java Cryptography (AES, SHA-256) |
| 4.6 | Kiểm thử | JUnit 5 |
| 4.7 | Quản lý phiên bản | Git & GitHub |

---

## 5. Cấu trúc thư mục

```
UET-Expense-Manager/
├── src/
│   ├── main/
│   │   ├── java/com/expensemanager/
│   │   │   ├── controller/     # Xử lý sự kiện UI (Dashboard, Login, Transaction, Wallet, Budget, Category, SavingGoal...)
│   │   │   ├── enums/          # TransactionType, Period
│   │   │   ├── model/          # Transaction, Wallet, Budget, Category, SavingGoal, User, RecurringExpense...
│   │   │   ├── service/        # ExpenseManager, AuthService, EncryptionService, BillReminderService, ExchangeRateService
│   │   │   ├── storage/        # Storage, CsvStorage, JsonStorage, SecureCsvStorage, TransactionAdapter
│   │   │   └── view/           # Launcher, MainApp (điểm khởi chạy JavaFX)
│   │   └── resources/
│   │       ├── css/            # style.css – giao diện tùy chỉnh
│   │       └── fxml/           # LoginView, MainLayout, DashboardView, TransactionView, WalletView, BudgetView, CategoryView, SavingGoalView
│   └── test/                   # Unit test (JUnit 5) cho Model, Controller, Service
├── data/                       # Dữ liệu người dùng (users.json, {username}_transactions.csv) — tự sinh khi chạy
├── pom.xml                     # Cấu hình Maven & dependencies
└── README.md
```

---

## 6. Hướng dẫn cài đặt và chạy

### 6.1. Yêu cầu môi trường
- JDK 21 trở lên
- Apache Maven (hoặc dùng Maven Wrapper nếu có sẵn)
- IDE khuyến nghị: IntelliJ IDEA

### 6.2. Các bước thực hiện

1. Clone project về máy
   ```bash
   git clone https://github.com/gianghai-uet/UET-Expense-Manager.git
   cd UET-Expense-Manager
   ```

2. Mở project bằng IntelliJ IDEA
   - `File → Open` → chọn thư mục vừa clone.
   - Đợi IntelliJ tự động tải dependencies từ `pom.xml` (Maven).

3. Chạy ứng dụng
   - Chạy file `Launcher.java` (không chạy trực tiếp `MainApp.java` để tránh lỗi thiếu JavaFX runtime module).
   - Hoặc dùng Maven:
     ```bash
     mvn clean javafx:run
     ```

4. Sử dụng lần đầu
   - Màn hình đăng nhập hiện ra đầu tiên → chọn Đăng ký để tạo tài khoản mới.
   - Đăng nhập lại bằng tài khoản vừa tạo để vào Dashboard chính.

### 6.3. Chạy kiểm thử (Unit Test)

```bash
mvn test
```

---

## 7. Ảnh chụp màn hình

> Chèn ảnh chụp màn hình thực tế của ứng dụng vào các mục bên dưới trước khi nộp bài. Lưu ảnh vào thư mục `docs/screenshots/` trong repo rồi cập nhật lại đường dẫn.

### 7.1. Màn hình Đăng nhập

![Màn hình đăng nhập](docs/screenshots/login.png)

### 7.2. Dashboard – Tổng quan
![Dashboard tổng quan](docs/screenshots/dashboard.png)

### 7.3. Form thêm giao dịch
![Form thêm giao dịch](docs/screenshots/add-transactions.png)

### 7.4. Biểu đồ thống kê (Thu/Chi theo tháng, Cơ cấu chi tiêu)
![Biểu đồ thống kê](docs/screenshots/chart.png)

---

## 8. Sơ đồ UML / Class Diagram

8.1 : Model & Enum 
```mermaid
classDiagram
    direction TB

    %% ENUMS
    class TransactionType {
        <<enumeration>>
        INCOME
        EXPENSE
    }
    class Period {
        <<enumeration>>
        DAILY
        WEEKLY
        MONTHLY
        YEARLY
    }

    %% WALLET HIERARCHY
    class Wallet {
        <<abstract>>
        -String name
        -double balance
        +deposit(double)*
        +withdraw(double)*
    }
    class CashWallet {
        +deposit(amount)
        +withdraw(amount)
    }
    class BankAccount {
        +deposit(amount)
        +withdraw(amount)
    }

    %% TRANSACTION HIERARCHY
    class Transaction {
        <<abstract>>
        -String id
        -double amount
        -LocalDate date
        -String category
        -String wallet
        +getType()* TransactionType
        +getSignedAmount()* double
    }
    class Income {
        -String source
        +getType() TransactionType
    }
    class Expense {
        -String paymentMethod
        +getType() TransactionType
        +isBudgetExceeded()
    }
    class RecurringExpense {
        -Period period
        +nextDueDate() LocalDate
    }

    %% OTHER MODELS
    class Category {
        -String name
        -TransactionType type
    }
    class Budget {
        -String category
        -double limit
        -String period
        +isExceeded(spent) boolean
    }
    class SavingGoal {
        -String name
        -double targetAmount
        -double currentAmount
        +addAmount(amount)
        +getProgressPercentage()
    }
    class User {
        -String username
        -String passwordHash
        -String salt
    }

    %% RELATIONSHIPS
    Wallet <|-- CashWallet
    Wallet <|-- BankAccount
    Transaction <|-- Income
    Transaction <|-- Expense
    Expense <|-- RecurringExpense
    Category --> TransactionType
    Budget --> Period
    RecurringExpense --> Period
```

8.2 : Services & Storage 
```mermaid
classDiagram
    direction TB

    %% STORAGE LAYER
    class Storage {
        <<interface>>
        +save(transactions, path)
        +load(path) List
    }
    class CsvStorage {
        +save(transactions, path)
        +load(path) List
    }
    class JsonStorage {
        +save(transactions, path)
        +load(path) List
    }
    class SecureCsvStorage {
        -String password
        +save(transactions, path)
        +load(path) List
    }

    %% SERVICE LAYER
    class ExpenseManager {
        <<Singleton>>
        -ExpenseManager instance$
        +getInstance()$ ExpenseManager
        +addTransaction(transaction)
        +addWallet(wallet)
        +addBudget(budget)
        +addSavingGoal(goal)
        +transferToSavingGoal(...)
        +getStatisticsByCategory()
    }

    class AuthService {
        -String USERS_FILE
        +register(username, password)
        +login(username, password)
    }

    class BillReminderService {
        +getUpcomingReminders(expenses, maxDays)
    }

    class EncryptionService {
        +encryptToFile(...)
        +decryptFromFile(...)
    }

    class ExchangeRateService {
        +convertToVND(amount, currency)$
    }

    %% RELATIONSHIPS
    Storage <|.. CsvStorage
    Storage <|.. JsonStorage
    Storage <|.. SecureCsvStorage
    SecureCsvStorage --> EncryptionService : dùng mã hóa AES
```
---

## 9. Kiểm thử (Testing)

Dự án có bộ Unit Test viết bằng JUnit 5, bao phủ các thành phần cốt lõi:

| STT | Test class | Nội dung kiểm tra |
|---|---|---|
| 9.1 | `WalletTest` | Nạp/rút tiền, chặn rút vượt số dư (Cash & Bank). |
| 9.2 | `BudgetTest` | Logic phát hiện vượt ngân sách. |
| 9.3 | `ExpenseManagerTest` | Singleton, tính tổng Thu/Chi. |
| 9.4 | `BillReminderAndEdgeCaseTest` | Tính ngày đến hạn, xử lý năm nhuận, danh sách rỗng/null. |
| 9.5 | `ModelTest`, `ControllerTest` | Các thành phần Model/Controller khác. |

---

## 10. Nhóm phát triển

| STT | Thành viên      | Vai trò                                                                                                                                                              |
|-----|-----------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1   | Giàng A Hải     | Leader của nhóm, xây dựng GUI, tối ưu hoá đa luồng, đóng gói sản phẩm                                                                                                |
| 2   | Dương Văn Tuyên | Xây dựng cây kế thừa gốc, tổ chức dữ liệu và thuật toán, tối ưu hoá và bảo mật                                                                                       |
| 3   | Trần Ngọc  Minh | Cài đặt Storage interface và các lớp Csvstorage, JsonStorage, tối ưu hoá lưu trữ danh sách giao dịch và danh mục trong bộ nhớ, tích hợp API tỷ giá hối đoái ngoại tệ | 
| 4   | Trần Quốc Tuấn  | Xây dựng lớp điều phối, logic validation, canảnh báo ngân hàng & nhắc nhở hoá đơn, Unit Test                                                                          | 

## 11. License

Dự án phục vụ mục đích học tập.
