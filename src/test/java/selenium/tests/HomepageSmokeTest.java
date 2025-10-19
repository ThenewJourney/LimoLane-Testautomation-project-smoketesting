package selenium.tests;

import basetest.BaseTest;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import pages.HomePage;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class HomepageSmokeTest extends BaseTest {

    @Test
    @Order(1)
    public void canOpenHomepage() {
        HomePage home = new HomePage(driver);
        home.open();
        assertTrue(home.titleContainsLimoLane(), "Homepage title should contain 'LimoLane'.");
    }

    @Test
    @Order(2)
    public void headerOrNavIsVisible() {
        HomePage home = new HomePage(driver);
        home.open();
        assertTrue(home.isHeaderOrNavVisible(), "Header or primary navigation should be visible.");
    }

    @Test
    @Order(3)
    public void heroHasBookCta() {
        HomePage home = new HomePage(driver);
        home.open();
        assertTrue(home.isBookCtaPresent(), "A 'Book' call-to-action should be present on the hero.");
    }

    @Test
    @Order(4)
    public void clickingBookRevealsBookingSection() {
        HomePage home = new HomePage(driver);
        home.open();
        assertTrue(home.clickBookCtaAndRevealBooking(),
                "Clicking 'Book' should reveal the booking section (widget/hash/scroll).");
    }

    @Test
    @Order(5)
    public void footerIsVisible() {
        HomePage home = new HomePage(driver);
        home.open();
        assertTrue(home.isFooterVisible(), "Footer/contentinfo should be visible.");
    }
}
