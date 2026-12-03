package com.invensoft.automation.models;

public record SustainabilityDetail(
        String certification, String certificationPremium,
        String regulation, String regulationPremium,
        String valueAddition, String valueAdditionPremium) {}

// in ProductDetail: add the field
