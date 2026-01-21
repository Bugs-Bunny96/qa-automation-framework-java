package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import lombok.Getter;
import org.example.utils.TestUtils;

import java.util.List;

import static org.example.config.ConfigManager.getInstance;

@Getter
public class TransferMoneyPage extends BasePage {

    private final static String TRANSFER_MONEY_PAGE_URL = "/transfer";

    private final Locator form;
    private final Locator title;
    private final Locator headerPayerName;
    private final Locator payerName;
    private final Locator headerPayerAccountNumber;
    private final Locator payerAccountNumber;
    private final Locator headerPayerRoutingNumber;
    private final Locator payerRoutingNumber;
    private final Locator payeeNameInput;
    private final Locator payeeNameError;
    private final Locator payeeAccountNumberInput;
    private final Locator payeeAccountNumberError;
    private final Locator payeeRoutingNumberInput;
    private final Locator payeeRoutingNumberError;
    private final Locator amountInput;
    private final Locator amountError;
    private final Locator cancelButton;
    private final Locator submitTransferButton;
    private final Locator logoutButton;
    private final Locator logoutIcon;
    private final Locator username;
    private final Locator role;
    private final Locator errorIcon;
    private final Locator errorTitle;
    private final Locator errorDescription;
    private final Locator retryButton;
    private final Locator backToFormButton;
    private final Locator backToFormButtonIcon;
    private final Locator successIcon;
    private final Locator successMessage;

    private Response lastTransactionsResponse;

    public TransferMoneyPage(Page page) {
        super(page);
        this.form = page.getByTestId("form");
        this.title = page.getByTestId("page-title");
        this.headerPayerName = page.getByTestId("user-data-row-payer-name");
        this.payerName = page.getByTestId("payer-name");
        this.headerPayerAccountNumber = page.getByTestId("user-data-row-payer-account-number");
        this.payerAccountNumber = page.getByTestId("payer-account-number");
        this.headerPayerRoutingNumber = page.getByTestId("user-data-row-payer-routing-number");
        this.payerRoutingNumber = page.getByTestId("payer-routing-number");
        this.payeeNameInput = page.getByTestId("payeeName-input");
        this.payeeNameError = page.getByTestId("payeeName-error");
        this.payeeAccountNumberInput = page.getByTestId("payeeAccountNumber-input");
        this.payeeAccountNumberError = page.getByTestId("payeeAccountNumber-error");
        this.payeeRoutingNumberInput = page.getByTestId("payeeRoutingNumber-input");
        this.payeeRoutingNumberError = page.getByTestId("payeeRoutingNumber-error");
        this.amountInput = page.getByTestId("transactionAmount-input");
        this.amountError = page.getByTestId("transactionAmount-error");
        this.cancelButton = page.getByTestId("cancel-button");
        this.submitTransferButton = page.getByTestId("submit-button");
        this.logoutButton = page.getByTestId("logout-btn");
        this.logoutIcon = page.getByTestId("logout-icon");
        this.username = page.getByTestId("entity-name");
        this.role = page.getByTestId("entity-role");
        this.errorIcon = page.getByTestId("error-icon");
        this.errorTitle = page.getByTestId("error-title");
        this.errorDescription = page.getByTestId("error-description");
        this.retryButton = page.getByTestId("retry-button");
        this.backToFormButton = page.getByTestId("back-to-form-button");
        this.backToFormButtonIcon = page.getByTestId("back-icon");
        this.successIcon = page.getByTestId("success-icon");
        this.successMessage = page.getByTestId("success-message");

        page.onResponse(response -> {
            String url = response.url();
            int status = response.status();

            if (url.contains("/api-gateway-service/transactions") && status == 201) {
                lastTransactionsResponse = response;
            }
        });
    }

    private List<Locator> fieldContainers() {
        return page.locator("[data-testid$='-field']").all();
    }

    public String getPlaceholder(String fieldLabel) {
        return TestUtils.getPlaceholderByLabel(fieldContainers(), fieldLabel);
    }

    public String getLabelText(String fieldLabel) {
        return TestUtils.getLabelTextByName(fieldContainers(), fieldLabel);
    }

    public String getErrorText(String fieldLabel) {
        return TestUtils.getErrorTextByLabel(fieldContainers(), fieldLabel);
    }

    public void openTransferMoneyPage() {
        navigateTo(getInstance().baseUiUrl() + TRANSFER_MONEY_PAGE_URL);
    }

    public boolean isTransferMoneyPageLoaded() {
        waitForPageToBeLoaded();
        return waitForUrl(TRANSFER_MONEY_PAGE_URL)
                && form.isVisible()
                && title.isVisible()
                && submitTransferButton.isVisible()
                && cancelButton.isVisible();
    }

    public boolean isPaymentRequestFailedScreenLoaded() {
        waitForPageToBeLoaded();
        return errorIcon.isVisible()
                && errorTitle.isVisible()
                && errorDescription.isVisible()
                && retryButton.isVisible();
    }

    public boolean isSubmitTransferButtonEnabled() {
        return submitTransferButton.isEnabled();
    }

    public boolean isCancelButtonEnabled() {
        return cancelButton.isEnabled();
    }

    public void submitTransferButtonClick() {
        submitTransferButton.click();
    }

    public boolean isErrorIconVisible() {
        return errorIcon.isVisible();
    }

    public boolean isRetryButtonVisible() {
        return retryButton.isVisible();
    }

    public void retryButtonClick() {
        retryButton.click();
    }

    public String errorDescriptionTextContent() {
        return errorDescription.textContent();
    }

    public String successMessageTextContent() {
        return successMessage.textContent();
    }

    public void setPayeeName(String value) {
        payeeNameInput.fill(value);
    }

    public void setPayeeAccountNumber(String value) {
        payeeAccountNumberInput.fill(value);
    }

    public void setPayeeRoutingNumber(String value) {
        payeeRoutingNumberInput.fill(value);
    }

    public void setAmount(String value) {
        amountInput.fill(value);
    }

    public void tabButtonClick() {
        page.keyboard().press("Tab");
    }

    public String getPayeeNameInputValue() {
        return payeeNameInput.inputValue();
    }

    public String getPayeeAccountNumberInputValue() {
        return payeeAccountNumberInput.inputValue();
    }

    public String getPayeeRoutingNumberInputValue() {
        return payeeRoutingNumberInput.inputValue();
    }

    public String getAmountInputValue() {
        return amountInput.inputValue();
    }

    public boolean isBackToFormButtonVisible() {
        return backToFormButton.isVisible();
    }

    public boolean isBackToFormButtonIconVisible() {
        return backToFormButtonIcon.isVisible();
    }

    public void backToFormButtonClick() {
        backToFormButton.click();
    }

    public boolean isSuccessIconVisible() {
        return successIcon.isVisible();
    }

    public void cancelButtonClick() {
        cancelButton.click();
    }

    public Response waitForLastTransactionsResponse(long timeoutMillis) {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeoutMillis) {
            if (lastTransactionsResponse != null) {
                return lastTransactionsResponse;
            }
            page.waitForTimeout(100);
        }
        return lastTransactionsResponse;
    }

    public boolean isReadOnly(Locator locator) {
        Boolean isInput = (Boolean) locator.evaluate("el => el instanceof HTMLInputElement");
        if (Boolean.TRUE.equals(isInput)) {
            return false;
        }

        String editable = locator.getAttribute("contenteditable");
        return editable == null || editable.equalsIgnoreCase("false");
    }

    public Locator getStatusIcon() {
        return page.locator("[data-testid=\"success-icon\"], [data-testid=\"error-icon\"]");
    }
}
