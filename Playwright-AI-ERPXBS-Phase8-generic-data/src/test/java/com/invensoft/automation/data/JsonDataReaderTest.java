package com.invensoft.automation.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.invensoft.automation.exceptions.TestDataException;
import com.invensoft.automation.models.LoginTestData;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

public class JsonDataReaderTest {

    private static TestDataException readFails(String resource) {
        return expectThrows(TestDataException.class, () -> JsonDataReader.readList(resource, LoginTestData.class));
    }

    @Test
    public void readListWorksForAnyModuleType() {
        assertEquals(JsonDataReader.readList("testdata/login/loginData.json", LoginTestData.class).size(), 2);
        List<SampleModuleData> samples =
                JsonDataReader.readList("testdata/sample-module/sampleModuleData.json", SampleModuleData.class);
        assertEquals(samples.size(), 2);
        assertEquals(samples.get(0).referenceNumber(), "REF-1001");
        assertEquals(samples.get(1).quantity(), 12);
    }

    @Test
    public void readWithTypeReferenceGivesTheSameResult() {
        List<LoginTestData> viaTypeReference =
                JsonDataReader.read("testdata/login/loginData.json", new TypeReference<List<LoginTestData>>() { });
        assertEquals(viaTypeReference, JsonDataReader.readList("testdata/login/loginData.json", LoginTestData.class));
    }

    @Test
    public void missingFileIsReportedByName() {
        TestDataException error = readFails("testdata/invalid/does-not-exist.json");
        assertTrue(error.getMessage().contains("not found"), error.getMessage());
        assertTrue(error.getMessage().contains("does-not-exist.json"), error.getMessage());
    }

    @Test
    public void malformedJsonReportsFileAndPosition() {
        TestDataException error = readFails("testdata/invalid/malformed.json");
        assertTrue(error.getMessage().contains("malformed.json"), error.getMessage());
        assertTrue(error.getMessage().contains("line"), error.getMessage());
    }

    @Test
    public void unknownFieldIsRejectedByName() {
        TestDataException error = readFails("testdata/invalid/unknownField.json");
        assertTrue(error.getMessage().contains("typo"), error.getMessage());
    }

    @Test
    public void invalidEnumValueIsRejected() {
        TestDataException error = readFails("testdata/invalid/badResult.json");
        assertTrue(error.getMessage().contains("MAYBE"), error.getMessage());
    }

    @Test
    public void aSingleObjectWhereAnArrayIsExpectedIsRejected() {
        readFails("testdata/invalid/notAnArray.json");
    }
}
