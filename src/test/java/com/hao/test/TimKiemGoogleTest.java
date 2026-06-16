package com.hao.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;

class TimKiemGoogleTest {

    @Test
    @DisabledIfSystemProperty(named = "selenium.enabled", matches = "true")
    void testTimKiemSinhHocE10() throws InterruptedException {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1920,1080");
        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get("https://www.google.com");
            WebElement oTimKiem = driver.findElement(By.name("q"));
            oTimKiem.sendKeys("sinh học E10");
            oTimKiem.sendKeys(Keys.ENTER);

            String tieuDeTrang = driver.getTitle();
            assertTrue(tieuDeTrang.toLowerCase().contains("google"));

        } finally {
            driver.quit();
        }
    }
}