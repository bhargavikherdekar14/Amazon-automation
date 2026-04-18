package com.amazon.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.NoSuchElementException;

public class WaitUtils {

    private final WebDriverWait wait;
    private final FluentWait<WebDriver> fluentWait;

    public WaitUtils(WebDriver driver, Duration timeout, Duration pollInterval) {
        this.wait = new WebDriverWait(driver, timeout);
        this.fluentWait = new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(pollInterval)
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
    }

    public WebElement waitForVisibility(By locator) {
        return fluentWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickability(By locator) {
        return fluentWait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public List<WebElement> waitForAllVisible(By locator) {
        return fluentWait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public boolean waitForTitleContains(String title) {
        return wait.until(ExpectedConditions.titleContains(title));
    }

    public boolean waitForNewTab(int currentHandleCount) {
        return wait.until(driver ->
                driver.getWindowHandles().size() > currentHandleCount);
    }

    public boolean waitForTextPresent(By locator, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public WebElement waitForPresence(By locator) {
        return fluentWait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public WebElement scrollAndWaitForClickability(WebDriver driver, By locator) {
        WebElement element = waitForPresence(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        return waitForClickability(locator);
    }
}
