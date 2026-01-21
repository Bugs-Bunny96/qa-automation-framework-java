package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import lombok.Getter;

import java.util.List;

import static org.example.config.ConfigManager.getInstance;

@Getter
public class CustomerLoginPage extends BasePage {
    public static final String CUSTOMER_LOGIN_URL = "/login";
    private final Locator logInButton;
    private final Locator customerLoginForm;
    private final Locator customerLoginFormFieldsLocator;
    private final Locator authenticationImage;
    private final Locator customerLoginTitle;
    private final Locator customerLoginSubtitle;
    private final Locator accountNameInput;
    private final Locator accountNumberInput;
    private final Locator routingNumberInput;
    private final Locator accountNameError;
    private final Locator accountNumberError;
    private final Locator routingNumberError;
    private final Locator loginInlineError;

    public CustomerLoginPage(Page page) {
        super(page);
        this.customerLoginForm = page.getByTestId("customer-login-form");
        this.customerLoginFormFieldsLocator = customerLoginForm.locator("[data-testid$='-field']");
        this.authenticationImage = page.getByTestId("auth-img-container");
        this.logInButton = page.getByTestId("customer-login-button");
        this.customerLoginTitle = page.getByTestId("login-title");
        this.customerLoginSubtitle = page.getByTestId("login-subtitle");
        this.accountNameInput = page.getByTestId("accountName-input");
        this.accountNumberInput = page.getByTestId("accountNumber-input");
        this.routingNumberInput = page.getByTestId("routingNumber-input");
        this.accountNameError = page.getByTestId("accountName-error");
        this.accountNumberError = page.getByTestId("accountNumber-error");
        this.routingNumberError = page.getByTestId("routingNumber-error");
        this.loginInlineError = page.getByTestId("login-error");
    }

    public List<Locator> getCustomerLoginFormFields() {
        return customerLoginFormFieldsLocator.all();
    }

    public boolean validateCustomerLoginPageUrl() {
        return page.url().contains(CUSTOMER_LOGIN_URL);
    }

    public boolean isCustomerLoginTitleVisible() {
        return customerLoginTitle.isVisible();
    }

    public boolean isLoginButtonVisible() {
        return logInButton.isVisible();
    }

    public boolean isAuthenticationImageVisible() {
        return authenticationImage.isVisible();
    }

    public boolean isAccountNameInputVisible() {
        return accountNameInput.isVisible();
    }

    public boolean isAccountNumberInputVisible() {
        return accountNumberInput.isVisible();
    }

    public boolean isRoutingNumberInputVisible() {
        return routingNumberInput.isVisible();
    }

    public void openCustomerLoginPage() {
        navigateTo(getInstance().baseUiUrl() + CUSTOMER_LOGIN_URL);
    }

    public boolean isCustomerLoginPageLoaded() {
        return isCustomerLoginTitleVisible()
                && isAuthenticationImageVisible()
                && isAccountNameInputVisible()
                && isAccountNumberInputVisible()
                && isRoutingNumberInputVisible()
                && isLoginButtonVisible()
                && waitForUrl(CUSTOMER_LOGIN_URL);
    }

    public void fillAccountName(String value) {
        accountNameInput.fill(value);
    }

    public void fillAccountNumber(String value) {
        accountNumberInput.fill(value);
    }

    public void fillRoutingNumber(String value) {
        routingNumberInput.fill(value);
    }

    public boolean LogInButtonIsEnabled() {
        return logInButton.isEnabled();
    }

    public void submitCustomerLoginForm() {
        logInButton.click();
    }

    public String accountNameErrorText() {
        String errorText = accountNameError.textContent();
        return errorText == null ? "" : errorText.trim();
    }

    public String accountNumberErrorText() {
        String errorText = accountNumberError.textContent();
        return errorText == null ? "" : errorText.trim();
    }

    public String routingNumberErrorText() {
        String errorText = routingNumberError.textContent();
        return errorText == null ? "" : errorText.trim();
    }

    public boolean isInlineErrorTextEmpty() {
        return loginInlineError.textContent().isEmpty();
    }

    public String getAccountNameInputValue() {
        return accountNameInput.inputValue();
    }

    public String getAccountNumberInputValue() {
        return accountNumberInput.inputValue();
    }

    public String getRoutingNumberInputValue() {
        return routingNumberInput.inputValue();
    }
}
