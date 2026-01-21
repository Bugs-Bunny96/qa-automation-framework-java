package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import lombok.Getter;

import static org.example.config.ConfigManager.getInstance;

@Getter
public class UsersPage extends BasePage {

    public static final String MANAGE_USERS_PAGE_URL = "/users";

    private final Locator sidebarTitle;
    private final Locator logoutButton;
    private final Locator logoutIcon;
    private final Locator username;
    private final Locator role;
    private final Locator addUserButton;

    public UsersPage(Page page) {
        super(page);
        this.sidebarTitle = page.getByTestId("sidebar-title");
        this.logoutButton = page.getByTestId("logout-btn");
        this.logoutIcon = page.getByTestId("logout-icon");
        this.username = page.getByTestId("entity-name");
        this.role = page.getByTestId("entity-role");

        this.addUserButton = page.getByTestId("button-add-user");
    }

    public boolean isAddButtonVisible() {
        return addUserButton.isVisible();
    }

    public void addUserButtonClick() {
        addUserButton.click();
    }

    public void openManageUsersPage() {
        navigateTo(getInstance().baseUiUrl() + MANAGE_USERS_PAGE_URL);
    }

    public boolean isManageUsersPageLoaded() {
        return waitForUrl(MANAGE_USERS_PAGE_URL)
                && waitForElement(sidebarTitle)
                && waitForElement(logoutIcon)
                && waitForElement(logoutButton)
                && waitForElement(addUserButton);
    }
}
