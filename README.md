# Internship Repository

Structured repository for internship **practice problems**, **assignments**, **major projects**, and **certification course** exercises.

## Directory Structure

```text
.
├── practice-problems/
│   ├── day1/          # Day 1 placeholder
│   ├── day2/          # Day 2: Java Servlet practice examples (Maven WAR project)
│   ├── day3/          # Day 3: JSP, EL, JSTL, and custom tags (Maven WAR project)
│   ├── day4/          # Day 4: HTML, DOM, AJAX, and jQuery practice examples
│   ├── day5/          # Day 5: JDBC CRUD, CallableStatement, and ResultSetMetaData
│   ├── day6/          # Day 6: JDBC transactions, batching, savepoints, and Student DAO
│   ├── day7/          # Day 7: Java networking (TCP, UDP, URL, InetAddress)
│   └── day8/          # Day 8: HibernatePracticals & SpringDataJPA
├── assignments/
│   ├── day1/          # Day 1: LibraryManagementSystem (Java CLI)
│   ├── day2/          # Day 2: bookStore (Maven WAR project)
│   ├── day3/          # Day 3: MarksCalculator & StudentRegistration (Maven WAR projects)
│   ├── day4/          # Day 4: miniproject.html
│   ├── day5/          # Day 5: StudentDB (JDBC CLI)
│   ├── day6/          # Day 6: BankManagement (JDBC + DAO CLI)
│   ├── day7/          # Day 7: miniproject (TCP group chat server & client)
│   └── day8/          # Day 8: HibernateMiniProject (WAR) & Day8-StudentManagement-StudentHub (Spring Boot)
├── major-projects/
│   └── Rentora/       # Equipment rental web application (Maven WAR)
├── Certification Course/
│   ├── 01_Basic_Syntax_Conditions_Loops/
│   ├── ...
│   └── 13_JDK_and_JRE/
├── .gitignore
└── README.md
```

## Day-by-Day Index

### Practice Problems
- **`practice-problems/day1/`** — Ready for Day 1 practice problem files.
- **`practice-problems/day2/`** — Jakarta Servlet 6.0 Maven WAR project (`ServletProject`) with servlet, filter, listener, JSP, and HTML examples.
- **`practice-problems/day3/`** — JSP, Expression Language, JSTL, and custom tags (`welcome.tag`).
- **`practice-problems/day4/`** — HTML, DOM manipulation, events, AJAX, and jQuery practice pages.
- **`practice-problems/day5/`** — JDBC examples (`JDBCConnection`, `InsertStudent`, `DisplayStudent`, `UpdateStudent`, `DeleteStudent`, `CallableStatementDemo`, `ResultSetMetaDataDemo`).
- **`practice-problems/day6/`** — `TransactionDemo`, `SavepointDemo`, `BatchProcessing`, `ExceptionHandling`, `ExecuteMethods`, `ProductsDataTypes`, `UpdatableResultSet`, and `dao_example/` (`Student`, `StudentDAO`, `Main`).
- **`practice-problems/day7/`** — `InetAddress`, `URL`, `URLConnection`, `Socket, ServerSocket`, `DatagramSocket`, `tcp_num`, and `UDP.square`.
- **`practice-problems/day8/`** — `HibernatePracticals/` and `SpringDataJPA/`.

### Assignments
- **`assignments/day1/`** — `LibraryManagementSystem` (Java CLI application).
- **`assignments/day2/`** — `bookStore` (Maven WAR project with filters, listener, model, and servlets).
- **`assignments/day3/`** — `MarksCalculator` and `StudentRegistration` (Maven WAR projects).
- **`assignments/day4/`** — `miniproject.html`.
- **`assignments/day5/`** — `DBConnection` and `StudentDB` (JDBC CLI).
- **`assignments/day6/`** — `BankManagement` (JDBC + DAO CLI banking application).
- **`assignments/day7/`** — `miniproject/` (`TCPServer` and `TCPClient` multi-client group chat).
- **`assignments/day8/`** — `HibernateMiniProject` (Maven WAR) and `Day8-StudentManagement-StudentHub` (Spring Boot + Data JPA + MySQL).

### Major Projects & Coursework
- **`major-projects/Rentora/Rentora/`** — Equipment rental Maven WAR application.
- **`Certification Course/`** — Modules `01`–`13` containing lecture screenshots, Java programs, judge submissions, and notes.

## Environment Setup

JDBC examples in `day5` and `day6` read the database password from `DB_PASSWORD`:

```powershell
$env:DB_PASSWORD = "your_mysql_password"
```
