
package com.selenium.tests;

import com.selenium.base.BaseTest;
import com.selenium.pages.CorporateWellnessPage;
import com.selenium.pages.DiagnosticPage;
import com.selenium.pages.HomePage;
import com.selenium.pages.HospitalListingPage;
import com.selenium.utility.ExcelUtils;
import com.selenium.utility.ExtentReport;
//import com.selenium.utility.ExcelWriter;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.util.List;

public class PractoTest extends BaseTest {
    private static final Logger logger = LogManager.getLogger(PractoTest.class);

    private final String writableExcelPath = System.getProperty("user.dir") + "/target/test-output/TestData.xlsx";
    private ExcelUtils dataExcel;

    @BeforeClass
    public void setupWritableExcel() throws IOException {
        File targetFile = new File(writableExcelPath);
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("testdata/TestData.xlsx");
             FileOutputStream fos = new FileOutputStream(targetFile)) {
            if (is == null) throw new FileNotFoundException("Classpath resource testdata/TestData.xlsx not found");
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
        }

        dataExcel = new ExcelUtils(targetFile);
    }


    @Test(priority = 1)
    public void testHospitalSearch() throws InterruptedException, IOException {
        ExtentReport.createTest("Hospital Search Test");
        logger.info("Starting testHospitalSearch...");
        try {
            HomePage home = new HomePage(driver);
            shots.takeViewportScreenshot("Home_Page");

            home.searchLocation("Bangalore");
            home.searchService("Hospital");

            HospitalListingPage listing = new HospitalListingPage(driver);
            List<String> hospitals = listing.getHospitalsWithParking(3.5);

            System.out.println("--- Hospitals with Parking (>3.5 Rating) ---");
            for (String h : hospitals) {
                System.out.println(h);
            }

            // Write hospitals to Excel
           // ExcelWriter writer = new ExcelWriter(writableExcelPath);
           // writer.writeHospitalList("(OUTPUT)Hospitals_List", hospitals);

            // ✅ Only one key assertion
            softAssert.assertTrue(hospitals.size() > 0, "At least one hospital should meet the criteria");

            ExtentReport.logPass("Hospital search test passed");
        } catch (Exception e) {
            ExtentReport.logFail("Hospital search test failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 2)
    public void testTopCities() throws IOException {
        ExtentReport.createTest("Top Cities Test");
        logger.info("Starting testTopCities...");
        try {
            driver.navigate().back();
            HomePage home = new HomePage(driver);
            home.clickLabTests();

            DiagnosticPage diag = new DiagnosticPage(driver);
            List<String> cities = diag.getTopCities();

            System.out.println("--- Top Diagnostic Cities ---");
            for (String city : cities) {
                System.out.println(city);
            }

            // ✅ Only one key assertion
            softAssert.assertFalse(cities.isEmpty(), "Cities list should not be empty");

            ExtentReport.logPass("Top cities test passed");
        } catch (Exception e) {
            ExtentReport.logFail("Top cities test failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 3)
    public void testCorporateForm_InvalidData_FromExcel() throws InterruptedException, IOException {
        ExtentReport.createTest("Corporate Wellness Form Test");
        logger.info("Starting testCorporateForm...");
        try {
            HomePage home = new HomePage(driver);
            home.navigateToCorporateWellness();

            CorporateWellnessPage form = new CorporateWellnessPage(driver);
            final String SHEET = "(INPUT)CorporateForm_TestData";

            int totalRows = dataExcel.getRowCount(SHEET);

            boolean enabled = false;
            for (int r = 1; r < totalRows; r++) {
                String uName = safe(dataExcel.getCell(SHEET, r, 1));
                String uOrg = safe(dataExcel.getCell(SHEET, r, 2));
                String uPhone = safe(dataExcel.getCell(SHEET, r, 3));
                String uEmail = safe(dataExcel.getCell(SHEET, r, 4));
                String uOrgSize = safe(dataExcel.getCell(SHEET, r, 5));
                String uInterest = safe(dataExcel.getCell(SHEET, r, 6));

                form.clearForm();
                form.fillForm(uName, uOrg, uPhone, uEmail, uOrgSize, uInterest);

                enabled = form.isSubmitEnabled();
                System.out.printf("Row %d -> Submit Enabled? %s%n", r, enabled);

                shots.takeViewportScreenshot("Corporate_Invalid_Row_" + r);
            }

            // ✅ Only one key assertion
            softAssert.assertFalse(enabled, "Submit should remain disabled for invalid data");

            ExtentReport.logPass("Corporate form test passed");
        } catch (Exception e) {
            ExtentReport.logFail("Corporate form test failed: " + e.getMessage());
            throw e;
        }
    }

    private static String safe(String v) {
        return (v == null) ? "" : v.trim();
    }
}

