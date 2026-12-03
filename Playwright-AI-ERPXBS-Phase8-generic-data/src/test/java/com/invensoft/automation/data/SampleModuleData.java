package com.invensoft.automation.data;

import com.invensoft.automation.models.TestData;

/** A second module, used only by tests, to prove the generic reader, repository and tokens need no module code. */
public record SampleModuleData(String testCaseId, String referenceNumber, int quantity) implements TestData {
}
