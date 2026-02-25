package com.selenium.utility;


import org.openqa.selenium.*;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Screenshots {
    private final WebDriver driver;

    public Screenshots(WebDriver driver) {
        this.driver = driver;
    }

    public void takeViewportScreenshot(String nameHint) throws IOException {
        DateTimeFormatter ts = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        try {
            String root = System.getProperty("user.dir");
            Path dir = Path.of(root, "screenshots");
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }


            String base = (nameHint == null) ? "screenshot" : nameHint.replaceAll("[^a-zA-Z0-9._-]", "_");
            String filename = base + "_" + LocalDateTime.now().format(ts) + ".png";

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = dir.resolve(filename).toFile();
            FileHandler.copy(src, dest);

        } catch (Exception e) {
            System.out.println("Failed to capture screenshot!!");
            throw e;
        }
    }
}

