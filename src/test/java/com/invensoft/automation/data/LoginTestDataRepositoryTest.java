package com.invensoft.automation.data;

import com.invensoft.automation.exceptions.TestDataException;
import com.invensoft.automation.models.LoginTestData;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class LoginTestDataRepositoryTest {

    private static LoginTestData login(String testCaseId) {
        return TestDataRepository.forModule("login", LoginTestData.class).get(testCaseId);
    }

    @Test
    public void validLoginCaseLoads() {
        LoginTestData data = login("TC_LOGIN_001");
        assertEquals(data.browser(), "chrome");
        assertEquals(data.expectedTitle(), "Dashboard");
        assertTrue(data.username().isBlank(), "credentials must not be stored in the JSON");
        assertTrue(data.password().isBlank(), "credentials must not be stored in the JSON");
    }

    @Test
    public void wrongPasswordCaseHasExpectedMessage() {
        LoginTestData data = login("TC_LOGIN_002");
        assertEquals(data.expectedMessage(), "Invalid password. You have 2 attempts remaining.");
    }

    @Test(expectedExceptions = TestDataException.class)
    public void unknownIdFails() {
        login("TC_DOES_NOT_EXIST");
    }
}
