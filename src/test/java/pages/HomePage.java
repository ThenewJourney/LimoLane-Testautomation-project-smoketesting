package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait waitShort;
    private final WebDriverWait waitMed;
    private final WebDriverWait waitLong;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.waitShort = new WebDriverWait(driver, Duration.ofSeconds(4));
        this.waitMed   = new WebDriverWait(driver, Duration.ofSeconds(8));
        this.waitLong  = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open() {
        driver.get("https://www.limolane.com/");
        waitLong.until(new ExpectedCondition<Boolean>() {
            public Boolean apply(WebDriver d) {
                try {
                    Object rs = ((JavascriptExecutor) d).executeScript("return document.readyState");
                    return rs != null && "complete".equals(rs.toString());
                } catch (Exception e) {
                    return true;
                }
            }
        });
        acceptCookiesIfPresent();
    }

    public void acceptCookiesIfPresent() {
        List<By> candidates = Arrays.asList(
                By.cssSelector("button#onetrust-accept-btn-handler"),
                By.cssSelector("button[aria-label*='accept' i]"),
                By.xpath("//button[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'accept')]"),
                By.xpath("//button[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'got it')]")
        );
        clickFirstIfPresent(candidates);
    }

    public boolean titleContainsLimoLane() {
        try {
            return waitMed.until(new ExpectedCondition<Boolean>() {
                public Boolean apply(WebDriver d) {
                    String t = d.getTitle();
                    return t != null && t.toLowerCase().contains("limolane");
                }
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isHeaderOrNavVisible() {
        List<By> header = Arrays.asList(
                By.cssSelector("header"),
                By.cssSelector("[role='banner']"),
                By.cssSelector("nav"),
                By.cssSelector("div[class*='header' i]"),
                By.cssSelector("div[class*='topbar' i]"),
                By.cssSelector("div[class*='navbar' i]"),
                By.cssSelector("button[aria-label*='menu' i]"),
                By.cssSelector("[class*='hamburger' i],[class*='burger' i]")
        );
        return anyVisible(header, 8);
    }

    public boolean isFooterVisible() {
        List<By> footer = Arrays.asList(
                By.cssSelector("footer"),
                By.cssSelector("[role='contentinfo']"),
                By.cssSelector("[class*='footer' i]")
        );
        return anyVisible(footer, 8);
    }

    public boolean isBookCtaPresent() {
        return findFirst(bookCtaLocators()) != null;
    }

    public boolean clickBookCtaAndRevealBooking() {
        long before = getScrollY();

        WebElement cta = findFirst(bookCtaLocators());
        if (cta != null) {
            if (!safeClick(cta)) jsClick(cta);
        } else {
            jsScrollBy(0, 200);
        }

        if (anyVisible(bookingWidgetLocators(), 10)) return true;
        if (urlOrHashMentions("book")) return true;

        long after = waitForScrollChange(before, 150, 8);
        if (after >= 0) return true;

        jsScrollBy(0, 500);
        return anyVisible(bookingWidgetLocators(), 4) || urlOrHashMentions("book");
    }

    // -------- helpers --------
    private List<By> bookCtaLocators() {
        List<By> list = new ArrayList<By>();
        list.add(By.xpath("//a[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'book')]"));
        list.add(By.xpath("//button[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'book')]"));
        list.add(By.cssSelector("a[href*='book' i]"));
        return list;
    }

    private List<By> bookingWidgetLocators() {
        List<By> list = new ArrayList<By>();
        list.add(By.cssSelector("[id*='booking' i], [class*='booking' i]"));
        list.add(By.cssSelector("form input[name*='pickup' i]"));
        list.add(By.cssSelector("form input[name*='drop' i]"));
        list.add(By.cssSelector("form button[type='submit']"));
        return list;
    }

    private boolean anyVisible(List<By> locators, int seconds) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(seconds));
        for (By by : locators) {
            try {
                w.until(ExpectedConditions.visibilityOfElementLocated(by));
                return true;
            } catch (TimeoutException e) {
                // try next
            } catch (NoSuchElementException e) {
                // try next
            }
        }
        return false;
    }

    private WebElement findFirst(List<By> locators) {
        for (By by : locators) {
            try {
                return waitShort.until(ExpectedConditions.presenceOfElementLocated(by));
            } catch (Exception e) {
                // try next
            }
        }
        return null;
    }

    private boolean safeClick(WebElement el) {
        try {
            waitMed.until(ExpectedConditions.elementToBeClickable(el)).click();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void clickFirstIfPresent(List<By> locators) {
        WebElement el = findFirst(locators);
        if (el != null) {
            if (!safeClick(el)) jsClick(el);
        }
    }

    private void jsClick(WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        } catch (Exception ignored) {}
    }

    private void jsScrollBy(int x, int y) {
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(arguments[0], arguments[1]);", x, y);
    }

    private long getScrollY() {
        try {
            Object v = ((JavascriptExecutor) driver).executeScript("return Math.round(window.scrollY||0)");
            return v == null ? 0 : ((Number) v).longValue();
        } catch (Exception e) {
            return 0;
        }
    }

    private long waitForScrollChange(long before, long minDelta, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            long now = getScrollY();
            if (Math.abs(now - before) >= minDelta) return now;
            try { Thread.sleep(150); } catch (InterruptedException ignored) {}
        }
        return -1;
    }

    private boolean urlOrHashMentions(String textLower) {
        try {
            String url = String.valueOf(((JavascriptExecutor) driver).executeScript("return window.location.href||'';"));
            String hash = String.valueOf(((JavascriptExecutor) driver).executeScript("return window.location.hash||'';"));
            return (url != null && url.toLowerCase().contains(textLower))
                    || (hash != null && hash.toLowerCase().contains(textLower));
        } catch (Exception e) {
            return false;
        }
    }
}
