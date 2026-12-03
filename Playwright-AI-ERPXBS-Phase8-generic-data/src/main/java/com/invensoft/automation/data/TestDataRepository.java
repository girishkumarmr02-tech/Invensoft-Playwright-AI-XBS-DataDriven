package com.invensoft.automation.data;

import com.invensoft.automation.exceptions.TestDataException;
import com.invensoft.automation.models.TestData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * All the test cases of one module, looked up by test case ID. Works for every module:
 *
 *   TestDataRepository.forModule("login", LoginTestData.class).get("TC_LOGIN_001")
 *
 * The module name decides the file: testdata/{module-in-kebab-case}/{module}Data.json, so
 * login -> testdata/login/loginData.json and shippingInstruction -> testdata/shipping-instruction/shippingInstructionData.json.
 * Each call reads the file again, so no test data is shared between scenarios or threads.
 */
public final class TestDataRepository<T extends TestData> {

    private static final String ROOT_FOLDER = "testdata";
    private static final Pattern MODULE_NAME = Pattern.compile("[a-z][A-Za-z0-9]*");

    private final String source;
    private final Map<String, T> byId;

    private TestDataRepository(String source, Map<String, T> byId) {
        this.source = source;
        this.byId = byId;
    }

    public static <T extends TestData> TestDataRepository<T> forModule(String module, Class<T> type) {
        return load(resourceFor(module), type);
    }

    /** Reads and validates a whole file; every problem in it is reported in one exception. */
    public static <T extends TestData> TestDataRepository<T> load(String resource, Class<T> type) {
        List<T> records = JsonDataReader.readList(resource, type);
        if (records == null || records.isEmpty()) {
            throw new TestDataException("Test data file is empty or is not a JSON array: " + resource);
        }

        List<String> problems = new ArrayList<>();
        Map<String, T> byId = new LinkedHashMap<>();
        int position = 0;
        for (T data : records) {
            position++;
            if (data == null) {
                problems.add("record #" + position + " is null");
                continue;
            }
            String id = data.testCaseId();
            boolean hasId = id != null && !id.isBlank();
            String label = hasId ? id : "record #" + position;
            if (!hasId) {
                problems.add(label + ": testCaseId is missing or blank");
            } else {
                if (id.chars().anyMatch(Character::isWhitespace)) {
                    problems.add(label + ": testCaseId must not contain spaces");
                }
                if (byId.putIfAbsent(id, data) != null) {
                    problems.add(label + ": duplicate test case ID");
                }
            }
            for (String problem : data.validate()) {
                problems.add(label + ": " + problem);
            }
        }
        if (!problems.isEmpty()) {
            throw new TestDataException("Invalid test data in " + resource + ":\n - " + String.join("\n - ", problems));
        }
        return new TestDataRepository<>(resource, Collections.unmodifiableMap(byId));
    }

    public T get(String testCaseId) {
        T data = byId.get(testCaseId);
        if (data == null) {
            throw new TestDataException("Unknown test case ID '" + testCaseId + "' in " + source
                    + ". Available IDs: " + byId.keySet());
        }
        return data;
    }

    public Set<String> ids() {
        return byId.keySet();
    }

    static String resourceFor(String module) {
        if (module == null || !MODULE_NAME.matcher(module).matches()) {
            throw new TestDataException("Invalid module name '" + module
                    + "'. Use camelCase such as login or shippingInstruction");
        }
        String folder = module.replaceAll("([a-z0-9])([A-Z])", "$1-$2").toLowerCase(Locale.ROOT);
        return ROOT_FOLDER + "/" + folder + "/" + module + "Data.json";
    }
}
