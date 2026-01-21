package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import lombok.Getter;

import static org.example.config.ConfigManager.getInstance;

@Getter
public class HomePage extends BasePage {
    public static String HOME_PAGE_URL = "/";

    private final Locator chooseYourRoleLabel;
    private final Locator customerButton;
    private final Locator portalUserButton;
    private final Locator confirmButton;

    public HomePage(Page page) {
        super(page);
        this.chooseYourRoleLabel = page.getByTestId("role-form-title");
        this.customerButton = page.getByTestId("role-card-user");
        this.portalUserButton = page.getByTestId("role-card-admin");
        this.confirmButton = page.getByTestId("confirm-button");
    }

    public void customerButtonClick() {
        customerButton.click();
    }

    public void portalUserButtonClick() {
        portalUserButton.click();
    }

    public boolean isChooseYourRoleLabelVisible() {
        return chooseYourRoleLabel.isVisible();
    }

    public boolean isCustomerButtonVisible() {
        return customerButton.isVisible();
    }

    public boolean isPortalUserButtonVisible() {
        return portalUserButton.isVisible();
    }

    public boolean isConfirmButtonVisible() {
        return confirmButton.isVisible();
    }

    public String chooseYourRoleLabelTextContent() {
        return chooseYourRoleLabel.textContent().trim();
    }

    public String customerButtonTextContent() {
        return customerButton.textContent().trim();
    }

    public String portalUserButtonTextContent() {
        return portalUserButton.textContent().trim();
    }

    public String confirmButtonTextContent() {
        return confirmButton.textContent().trim();
    }

    public void submit() {
        confirmButton.click();
    }

    public void openHomePage() {
        navigateTo(getInstance().baseUiUrl() + HOME_PAGE_URL);
    }

    public boolean isHomePageLoaded() {
        return waitForUrl(HOME_PAGE_URL)
                && waitForElement(chooseYourRoleLabel)
                && waitForElement(customerButton)
                && waitForElement(portalUserButton)
                && waitForElement(confirmButton);
    }
}
