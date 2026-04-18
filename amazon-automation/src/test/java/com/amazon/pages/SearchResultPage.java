package com.amazon.pages;

import com.amazon.utils.WaitUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class SearchResultPage {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    private static final By NO_RESULTS_BANNER = By.xpath(
        "//*[self::span or self::div or self::h1 or self::p]" +
        "[contains(text(),'No results for') or contains(text(),'no results for')]" +
        "[not(descendant::div)]"
    );

    private static final By FOUR_STAR_FILTER = By.xpath(
        "//li[contains(@id,'p_72')]//a[contains(.,'4 Stars & Up') " +
        "or contains(@aria-label,'4 Stars & Up')]"
    );

    private static final By PRODUCT_CARDS = By.xpath(
        "//div[@data-component-type='s-search-result']"
    );

    private static final By RATING_INSIDE_CARD = By.xpath(
        ".//span[@class='a-icon-alt']"
    );

    private static final By FIRST_PRODUCT_LINK = By.xpath(
        "(//div[@data-component-type='s-search-result'])[1]" +
        "//a[@class='a-link-normal s-no-outline']"
    );

    private static final By VARIANT_SWATCHES = By.xpath(
        "//li[contains(@id,'swatchElement') and not(contains(@class,'unavailable')) " +
        "and not(contains(@class,'unselected_buttons_disabled'))]" +
        " | //span[contains(@class,'a-button-text') and ancestor::ul[contains(@class,'a-button-list')]]"
    );

    private static final By[] ADD_TO_CART_LOCATORS = {
        By.id("add-to-cart-button"),
        By.xpath("//input[@id='add-to-cart-button']"),
        By.xpath("//*[contains(@class,'add-to-cart') and (self::input or self::button or self::span)]")
    };

    private static final By CART_CONFIRMATION = By.xpath(
        "//*[@id='NATC_SMART_WAGON_CONF_MSG_SUCCESS' " +
        "or @id='huc-v2-order-row-confirm-text' " +
        "or contains(@class,'sw-atc-text') " +
        "or contains(@class,'a-alert-success')]"
    );

    private static final By CART_ICON      = By.id("nav-cart");
    private static final By CART_COUNT     = By.id("nav-cart-count");
    private static final By PROCEED_TO_BUY = By.xpath(
        "//input[@name='proceedToRetailCheckout'] | " +
        "//a[contains(.,'Proceed to Buy') or contains(.,'Proceed to buy')]"
    );

    public SearchResultPage(WebDriver driver, WaitUtils waitUtils) {
        this.driver    = driver;
        this.waitUtils = waitUtils;
    }

    public boolean isNoResultsBannerDisplayed() {
        try {
            waitUtils.waitForVisibility(NO_RESULTS_BANNER);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public SearchResultPage applyFourStarFilter() {
        System.out.println("Applying '4 Stars & Up' filter...");
        WebElement filter = waitUtils.scrollAndWaitForClickability(driver, FOUR_STAR_FILTER);
        filter.click();
        waitUtils.waitForAllVisible(PRODUCT_CARDS);
        System.out.println("Filter applied. Results reloaded.");
        return this;
    }

    public void validateAllRatingsAboveFour() {
        System.out.println("Validating product ratings are >= 4.0...");
        List<WebElement> cards    = waitUtils.waitForAllVisible(PRODUCT_CARDS);
        List<String>     failures = new ArrayList<>();

        for (int i = 0; i < cards.size(); i++) {
            List<WebElement> stars = cards.get(i).findElements(RATING_INSIDE_CARD);
            if (stars.isEmpty()) continue;

            String raw = stars.get(0).getAttribute("innerHTML").trim();
            try {
                double rating = Double.parseDouble(raw.split(" ")[0]);
                if (rating < 4.0)
                    failures.add(String.format("Card %d: %.1f stars", i + 1, rating));
            } catch (NumberFormatException ex) {
            }
        }
        Assert.assertTrue(failures.isEmpty(),
            "Products below 4 stars found:\n" + String.join("\n", failures));
        System.out.println("All visible ratings are >= 4.0. Validation passed.");
    }

    public void openFirstProductInNewTab() {
        System.out.println("Opening first product in new tab...");
        Set<String> before = driver.getWindowHandles();

        WebElement link = waitUtils.waitForClickability(FIRST_PRODUCT_LINK);
        link.sendKeys(Keys.chord(Keys.CONTROL, Keys.RETURN));
        waitUtils.waitForNewTab(before.size());

        for (String h : driver.getWindowHandles()) {
            if (!before.contains(h)) {
                driver.switchTo().window(h);
                break;
            }
        }

        new WebDriverWait(driver, Duration.ofSeconds(20))
            .until(ExpectedConditions.presenceOfElementLocated(By.id("productTitle")));
        System.out.println("Product page opened: " + driver.findElement(By.id("productTitle")).getText().trim());
    }

    public void addToCart() {
        selectFirstVariantIfRequired();

        WebElement btn = findFirstVisibleAddToCartButton();
        if (btn == null) {
            throw new NoSuchElementException(
                "Add to Cart button not found. Product may need manual variant selection."
            );
        }

        jsScroll(btn);
        jsClick(btn);
        System.out.println("Clicked 'Add to Cart'.");

        try {
            waitUtils.waitForVisibility(CART_CONFIRMATION);
        } catch (TimeoutException e) {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.not(
                    ExpectedConditions.textToBe(CART_COUNT, "0")));
        }
        System.out.println("Product added to cart successfully.");
    }

    public void goToCart() {
        System.out.println("Navigating to cart...");
        waitUtils.waitForClickability(CART_ICON).click();
        waitUtils.waitForPresence(By.id("sc-active-cart"));
        System.out.println("Cart page loaded.");
    }

    public void clickProceedToBuy() {
        System.out.println("Clicking 'Proceed to Buy'...");
        WebElement btn = waitUtils.scrollAndWaitForClickability(driver, PROCEED_TO_BUY);
        btn.click();
        System.out.println("'Proceed to Buy' clicked.");
    }

    private void selectFirstVariantIfRequired() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4))
                .until(ExpectedConditions.presenceOfElementLocated(VARIANT_SWATCHES));

            List<WebElement> swatches = driver.findElements(VARIANT_SWATCHES);
            for (WebElement sw : swatches) {
                if (sw.isDisplayed() && sw.isEnabled()) {
                    jsScroll(sw);
                    jsClick(sw);
                    new WebDriverWait(driver, Duration.ofSeconds(3))
                        .until(ExpectedConditions.stalenessOf(sw));
                    break;
                }
            }
        } catch (TimeoutException | StaleElementReferenceException ignored) {
        }
    }

    private WebElement findFirstVisibleAddToCartButton() {
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

        for (By loc : ADD_TO_CART_LOCATORS) {
            try {
                List<WebElement> els = driver.findElements(loc);
                for (WebElement el : els) {
                    if (el.isDisplayed()) return el;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private void jsScroll(WebElement el) {
        ((JavascriptExecutor) driver)
            .executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }
}
