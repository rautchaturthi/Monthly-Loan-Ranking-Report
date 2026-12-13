package com.skillpilot.reporting;

/** One ranked member row returned by the monthly ranking query. */
public record LoanRanking(
        String month,
        int rank,
        int memberId,
        String memberName,
        long totalLoans
) { }
