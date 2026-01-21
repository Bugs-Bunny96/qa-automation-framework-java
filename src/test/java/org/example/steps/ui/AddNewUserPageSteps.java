package org.example.steps.ui;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import org.example.DB.User;
import org.example.DB.UserRepository;
import org.example.context.ScenarioContext;
import org.example.pages.AccessDeniedPage;
import org.example.pages.AddNewUserPage;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.example.config.ConfigManager.getInstance;
import static org.example.enums.ContextKey.GENERATED_EMAIL;
import static org.example.enums.ContextKey.USER_ID;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AddNewUserPageSteps {

    private final ScenarioContext scenarioContext;
    private final AddNewUserPage addNewUserPage;
    private final AccessDeniedPage accessDeniedPage;
    private final UserRepository userRepository;

    public AddNewUserPageSteps(ScenarioContext scenarioContext, UserRepository userRepository) {
        this.scenarioContext = scenarioContext;
        this.addNewUserPage = new AddNewUserPage(scenarioContext.getPage());
        this.accessDeniedPage = new AccessDeniedPage(scenarioContext.getPage());
        this.userRepository = userRepository;
    }

    private String normalizeTestValue(String value) {
        if (value == null) return null;
        return value.replace("<SPACE>", " ");
    }

    private String newUuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String replaceUuidToken(String value) {
        if (value == null) return null;
        return value.replace("{uuid}", newUuid());
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    @Then("user is redirected to the 'Add New User' page")
    public void userIsRedirectedToTheManageUsersPage() {
        assertThat(addNewUserPage.isAddNewUserPageLoaded(), is(true));
    }

    @And("user sees the title {string} on the 'Add New Users' page")
    public void userSeesTheTitleOnTheAddNewUserPage(String expectedTitle) {
        String title = addNewUserPage.titleTextContent();
        assertThat("Unexpected page title", title, is(expectedTitle));
    }

    @Given("user is on the 'Add New User' page")
    public void userIsOnTheAddNewUserPage() {
        addNewUserPage.openAddNewUserPagePage();
    }

    @And("network connectivity issues happen")
    public void backendWillReturnInternalError() {
        scenarioContext.setBrowserOffline(true);
    }

    @When("user clicks the 'Cancel' button")
    public void userClicksTheCancelButton() {
        addNewUserPage.cancelButtonClick();
    }

    @And("user clicks the 'Add' button")
    public void userClicksTheAddButton() {
        addNewUserPage.addButtonClick();
    }

    @And("user sees the Add button labeled as {string}")
    public void userSeesTheAddButtonLabeledAs(String buttonText) {
        assertThat(addNewUserPage.isAddButtonVisible(), is(true));
        assertEquals(buttonText, addNewUserPage.addButtonText(), "Add button text does not match");
    }

    @And("user sees the Cancel button labeled as {string}")
    public void userSeesTheCancelButtonLabeledAs(String buttonText) {
        assertThat(addNewUserPage.isCancelButtonVisible(), is(true));
        assertEquals(buttonText, addNewUserPage.cancelButtonText(), "Cancel button text does not match");
    }

    @When("user enters:")
    public void userEnters(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);

        String role = normalizeTestValue(map.get("Role"));

        if (map.containsKey("Email") && notBlank(map.get("Email"))) {
            String email = replaceUuidToken(map.get("Email"));
            addNewUserPage.setEmail(normalizeTestValue(email));
            scenarioContext.put(GENERATED_EMAIL, email);
        }
        if (map.containsKey("First Name") && notBlank(map.get("First Name"))) {
            String firstName = normalizeTestValue(map.get("First Name"));
            addNewUserPage.setFirstName(firstName);
        }
        if (map.containsKey("Last Name") && notBlank(map.get("Last Name"))) {
            String lastName = normalizeTestValue(map.get("Last Name"));
            addNewUserPage.setLastName(lastName);
        }
        if (map.containsKey("Role")) {
            addNewUserPage.selectRole(map.get("Role"));
        }
        if (map.containsKey("Bank Name")) {
            String bankName = normalizeTestValue(map.get("Bank Name"));
            if (!"System Administrator".equals(role) &&
                    bankName != null &&
                    !bankName.trim().isEmpty()) {

                addNewUserPage.selectBank(bankName);
            }
        }
        if (map.containsKey("Phone Number") && notBlank(map.get("Phone Number"))) {
            String phoneNumber = normalizeTestValue(map.get("Phone Number"));
            addNewUserPage.setPhone(phoneNumber);
        }
        if (map.containsKey("Region") && notBlank(map.get("Region"))) {
            String region = normalizeTestValue(map.get("Region"));
            addNewUserPage.setRegion(region);
        }
        if (map.containsKey("Password") && notBlank(map.get("Password"))) {
            String password = normalizeTestValue(map.get("Password"));
            addNewUserPage.setPassword(password);
        }
        if (map.containsKey("Repeat Password") && notBlank(map.get("Repeat Password"))) {
            String repeatPassword = normalizeTestValue(map.get("Repeat Password"));
            addNewUserPage.setRepeatPassword(repeatPassword);
        }
    }

    @When("user selects Role {string}")
    public void userSelectsRole(String role) {
        addNewUserPage.selectRole(role);
    }

    @When("user selects {string} in {string} dropdown")
    public void userSelectsOptionInDropdown(String option, String fieldName) {
        addNewUserPage.selectOptionInDropdown(fieldName, option);
    }

    @And("the Role dropdown contains exactly:")
    public void theRoleDropdownContainsExactly(DataTable table) {
        List<String> expected = table.asList(String.class);
        List<String> actual = addNewUserPage.getSelectOptions("Role");

        assertThat("Role options", actual, is(expected));
    }

    @Then("the 'Bank Name' field is enabled")
    public void theBankNameFieldIsEnabled() {
        assertThat(addNewUserPage.isBankNameSelectEnabled(), is(true));
    }

    @Then("the 'Bank Name' field is disabled")
    public void theBankNameFieldIsDisabled() {
        assertThat(addNewUserPage.isBankNameSelectEnabled(), is(false));
    }

    @And("user sees the 'Add New User' form")
    public void userSeesTheAddNewUserForm() {
        assertThat(addNewUserPage.isAddNewUserFormVisible(), is(true));
    }

    @And("the form contains fields:")
    public void theFormContainsFields(DataTable table) {
        List<String> fields = table.asList(String.class);

        for (String raw : fields) {
            String fieldLabel = raw.trim();
            boolean shouldHaveAsterisk = false;

            if (fieldLabel.endsWith("*")) {
                shouldHaveAsterisk = true;
                fieldLabel = fieldLabel.substring(0, fieldLabel.length() - 1).trim();
            }

            String actualLabelText = addNewUserPage.getLabelText(fieldLabel);

            assertThat("Label for '" + fieldLabel + "' should exist",
                    actualLabelText, containsString(fieldLabel));

            if (shouldHaveAsterisk) {
                assertThat("Label for '" + fieldLabel + "' should contain '*'",
                        actualLabelText, containsString("*"));
            } else {
                assertThat("Label for '" + fieldLabel + "' should NOT contain '*'",
                        actualLabelText, not(containsString("*")));
            }
        }
    }

    @And("the following watermarks are shown:")
    public void theFollowingWatermarksAreShown(DataTable table) {
        Map<String, String> expected = table.asMap(String.class, String.class);

        for (Map.Entry<String, String> entry : expected.entrySet()) {
            String fieldLabel = entry.getKey();
            String expectedPlaceholder = entry.getValue();

            String actualPlaceholder = addNewUserPage.getPlaceholder(fieldLabel);

            assertThat("Placeholder for field '" + fieldLabel + "'",
                    actualPlaceholder, is(expectedPlaceholder));
        }
    }

    @And("field {string} shows error {string}")
    public void fieldShowsError(String fieldLabel, String expectedError) {
        String actualError = addNewUserPage.getErrorText(fieldLabel);

        assertThat("Error message for field '" + fieldLabel + "'",
                actualError, is(expectedError));
    }

    @Then("the form shows error {string}")
    public void formShowsError(String expected) {
        var errors = addNewUserPage.collectVisibleErrors();
        assertThat("Visible errors: " + errors, errors.contains(expected), is(true));
    }

    @Then("form throws generic error {string}")
    public void formThrowsGenericError(String expected) {
        Locator errorWrapper = addNewUserPage.getError();

        assertThat(errorWrapper).hasText(expected, new LocatorAssertions.HasTextOptions()
                .setTimeout(getInstance().playwrightTimeoutMs()));
    }

    @And("the following validation errors are shown:")
    public void theFollowingValidationErrorsAreShown(DataTable table) {
        Map<String, String> expectedErrors = table.asMap(String.class, String.class);

        for (Map.Entry<String, String> entry : expectedErrors.entrySet()) {
            String fieldLabel = entry.getKey();
            String expectedError = entry.getValue();

            String actualError = addNewUserPage.getErrorText(fieldLabel);

            if (expectedError == null || expectedError.isBlank()) {
                boolean actuallyEmpty = (actualError == null || actualError.isBlank());
                assertThat("Error message for field '" + fieldLabel + "' should be empty",
                        actuallyEmpty, is(true));
            } else {
                assertThat("Error message for field '" + fieldLabel + "'",
                        actualError, is(expectedError));
            }
        }
    }

    @Then("a confirmation toast is displayed: {string}")
    public void confirmationToastDisplayedPA(String expected) {
        var notification = addNewUserPage.getSuccessNotification();
        assertThat(notification).hasText(expected, new LocatorAssertions.HasTextOptions()
                .setTimeout(getInstance().playwrightTimeoutMs()));
    }

    @And("direct URL access to 'Add new user' page is allowed")
    public void directAccessToAddNewUserPageIsAllowed() {
        addNewUserPage.openAddNewUserPagePage();
        assertThat("Add new user page should be visible",
                addNewUserPage.isAddNewUserPageLoaded(), is(true));
    }

    @And("direct URL access to 'Add new user' page is blocked")
    public void directAccessToAddNewUserPageIsBlocked() {
        addNewUserPage.openAddNewUserPagePage();
        assertThat("Direct access must be blocked to Add new user page",
                accessDeniedPage.isAccessDeniedPageLoaded(), is(true));
    }

    @And("the user is saved in the database")
    public void theUserIsSavedInTheDatabase() {
        String idString = scenarioContext.require(USER_ID, String.class);

        assertThat("User id must be stored in scenarioContext",
                idString, not(emptyOrNullString()));

        UUID id = UUID.fromString(idString);

        Optional<User> userOptional = userRepository.findById(id);

        assertThat("User with id " + id + " must exist in DB",
                userOptional.isPresent(), is(true));
    }

    @And("the user is not saved in the database")
    public void theUserIsNotSavedInTheDatabase() {
        String email = scenarioContext.require(GENERATED_EMAIL, String.class);

        Optional<User> userOptional = userRepository.findByEmail(email);

        assertThat("User with email " + email + " must NOT exist in DB",
                userOptional.isPresent(), is(false));
    }

    @And("user saves id from 'user' response")
    public void userSavesIdFromUserResponse() {
        Response response = addNewUserPage.waitForLastUserResponse(3000);

        assertThat("user response must be captured", response, notNullValue());

        String body = response.text();
        String id = JsonPath.from(body).getString("userId");

        assertThat("user response must contain id", id, not(emptyOrNullString()));

        scenarioContext.put(USER_ID, id);
    }
}
