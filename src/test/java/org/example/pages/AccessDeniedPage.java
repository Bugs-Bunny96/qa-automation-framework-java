package org.example.pages;

import com.microsoft.playwright.Page;

public class AccessDeniedPage extends BasePage {

    public static final String ACCESS_DENIED_PAGE_URL = "/forbidden";

    public AccessDeniedPage(Page page) {
        super(page);
    }

    public boolean isAccessDeniedPageLoaded() {
        return waitForUrl(ACCESS_DENIED_PAGE_URL);
    }
}
