package com.invensoft.automation.data;

import com.invensoft.automation.exceptions.TestDataException;
import com.invensoft.automation.models.CommodityContractTestData;
import com.invensoft.automation.models.LoginTestData;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

public class TestDataRepositoryTest {

    @Test
    public void moduleNameDecidesTheFile() {
        assertEquals(TestDataRepository.resourceFor("login"), "testdata/login/loginData.json");
        assertEquals(TestDataRepository.resourceFor("contract"), "testdata/contract/contractData.json");
        assertEquals(TestDataRepository.resourceFor("shippingInstruction"),
                "testdata/shipping-instruction/shippingInstructionData.json");
        assertEquals(TestDataRepository.resourceFor("userManagement"),
                "testdata/user-management/userManagementData.json");
    }

    @Test
    public void invalidModuleNamesAreRejected() {
        expectThrows(TestDataException.class, () -> TestDataRepository.resourceFor("Login"));
        expectThrows(TestDataException.class, () -> TestDataRepository.resourceFor("../secrets"));
        expectThrows(TestDataException.class, () -> TestDataRepository.resourceFor(""));
        expectThrows(TestDataException.class, () -> TestDataRepository.resourceFor(null));
    }

    @Test
    public void twoModulesLoadThroughTheSameGenericCode() {
        TestDataRepository<LoginTestData> logins = TestDataRepository.forModule("login", LoginTestData.class);
        TestDataRepository<SampleModuleData> samples = TestDataRepository.forModule("sampleModule", SampleModuleData.class);
        assertEquals(logins.ids().size(), 2);
        assertEquals(samples.get("TC_SAMPLE_002").referenceNumber(), "REF-1002");
        assertEquals(samples.get("TC_SAMPLE_001").quantity(), 5);
    }

    @Test
    public void ccmTestCaseIsSelectedByIdFromItsModuleDataFile() {
        TestDataRepository<CommodityContractTestData> cases = TestDataRepository
                .forModule("commodityContractManagementFlatPrice", CommodityContractTestData.class);

        CommodityContractTestData data = cases.get("TC_CCM_001");
        assertEquals(data.testCaseId(), "TC_CCM_001");
        assertEquals(data.module("basicDetails").token("pricing"), "FLAT PRICE");
    }

    @Test
    public void missingModuleFileIsReportedByPath() {
        TestDataException error = expectThrows(TestDataException.class,
                () -> TestDataRepository.forModule("contract", LoginTestData.class));
        assertTrue(error.getMessage().contains("testdata/contract/contractData.json"), error.getMessage());
    }

    @Test
    public void unknownIdListsTheAvailableOnes() {
        TestDataRepository<SampleModuleData> samples = TestDataRepository.forModule("sampleModule", SampleModuleData.class);
        TestDataException error = expectThrows(TestDataException.class, () -> samples.get("TC_NOPE_999"));
        assertTrue(error.getMessage().contains("TC_NOPE_999"), error.getMessage());
        assertTrue(error.getMessage().contains("TC_SAMPLE_001"), error.getMessage());
    }

    @Test
    public void invalidFileReportsAllProblemsAtOnce() {
        TestDataException error = expectThrows(TestDataException.class,
                () -> TestDataRepository.load("testdata/invalid/failsValidation.json", LoginTestData.class));
        assertTrue(error.getMessage().contains("TC_BAD_001"), error.getMessage());
        assertTrue(error.getMessage().contains("TC_BAD_002"), error.getMessage());
        assertTrue(error.getMessage().contains("record #3"), error.getMessage());
    }

    @Test
    public void duplicateIdsAreRejected() {
        TestDataException error = expectThrows(TestDataException.class,
                () -> TestDataRepository.load("testdata/invalid/duplicateIds.json", LoginTestData.class));
        assertTrue(error.getMessage().contains("duplicate"), error.getMessage());
        assertTrue(error.getMessage().contains("TC_DUP_001"), error.getMessage());
    }
}
