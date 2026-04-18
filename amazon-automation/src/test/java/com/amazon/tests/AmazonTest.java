package com.amazon.tests;

import com.amazon.base.BaseTest;
import com.amazon.pages.HomePage;
import com.amazon.pages.SearchResultPage;
import com.amazon.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AmazonTest extends BaseTest {

    @Test(description = "Search for laptop, filter by 4 stars, validate ratings, add to cart and proceed to buy")
    public void testSearchFilterAndAddToCart() {
        WaitUtils waitUtils = new WaitUtils(driver, EXPLICIT_WAIT, POLL_INTERVAL);
        HomePage homePage   = new HomePage(driver, waitUtils);

        System.out.println("Step 1: Opened Amazon India.");

        System.out.println("Step 2: Searching for 'laptop'...");
        SearchResultPage resultsPage = homePage.searchFor("laptop");
        System.out.println("Search results loaded.");

        System.out.println("Step 3: " + "Applying 4-star filter...");
        resultsPage.applyFourStarFilter();

        System.out.println("Step 4: Validating ratings...");
        resultsPage.validateAllRatingsAboveFour();

        System.out.println("Step 5: Opening first product...");
        resultsPage.openFirstProductInNewTab();

        System.out.println("Step 6: Adding product to cart...");
        resultsPage.addToCart();

        System.out.println("Step 7: Going to cart...");
        resultsPage.goToCart();

        System.out.println("Step 8: Proceeding to buy...");
        resultsPage.clickProceedToBuy();

        System.out.println("--- Positive test completed successfully. ---");
    }

    @Test(description = "Invalid search should display 'No results for' message")
    public void testInvalidSearchShowsNoResults() {
        WaitUtils waitUtils = new WaitUtils(driver, EXPLICIT_WAIT, POLL_INTERVAL);
        HomePage homePage   = new HomePage(driver, waitUtils);

        String invalidKeyword = "xyzzy99invalid99keyword";
        System.out.println("Searching for invalid keyword: '" + invalidKeyword + "'");
        SearchResultPage resultsPage = homePage.searchFor(invalidKeyword);

        boolean noResultsShown = resultsPage.isNoResultsBannerDisplayed();
        Assert.assertTrue(noResultsShown,
            "Expected 'No results for' banner but it was not displayed.");

        System.out.println("'No results' banner verified successfully.");
        System.out.println("--- Negative test completed successfully. ---");
    }
}

