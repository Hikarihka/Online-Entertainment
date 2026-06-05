package com.hao.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;


class GoogleSearchTest {

    @Test
    void testMoTrangGoogle() throws InterruptedException {
        // 1. Chuẩn bị (Arrange): Ra lệnh cho Selenium khởi tạo một trình duyệt Chrome
        WebDriver driver = new ChromeDriver();

        try {
            // Phóng to toàn màn hình cho dễ nhìn
            driver.manage().window().maximize();

            // 2. Thực thi (Act): Bảo trình duyệt truy cập vào Google
            System.out.println("Đang mở trang Google...");
            driver.get("https://www.google.com");

            // Dừng code lại 3 giây để bạn kịp nhìn thấy bằng mắt thật (Thực tế đi làm ít dùng cái này, nhưng học thì nên để)
            Thread.sleep(3000);

            // 3. Kiểm tra (Assert): Lấy tiêu đề của cái Tab trình duyệt và so sánh
            String tieuDeTrang = driver.getTitle();
            System.out.println("Tiêu đề trang web hiện tại là: " + tieuDeTrang);

            assertEquals("Google", tieuDeTrang);

        } finally {
            // Cuối cùng: Nhớ phải đóng trình duyệt, nếu không máy bạn sẽ mở hàng chục cái Chrome chạy ngầm
            System.out.println("Test xong, tiến hành đóng trình duyệt!");
            driver.quit();
        }
    }
}