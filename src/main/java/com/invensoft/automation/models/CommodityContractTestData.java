package com.invensoft.automation.models;

import com.invensoft.automation.exceptions.TestDataException;
import com.invensoft.automation.models.CommissionDetail;
import com.invensoft.automation.models.ProductDetail;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Scenario data for the Commodity Contract Management flat-price workflow. */
public record CommodityContractTestData(
        String testCaseId,
        String description,
        Map<String, String> login,
        Map<String, String> basicDetails,
        Map<String, String> deliveryTerms,
        Map<String, String> validatedeliveryTerms,
        Map<String, Object> documents,
        Map<String, String> remarks,
        Map<String, String> contract,
        Map<String, String> modify,
        List<ProductDetail> productDetails,
        List<CommissionDetail> commissionDetails,
        Map<String, String> commissionDetailsValidation) implements TestData {

    @Override
    public List<String> validate() {
        List<String> problems = new ArrayList<>();
        if (blank(description)) problems.add("description is missing or blank");
        require(basicDetails, problems,
                "class", "pricing", "billingLocation", "shippingLocation", "season",
                "counterparty", "shipper", "exchangeLondonRobusta", "exchangeLondonPriceCurrencyUom",
                "exchangeNewYork", "exchangeNewYorkPriceCurrencyUom", "invoiceCurrency", "taxStructure");
        if (productDetails == null || productDetails.isEmpty()) problems.add("at least one productDetails row is required");
        if (blank(contract == null ? null : contract.get("createdMessage"))) problems.add("contract.createdMessage is required");
        return problems;
    }

    public List<String> documentNames(String key) {
        Object value = documents == null ? null : documents.get(key);
        if (value == null) return List.of();
        if (value instanceof List<?> items) return items.stream().map(String::valueOf).toList();
        throw new TestDataException("documents." + key + " must be a JSON array");
    }

    public TestDataModule module(String name) {
        Map<String, String> values = switch (name) {
            case "login" -> login;
            case "basicDetails", "basicdetails" -> basicDetails;
            case "deliveryTerms" -> deliveryTerms;
            case "validatedeliveryTerms" -> validatedeliveryTerms;
            case "remarks" -> remarks;
            case "contract" -> contract;
            case "modify" -> modify;
            case "commissionDetailsValidation" -> commissionDetailsValidation;
            case "productDetails" -> firstProductValues();
            case "commissionDetails" -> firstCommissionValues();
            case "documents" -> documents == null || documents.get("documentSet") == null
                    ? Map.of() : Map.of("documentSet", String.valueOf(documents.get("documentSet")));
            default -> throw new TestDataException("Unknown CCM data section: " + name);
        };
        return new TestDataModule(testCaseId, values == null ? Map.of() : values);
    }

    private Map<String, String> firstProductValues() {
        if (productDetails == null || productDetails.isEmpty()) return Map.of();
        ProductDetail product = productDetails.get(0);
        Map<String, String> values = new java.util.LinkedHashMap<>();
        values.put("product", product.product());
        values.put("units", product.units());
        values.put("packing", product.packing());
        values.put("qty", product.qty());
        values.put("uom", product.uom());
        values.put("noOfLots", product.noOfLots());
        values.put("differential", product.differential());
        values.put("price", product.price());
        values.put("targetType", product.targetType());
        values.put("targetDateRange", product.targetDateRange());
        values.put("tradeMonth", product.tradeMonth());
        values.put("positionMonth", product.positionMonth());
        values.put("quality", product.quality());
        values.put("certificationPremium", product.certificationPremium());
        values.put("sustainability", product.sustainability() == null ? "" : "configured");
        return values;
    }

    private Map<String, String> firstCommissionValues() {
        if (commissionDetails == null || commissionDetails.isEmpty()) return Map.of();
        CommissionDetail commission = commissionDetails.get(0);
        Map<String, String> values = new java.util.LinkedHashMap<>();
        values.put("agentBroker", commission.agentBroker());
        values.put("refNo", commission.refNo());
        values.put("type", commission.type());
        values.put("value", commission.value());
        values.put("valueUnit", commission.valueUnit());
        return values;
    }

    private static void require(Map<String, String> values, List<String> problems, String... keys) {
        for (String key : keys) {
            if (values == null || blank(values.get(key))) {
                problems.add("basicDetails." + key + " is missing or blank");
            }
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank(); 
    }

}
