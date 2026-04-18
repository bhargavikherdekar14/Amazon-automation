package com.amazon.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;

    // Configurable constants
    protected static final String BASE_URL       = "https://www.amazon.in";
    protected static final Duration EXPLICIT_WAIT = Duration.ofSeconds(20);
    protected static final Duration POLL_INTERVAL = Duration.ofMillis(500);

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--lang=en-IN");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get(BASE_URL);

        dismissPopupsIfAny();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void dismissPopupsIfAny() {
        try {
            org.openqa.selenium.Keys escape = org.openqa.selenium.Keys.ESCAPE;
            driver.findElement(org.openqa.selenium.By.tagName("body")).sendKeys(escape);
        } catch (Exception ignored) {
        }
    }
}
