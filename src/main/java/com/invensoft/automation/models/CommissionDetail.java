package com.invensoft.automation.models;

/** One row of a test case's "commissionDetails" list. */
public record CommissionDetail(
        String agentBroker,
        String refNo,
        String type,
        String value,
        String valueUnit) {}
// add to your test case class: List<CommissionDetail> commissionDetails