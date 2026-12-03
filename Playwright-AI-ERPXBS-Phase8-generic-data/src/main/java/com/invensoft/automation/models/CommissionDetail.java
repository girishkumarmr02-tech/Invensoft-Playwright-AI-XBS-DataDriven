package com.invensoft.automation.models;

/** One row of a test case's "commissionDetails" list. */
public record CommissionDetail(
        String agentBroker,
        String refNo,
        String type,
        String value,
        String valueUnit) {
}
