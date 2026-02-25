
package com.selenium.base;

import com.selenium.utility.ExcelUtils;
import com.selenium.utility.ExtentReport;
import com.selenium.utility.Screenshots;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.nio.file.Files;
import java.nio.file.Path;

import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public class BaseTest {
    protected WebDriver driver;
    protected SoftAssert softAssert;
    protected Screenshots shots;
    protected ExcelUtils excel;
    private Properties config = new Properties();
    protected static Logger logger;

    protected SoftAssert softAssert() {
        return softAssert;
    }

    private String prop(String key, String defaultVal) {
        String val = config.getProperty(key);
        return (val == null || val.trim().isEmpty()) ? defaultVal : val.trim();
    }

    @BeforeSuite
    public void startReport() {
        ExtentReport.initReport();
    }

    @AfterSuite
    public void endReport() {
        ExtentReport.flushReport();
    }

    @BeforeClass
    @Parameters("browser")
    public void setup(@Optional("Chrome") String browser) {
        try {
            Files.createDirectories(Path.of("logs/tests"));
        } catch (Exception ignored) {}

        //used to print log information(info/warning/errors)
        logger = LogManager.getLogger(getClass());

        try (InputStream in = BaseTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) throw new RuntimeException("config.properties not found");
            config.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }

        System.out.println("Initializing Browser: " + browser);

        if (browser.equalsIgnoreCase("chrome")) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            driver = new ChromeDriver(options);

        } else if (browser.equalsIgnoreCase("edge")) {
            EdgeOptions options = new EdgeOptions();
            options.addArguments("--start-maximized");
            driver = new EdgeDriver(options);

        } else if (browser.equalsIgnoreCase("firefox")) {
            FirefoxOptions options = new FirefoxOptions();
            driver = new FirefoxDriver(options);
            driver.manage().window().maximize();

        } else {
            throw new IllegalArgumentException("Browser not supported: " + browser);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        shots = new Screenshots(driver);
        //to read data from excel
        excel = new ExcelUtils("TestData.xlsx");
        long waitSeconds = Long.parseLong(prop("explicit.wait.seconds", "10"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));
        String url = prop("url", "https://www.practo.com");
        driver.get(url);
    }

    @BeforeMethod(alwaysRun = true)
    public void initSoftAssert() {
        softAssert = new SoftAssert();
    }

    @AfterMethod(alwaysRun = true)
    public void assertAllAndCleanup() {
        if (softAssert != null) {
            softAssert.assertAll();
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
