package com.amazon.pages;

import com.amazon.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage {

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    private static final By SEARCH_BOX    = By.id("twotabsearchtextbox");
    private static final By SEARCH_SUBMIT = By.id("nav-search-submit-button");

    public HomePage(WebDriver driver, WaitUtils waitUtils) {
        this.driver    = driver;
        this.waitUtils = waitUtils;
    }

    public SearchResultPage searchFor(String keyword) {
        waitUtils.waitForClickability(SEARCH_BOX).clear();
        waitUtils.waitForClickability(SEARCH_BOX).sendKeys(keyword);
        waitUtils.waitForClickability(SEARCH_SUBMIT).click();
        return new SearchResultPage(driver, waitUtils);
    }
}
