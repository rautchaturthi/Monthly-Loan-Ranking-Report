package com.skillpilot.reporting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads monthly loan rankings from MySQL using a window function. */
public class LoanRankingRepository {
    private static final String RANKING_SQL = """
            WITH member_monthly_totals AS (
                SELECT
                    DATE_FORMAT(l.loan_date, '%Y-%m') AS report_month,
                    m.member_id,
                    m.name AS member_name,
                    COUNT(*) AS total_loans
                FROM `loan` l
                INNER JOIN member m ON m.member_id = l.member_id
                WHERE DATE_FORMAT(l.loan_date, '%Y-%m') = ?
                GROUP BY DATE_FORMAT(l.loan_date, '%Y-%m'),
                         m.member_id, m.name
            ),
            ranked_members AS (
                SELECT
                    report_month,
                    member_id,
                    member_name,
                    total_loans,
                    DENSE_RANK() OVER (
                        PARTITION BY report_month
                        ORDER BY total_loans DESC
                    ) AS member_rank
                FROM member_monthly_totals
            )
            SELECT report_month, member_rank, member_id, member_name, total_loans
            FROM ranked_members
            ORDER BY member_rank ASC, member_name ASC
            """;

    public List<LoanRanking> findRankingsForMonth(String month) throws SQLException {
        List<LoanRanking> rankings = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(RANKING_SQL)) {

            statement.setString(1, month);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rankings.add(new LoanRanking(
                            resultSet.getString("report_month"),
                            resultSet.getInt("member_rank"),
                            resultSet.getInt("member_id"),
                            resultSet.getString("member_name"),
                            resultSet.getLong("total_loans")
                    ));
                }
            }
        }

        return rankings;
    }
}
