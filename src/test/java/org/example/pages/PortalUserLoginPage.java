package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import lombok.Getter;

import java.util.List;

import static org.example.config.ConfigManager.getInstance;

@Getter
public class PortalUserLoginPage extends BasePage {

    public static String PORTAL_USER_LOGIN_URL = "/login-admin";

    private final Locator portalTitle;
    private final Locator portalSubtitle;
    private final Locator portalLoginForm;
    private final Locator portalLoginFormFieldsLocator;
    private final Locator authenticationImage;

    private final Locator emailInput;
    private final Locator passwordInput;

    private final Locator loginButton;

    private final Locator emailError;
    private final Locator passwordError;
    private final Locator loginInlineError;

    public PortalUserLoginPage(Page page) {
        super(page);
        this.portalTitle = page.getByTestId("login-title");
        this.portalSubtitle = page.getByTestId("login-subtitle");
        this.portalLoginForm = page.getByTestId("login-form");
        this.portalLoginFormFieldsLocator = portalLoginForm.locator("[data-testid$='-field']");
        this.authenticationImage = page.getByTestId("auth-img-container");
        this.emailInput = page.getByTestId("email-input");
        this.passwordInput = page.getByTestId("password-input");
        this.loginButton = page.getByTestId("login-button");
        this.emailError = page.getByTestId("email-error");
        this.passwordError = page.getByTestId("password-error");
        this.loginInlineError = page.getByTestId("login-error");
    }

    public List<Locator> getPortalLoginFormFields() {
        return portalLoginFormFieldsLocator.all();
    }

    public boolean isPortalTitleVisible() {
        return portalTitle.isVisible();
    }

    public String portalTitleTextContent() {
        return portalTitle.textContent().trim();
    }

    public boolean isPortalSubtitleVisible() {
        return portalSubtitle.isVisible();
    }

    public String portalSubtitleTextContent() {
        return portalSubtitle.textContent().trim();
    }

    public boolean isAuthenticationImageVisible() {
        return authenticationImage.isVisible();
    }

    public boolean isLoginButtonVisible() {
        return loginButton.isVisible();
    }

    public String loginButtonTextContent() {
        return loginButton.textContent().trim();
    }

    public boolean isLoginButtonEnabled() {
        return loginButton.isEnabled();
    }

    public void openPortalUserLoginPage() {
        navigateTo(getInstance().baseUiUrl() + PORTAL_USER_LOGIN_URL);
    }

    public String getEmailInputValue() {
        return emailInput.inputValue();
    }

    public void fillEmail(String value) {
        emailInput.fill(value);
    }

    public void fillPassword(String value) {
        passwordInput.fill(value);
    }

    public String getPasswordInputValue() {
        return passwordInput.inputValue();
    }

    public void submitLoginForm() {
        loginButton.click();
    }

    public boolean isLoginInlineErrorVisible() {
        return loginInlineError.isVisible();
    }

    public boolean isInlineErrorTextEmpty() {
        return loginInlineError.textContent().isEmpty();
    }

    public boolean isPortalUserLoginPageLoaded() {
        return waitForUrl(PORTAL_USER_LOGIN_URL)
                && waitForElement(portalTitle)
                && waitForElement(loginButton)
                && waitForElement(authenticationImage)
                && waitForElement(emailInput)
                && waitForElement(passwordInput);
    }
}