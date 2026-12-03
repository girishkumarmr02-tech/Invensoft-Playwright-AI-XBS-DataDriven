package com.invensoft.automation.models;

import com.invensoft.automation.exceptions.TestDataException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;

/**
 * What every module's test data record implements (login, contract, shippingInstruction ...).
 * The generic JSON reader, repository and ScenarioContext only ever see this interface.
 */
public interface TestData {

    String testCaseId();

    /** Module-specific field rules. Return plain messages; the repository adds the test case ID in front. */
    default List<String> validate() {
        return List.of();
    }

    /**
     * Text for a "@module.field" token. By default this is the record component with that name, so a new
     * module needs no code to be usable in tokens. Override it for aliases or secrets (see LoginTestData).
     */
    default String token(String field) {
        return recordComponentAsText(this, field);
    }

    private static String recordComponentAsText(TestData data, String field) {
        String type = data.getClass().getSimpleName();
        RecordComponent[] components = data.getClass().getRecordComponents();
        if (components == null) {
            throw new TestDataException(type + " is not a record, so it must override token(String)");
        }
        List<String> names = new ArrayList<>();
        for (RecordComponent component : components) {
            names.add(component.getName());
            if (component.getName().equals(field)) {
                try {
                    component.getAccessor().setAccessible(true);
                    Object value = component.getAccessor().invoke(data);
                    return value == null ? "" : String.valueOf(value);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new TestDataException("Cannot read field '" + field + "' of " + type, e);
                }
            }
        }
        throw new TestDataException("Unknown field '" + field + "' for " + type + ". Available fields: " + names);
    }
}
