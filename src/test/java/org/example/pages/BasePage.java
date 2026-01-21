package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitUntilState;
import org.example.config.ConfigManager;

import static org.example.config.ConfigManager.getInstance;

public abstract class BasePage {
    protected final Page page;

    protected BasePage(Page page) {
        this.page = page;
    }

    public void navigateTo(String url) {
        page.navigate(url, new Page.NavigateOptions()
                .setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
    }

    public void waitForPageToBeLoaded() {
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    public void refreshPage() {
        page.reload();
        waitForPageToBeLoaded();
    }

    public void browserBack() {
        page.goBack(new Page.GoBackOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
        waitForPageToBeLoaded();
    }

    public boolean waitForUrl(String url) {
        try {
            page.waitForURL(ConfigManager.getInstance().baseUiUrl() + url,
                    new Page.WaitForURLOptions().setTimeout(getInstance().playwrightTimeoutMs()));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public boolean waitForElement(Locator locator) {
        try {
            locator.waitFor(new Locator.WaitForOptions().setTimeout(getInstance().playwrightTimeoutMs()));
            return locator.isVisible();
        } catch (RuntimeException e) {
            System.err.println("Element is not visible: " + e.getMessage());
            return false;
        }
    }

    public String textOf(Locator locator) {
        return locator.isVisible() ? locator.textContent().trim() : "";
    }
}
