package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import lombok.Getter;
import org.example.utils.TestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.example.config.ConfigManager.getInstance;

@Getter
public class AddNewUserPage extends BasePage {

    public static final String ADD_NEW_USER_PAGE_URL = "/users/add";

    private final Locator form;
    private final Locator formTitle;
    private final Locator cancelButton;
    private final Locator addButton;
    private final Locator phoneNumberInput;
    private final Locator phoneNumberError;
    private final Locator firstNameInput;
    private final Locator firstNameError;
    private final Locator regionInput;
    private final Locator regionError;
    private final Locator lastNameInput;
    private final Locator lastNameError;
    private final Locator emailInput;
    private final Locator emailError;
    private final Locator passwordInput;
    private final Locator passwordError;
    private final Locator repeatPasswordInput;
    private final Locator repeatPasswordError;
    private final Locator roleSelect;
    private final Locator roleError;
    private final Locator bankSelect;
    private final Locator bankError;
    private final Locator logoutButton;
    private final Locator logoutIcon;
    private final Locator username;
    private final Locator role;
    private final Locator addUserButton;
    private final Locator error;
    private final Locator successNotification;

    private Response lastUserResponse;

    public AddNewUserPage(Page page) {
        super(page);
        this.logoutButton = page.getByTestId("logout-btn");
        this.logoutIcon = page.getByTestId("logout-icon");
        this.username = page.getByTestId("entity-name");
        this.role = page.getByTestId("entity-role");
        this.addUserButton = page.getByTestId("button-add-new-account");

        this.form = page.getByTestId("add-portal-user-form");
        this.formTitle = page.getByTestId("form-title");

        this.cancelButton = page.getByTestId("button-cancel");
        this.addButton = page.getByTestId("button-submit");

        this.phoneNumberInput = page.getByTestId("phoneNumber-input");
        this.phoneNumberError = page.getByTestId("phoneNumber-error");

        this.firstNameInput = page.getByTestId("firstName-input");
        this.firstNameError = page.getByTestId("firstName-error");

        this.regionInput = page.getByTestId("region-input");
        this.regionError = page.getByTestId("region-error");

        this.lastNameInput = page.getByTestId("lastName-input");
        this.lastNameError = page.getByTestId("lastName-error");

        this.emailInput = page.getByTestId("email-input");
        this.emailError = page.getByTestId("email-error");

        this.passwordInput = page.getByTestId("password-input");
        this.passwordError = page.getByTestId("password-error");

        this.repeatPasswordInput = page.getByTestId("repeatPassword-input");
        this.repeatPasswordError = page.getByTestId("repeatPassword-error");

        this.roleSelect = page.getByTestId("role-select");
        this.roleError = page.getByTestId("role-error");

        this.bankSelect = page.getByTestId("bankId-select");
        this.bankError = page.getByTestId("bankId-error");

        this.error = page.getByTestId("error-wrapper");
        this.successNotification = page.getByTestId("notification");

        page.onResponse(response -> {
            String url = response.url();
            int status = response.status();

            if (url.contains("/api-gateway-service/users")
                    && status == 200
                    && "POST".equalsIgnoreCase(response.request().method())) {
                lastUserResponse = response;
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

    private Locator dropdownByLabel(String fieldLabel) {
        Locator container = TestUtils.getFieldContainerByLabel(fieldContainers(), fieldLabel);
        return container.getByRole(AriaRole.COMBOBOX);
    }

    public List<String> getSelectOptions(String fieldLabel) {
        Locator dropdown = dropdownByLabel(fieldLabel);
        dropdown.click();

        Locator listbox = page.getByRole(AriaRole.LISTBOX);
        listbox.waitFor();

        List<String> options = listbox
                .getByRole(AriaRole.OPTION)
                .allTextContents()
                .stream()
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();

        page.keyboard().press("Escape");
        return options;
    }

    public void selectOptionInDropdown(String fieldLabel, String optionText) {
        Locator dropdown = dropdownByLabel(fieldLabel);
        dropdown.click();

        Locator option = page.getByRole(
                AriaRole.OPTION,
                new Page.GetByRoleOptions().setName(optionText));

        option.click();
    }

    public void openAddNewUserPagePage() {
        navigateTo(getInstance().baseUiUrl() + ADD_NEW_USER_PAGE_URL);
    }

    public boolean isAddNewUserPageLoaded() {
        waitForPageToBeLoaded();
        return waitForUrl(ADD_NEW_USER_PAGE_URL)
                && form.isVisible()
                && formTitle.isVisible()
                && addButton.isVisible()
                && cancelButton.isVisible();
    }

    public boolean isAddButtonVisible() {
        return addButton.isVisible();
    }

    public boolean isCancelButtonVisible() {
        return cancelButton.isVisible();
    }

    public String addButtonText() {
        return addButton.textContent().trim();
    }

    public String cancelButtonText() {
        return cancelButton.textContent().trim();
    }

    public void cancelButtonClick() {
        cancelButton.click();
    }

    public void addButtonClick() {
        addButton.click();
    }

    public void setFirstName(String v) {
        firstNameInput.fill(v);
    }

    public void setLastName(String v) {
        lastNameInput.fill(v);
    }

    public void setPhone(String v) {
        phoneNumberInput.fill(v);
    }

    public void setRegion(String v) {
        regionInput.fill(v);
    }

    public void setEmail(String v) {
        emailInput.fill(v);
    }

    public void setPassword(String v) {
        passwordInput.fill(v);
    }

    public void setRepeatPassword(String v) {
        repeatPasswordInput.fill(v);
    }

    public void selectRole(String optionText) {
        roleSelect.click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionText)).click();
    }

    public void selectBank(String optionText) {
        bankSelect.click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionText)).click();
    }

    public String titleTextContent() {
        return formTitle.textContent().trim();
    }

    public boolean isAddNewUserFormVisible() {
        return form.isVisible();
    }

    public boolean isBankNameSelectEnabled() {
        return bankSelect.isEnabled();
    }

    public List<String> collectVisibleErrors() {
        List<String> list = new ArrayList<>();
        for (Locator e : new Locator[]{
                firstNameError, lastNameError, emailError, passwordError, repeatPasswordError, phoneNumberError, regionError, roleError, bankError, error
        }) {
            String t = textOf(e);
            if (!t.isBlank()) list.add(t);
        }
        return list;
    }

    public Response waitForLastUserResponse(long timeoutMillis) {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeoutMillis) {
            if (lastUserResponse != null) {
                return lastUserResponse;
            }
            page.waitForTimeout(100);
        }
        return lastUserResponse;
    }
}
