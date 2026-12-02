package edu.unievents.booking;

import edu.unievents.core.*;
import edu.unievents.persistence.*;
import org.junit.jupiter.api.*;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = "classpath:checks.properties")

class BrowserWorkflowCheck {
    @LocalServerPort int port;
    @Autowired AccountRepository accounts;
    @Autowired ActivityRepository activities;
    @Autowired BookingRepository bookings;
    @Autowired PasswordEncoder encoder;
    WebDriver browser;

    @AfterEach
    void closeBrowser() {
        if (browser != null) browser.quit();
    }

    @Test
    void browserRegistersStudentForCourse() {
        Account account = accounts.save(new Account("Browser Student", "browser@unievents.invalid", encoder.encode("12345678"), AccountRole.STUDENT));
        Activity activity = activities.save(new Activity("Browser Java Course", ActivityType.COURSE, "Java basics", LocalDate.now().plusDays(2), LocalTime.NOON, "Lab"));
        System.setProperty("webdriver.chrome.driver", "C:\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1280,900");
        browser = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(browser, Duration.ofSeconds(15));
        browser.get("http://localhost:" + port + "/signin");
        browser.findElement(By.id("email")).sendKeys(account.getEmail());
        browser.findElement(By.id("password")).sendKeys("12345678");
        browser.findElement(By.cssSelector("button[type=submit]")).click();
        wait.until(ExpectedConditions.urlContains("/directory"));
        browser.findElement(By.id("keyword")).sendKeys("Browser Java");
        browser.findElement(By.xpath("//button[normalize-space()='Search']")).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/directory/" + activity.getActivityId() + "']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Register for activity']"))).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("main"), "Your registration was saved."));
        browser.findElement(By.linkText("My registrations")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("main"), "Browser Java Course"));
        assertTrue(bookings.existsByAccount_AccountIdAndActivity_ActivityId(account.getAccountId(), activity.getActivityId()));
    }
}
