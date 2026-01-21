package org.example.pages;

import com.microsoft.playwright.Page;

import static org.example.config.ConfigManager.getInstance;

public class PortalDashboardPage extends BasePage {

    public static final String DASHBOARD_PAGE_URL = "/dashboard";

    public PortalDashboardPage(Page page) {
        super(page);
    }

    public String expectedDashboardUrl() {
        return getInstance().baseUiUrl() + DASHBOARD_PAGE_URL;
    }

    public boolean validateDashboardPageUrl() {
        return page.url().contains(DASHBOARD_PAGE_URL);
    }

    public boolean isDashboardPageLoaded() {
        waitForPageToBeLoaded();
        return waitForUrl(DASHBOARD_PAGE_URL);
    }

    public void openPortalDashboardPage() {
        navigateTo(getInstance().baseUiUrl() + DASHBOARD_PAGE_URL);
    }
}
