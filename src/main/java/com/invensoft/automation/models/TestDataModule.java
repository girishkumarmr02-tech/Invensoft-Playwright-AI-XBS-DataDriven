package com.invensoft.automation.models;

import com.invensoft.automation.exceptions.TestDataException;

import java.util.Map;

/** A token namespace backed by one section of a module data record. */
public record TestDataModule(String testCaseId, Map<String, String> values) implements TestData {
    @Override
    public String token(String field) {
        if (!values.containsKey(field)) {
            throw new TestDataException("Unknown field '" + field + "' in CCM test data. Available fields: " + values.keySet());
        }
        return values.get(field);
    }
}
