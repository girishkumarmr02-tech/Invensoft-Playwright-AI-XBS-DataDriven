package com.invensoft.automation.models;

public record ProductDetail(
        String product,
        String units,
        String packing,
        String qty,
        String uom,
        String noOfLots,
        String differential,
        String price,
        String targetType,
        String targetDateRange,
        String tradeMonth,
        String positionMonth,
        String quality,
        String certificationPremium,
        SustainabilityDetail sustainability) {
}

