package com.automationexercises.utils.actions;

import com.automationexercises.utils.WaitManager;
import com.automationexercises.utils.logs.LogsManager;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BrowserActions {
    private final WebDriver driver;
    private WaitManager waitManager;
    public BrowserActions(WebDriver driver) {
        this.driver = driver;
        this.waitManager = new WaitManager(driver);
    }
    /**
     * Maximize window
     */
    public void maximizeWindow() {
        driver.manage().window().maximize();
    }
    // get current web page's URL
    public String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        LogsManager.info("Current URL: " + url);
        return url;
    }

    // Navigate to a specific URL
    public void navigateTo(String url) {
        driver.get(url);
        LogsManager.info("Navigated to URL: " + url);
    }

    // Refresh the current page
    public void refreshPage() {
        driver.navigate().refresh();
    }

    // close the current window
    public void closeCurrentWindow() {
        driver.close();
    }

    // open a new window
    public void openNewWindow() {
        driver.switchTo().newWindow(WindowType.WINDOW);
    }

    // Close extension tab if it exists
    public void closeExtensionTab() {

        String mainWindowHandle = driver.getWindowHandle();

        for (String windowHandle : driver.getWindowHandles()) {

            if (!windowHandle.equals(mainWindowHandle)) {
                driver.switchTo().window(windowHandle);
                driver.close();
                LogsManager.info("Extra tab closed");
            }
        }

        driver.switchTo().window(mainWindowHandle);
    }

    /**
     * Dismisses the blocking ad close control used by the application site, if one is visible.
     * The site may render the ad directly in the page or inside an iframe.
     */
    public boolean dismissAdOverlayIfPresent() {
        By closeControl = By.xpath("//*[@id='dismiss-button' or normalize-space()='Close' or normalize-space()='Close Ad' " +
                "or translate(normalize-space(@aria-label),'CLOSE','close')='close ad' " +
                "or translate(normalize-space(@title),'CLOSE','close')='close ad' " +
                "or translate(normalize-space(@aria-label),'CLOSE','close')='close' " +
                "or translate(normalize-space(@title),'CLOSE','close')='close' " +
                "or normalize-space()='×' or normalize-space()='✕' or contains(@class,'close')]");

        driver.switchTo().defaultContent();
        if (clickAdCloseControl(closeControl)) {
            return true;
        }

        for (WebElement frame : driver.findElements(By.cssSelector("iframe"))) {
            try {
                driver.switchTo().defaultContent();
                driver.switchTo().frame(frame);
                if (clickAdCloseControl(closeControl)) {
                    driver.switchTo().defaultContent();
                    return true;
                }
            } catch (WebDriverException ignored) {
                // Ad iframes can be replaced while the page is loading.
            } finally {
                driver.switchTo().defaultContent();
            }
        }

        return false;
    }

    private boolean clickAdCloseControl(By locator) {
        for (WebElement closeControl : driver.findElements(locator)) {
            try {
                if (closeControl.isDisplayed() && closeControl.isEnabled()
                        && isAdSpecificCloseControl(closeControl)) {
                    try {
                        closeControl.click();
                    } catch (WebDriverException clickFailure) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", closeControl);
                    }
                    LogsManager.info("Dismissed blocking ad overlay");
                    return true;
                }
            } catch (WebDriverException ignored) {
                // Ignore stale or non-interactable ad controls and continue looking.
            }
        }
        return false;
    }

    private boolean isAdSpecificCloseControl(WebElement closeControl) {
        Object adClose = ((JavascriptExecutor) driver).executeScript("""
                const el = arguments[0];
                const id = (el.id || '').toLowerCase();
                const label = ((el.getAttribute('aria-label') || '') + ' ' +
                    (el.getAttribute('title') || '') + ' ' + (el.className || '')).toLowerCase();
                if (id === 'dismiss-button' || label.includes('close ad')) return true;
                if ((el.innerText || '').trim().toLowerCase() === 'close' && window !== window.top) return true;
                let node = el;
                for (let i = 0; node && i < 7; i++, node = node.parentElement) {
                    const context = ((node.id || '') + ' ' + (node.className || '')).toLowerCase();
                    if (context.includes('modal')) return false;
                    if (context.includes('ad') || context.includes('advert') || context.includes('aswift')) return true;
                    const style = getComputedStyle(node);
                    const rect = node.getBoundingClientRect();
                    if (style.position === 'fixed' && rect.bottom > innerHeight - 150 && rect.height < 130) return true;
                    if (style.position === 'fixed' && rect.width > innerWidth * 0.8 && rect.height > innerHeight * 0.8) return true;
                }
                return false;
                """, closeControl);
        return Boolean.TRUE.equals(adClose);
    }

    }












