package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import lombok.Getter;

import static org.example.config.ConfigManager.getInstance;

@Getter
public class WelcomePage extends BasePage {

    public static final String WELCOME_PAGE_URL = "/welcome";

    private final Locator welcomeTitle;
    private final Locator sidebarTitle;
    private final Locator logoutButton;
    private final Locator logoutIcon;
    private final Locator username;
    private final Locator role;
    private final Locator users;

    public WelcomePage(Page page) {
        super(page);
        this.welcomeTitle = page.getByTestId("welcome-message");
        this.sidebarTitle = page.getByTestId("sidebar-title");
        this.logoutButton = page.getByTestId("logout-btn");
        this.logoutIcon = page.getByTestId("logout-icon");
        this.username = page.getByTestId("entity-name");
        this.role = page.getByTestId("entity-role");
        this.users = page.getByTestId("users-btn");
    }

    public String roleTextContent() {
        return role.textContent().trim();
    }

    public String usernameTextContent() {
        return username.textContent().trim();
    }

    public void logoutButtonClick() {
        logoutButton.click();
    }

    public void openWelcomePage() {
        navigateTo(getInstance().baseUiUrl() + WELCOME_PAGE_URL);
    }

    public boolean isUsersVisible() {
        return users.isVisible();
    }

    public boolean isWelcomePageLoaded() {
        return waitForUrl(WELCOME_PAGE_URL)
                && waitForElement(welcomeTitle)
                && waitForElement(logoutIcon)
                && waitForElement(logoutButton);
    }
}
