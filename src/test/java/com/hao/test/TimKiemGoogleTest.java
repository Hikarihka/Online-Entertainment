package com.hao.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

class TimKiemGoogleTest {

    @Test
    void testTimKiemSinhHocE10() throws InterruptedException {
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();

        try {
            driver.get("https://www.google.com");
            WebElement oTimKiem = driver.findElement(By.name("q"));
            oTimKiem.sendKeys("sinh học E10");
            Thread.sleep(2000);

            oTimKiem.sendKeys(Keys.ENTER);
            Thread.sleep(15000);

            String tieuDeTrang = driver.getTitle();
            assertTrue(tieuDeTrang.contains("sinh học E10"), "LỖI: Tiêu đề trang không chứa từ khóa vừa tìm!");
            Thread.sleep(3000);

        } finally {
            driver.quit();
        }
    }
}