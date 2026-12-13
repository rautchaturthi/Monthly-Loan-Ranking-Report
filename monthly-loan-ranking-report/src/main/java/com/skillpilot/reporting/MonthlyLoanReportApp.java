package com.skillpilot.reporting;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Command-line entry point for the monthly loan ranking PDF report. */
public class MonthlyLoanReportApp {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: mvn exec:java -Dexec.args=YYYY-MM");
            System.err.println("Example: mvn exec:java -Dexec.args=2026-12");
            System.exit(1);
        }

        final String month;
        try {
            month = YearMonth.parse(args[0]).toString();
        } catch (DateTimeParseException exception) {
            System.err.println("Invalid month. Use YYYY-MM, for example 2026-12.");
            System.exit(1);
            return;
        }

        try {
            LoanRankingRepository repository = new LoanRankingRepository();
            List<LoanRanking> rankings = repository.findRankingsForMonth(month);

            Path pdf = new PdfReportGenerator().generate(month, rankings);

            System.out.println("Monthly loan ranking report generated successfully.");
            System.out.println("Month: " + month);
            System.out.println("Ranked members: " + rankings.size());
            System.out.println("PDF location: " + pdf.toAbsolutePath());
        } catch (SQLException exception) {
            System.err.println("Database error: " + exception.getMessage());
            System.err.println("Check MySQL is running and DB_URL, DB_USERNAME, DB_PASSWORD are correct.");
            System.exit(2);
        } catch (Exception exception) {
            System.err.println("Report generation failed: " + exception.getMessage());
            exception.printStackTrace();
            System.exit(3);
        }
    }
}
