# Monthly Loan Ranking PDF Report

A Java 17 + Maven application that retrieves monthly member loan totals from MySQL, ranks members with a SQL window function, and exports the results to a PDF file.

## Features

- JDBC connection to MySQL.
- Monthly loan aggregation using `COUNT(*)`.
- SQL `DENSE_RANK() OVER (PARTITION BY ... ORDER BY ...)` window function.
- PDF generation using Apache PDFBox.
- Tabular PDF output with a reporting-month heading.
- Creates the `reports/` directory automatically.
- Month selection through a command-line argument (`YYYY-MM`).
- Database credentials supplied through environment variables.

## Requirements

- JDK 17 or later
- Maven 3.8+
- MySQL 8.0+ (required for CTEs and window functions)

## Database setup

1. Start MySQL.
2. Open MySQL Workbench or the MySQL command line.
3. Run `database/schema.sql`.

The included schema expects:
- `member(member_id, name)`
- `loan(loan_id, member_id, loan_date)`

If your existing database uses different table or column names, update the SQL in `LoanRankingRepository.java` to match your schema. The ranking query is based on the number of loans per member for the selected month.

## Configure the database

Set these environment variables before running the program:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | empty |

Windows PowerShell example:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"
```

Do not commit real database passwords to GitHub.

## Build and run

From the project root:

```bash
mvn clean package
mvn exec:java -Dexec.args="2026-12"
```

Replace `2026-12` with the month you want to report, in `YYYY-MM` format.

The generated file will be:

```text
reports/monthly-loan-rankings-2026-12.pdf
```

## How ranking works

The SQL first calculates each member's loan count for the selected month. It then applies:

```sql
DENSE_RANK() OVER (
    PARTITION BY report_month
    ORDER BY total_loans DESC
)
```

Members with the same number of loans receive the same rank. The next distinct total receives the next consecutive rank.

## Project structure

```text
monthly-loan-ranking-report/
├── database/
│   └── schema.sql
├── reports/
│   └── .gitkeep
├── src/
│   └── main/
│       └── java/
│           └── com/skillpilot/reporting/
│               ├── Database.java
│               ├── LoanRanking.java
│               ├── LoanRankingRepository.java
│               ├── MonthlyLoanReportApp.java
│               └── PdfReportGenerator.java
├── .gitignore
├── pom.xml
└── README.md
```

## Notes

- The report includes members who have at least one loan in the selected month.
- If there are no matching records, the PDF is still generated and displays a no-records message.
- The SQL uses MySQL 8.0+ syntax.
