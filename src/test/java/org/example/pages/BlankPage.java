package org.example.pages;

import com.microsoft.playwright.Page;

import static org.example.config.ConfigManager.getInstance;

public class BlankPage extends BasePage {

    public static final String BLANK_PAGE_URL = "about:blank";

    public BlankPage(Page page) {
        super(page);
    }

    public boolean isBlankPageLoaded() {
        try {
            page.waitForURL(BLANK_PAGE_URL,
                    new Page.WaitForURLOptions().setTimeout(getInstance().playwrightTimeoutMs()));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
