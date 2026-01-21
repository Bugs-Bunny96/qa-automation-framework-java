package org.example.steps.ui;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.context.ScenarioContext;
import org.example.enums.Role;
import org.example.enums.SidebarMenuItem;
import org.example.pages.BlankPage;
import org.example.pages.Sidebar;
import org.example.pages.WelcomePage;

import java.util.Set;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.example.config.ConfigManager.getInstance;
import static org.example.enums.SidebarMenuItem.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class WelcomePageSteps {

    private final ScenarioContext scenarioContext;
    private final WelcomePage welcomePage;
    private final Sidebar sidebar;
    private final BlankPage blankPage;

    public WelcomePageSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.welcomePage = new WelcomePage(scenarioContext.getPage());
        this.sidebar = new Sidebar(scenarioContext.getPage());
        this.blankPage = new BlankPage(scenarioContext.getPage());
    }

    private WelcomePage welcomePage() {
        return new WelcomePage(scenarioContext.getPage());
    }

    @Then("user sees the title {string}")
    public void userSeesTheTitle(String expectedTitle) {
        var welcomeTitle = welcomePage.getWelcomeTitle();
        assertThat(welcomeTitle).hasText(expectedTitle, new LocatorAssertions.HasTextOptions()
                .setTimeout(getInstance().playwrightTimeoutMs()));
    }

    @And("user is redirected to the 'Welcome' page")
    public void userIsRedirectedToTheWelcomePage() {
        assertThat(welcomePage.isWelcomePageLoaded(), is(true));
    }

    @And("user sees the sidebar with menu items for {} role")
    public void userSeeTheSidebarWithMenuItemsForRole(Role role) {
        Set<SidebarMenuItem> expected = Sidebar.getExpectedMenuItemsForRole(role);
        Sidebar sidebar = new Sidebar(scenarioContext.getPage());
        Set<SidebarMenuItem> actual = sidebar.getVisibleMenuItems();
        assertEquals(expected, actual,
                "Sidebar didn't match for role " + role + ". Expected: " + expected + ", actual: " + actual);
    }

    @And("user sees the 'Log Out' button with icon")
    public void logoutButtonWithIconIsVisible() {
        Sidebar sidebar = new Sidebar(scenarioContext.getPage());
        assertThat(sidebar.isSidebarMenuItemVisible(LOGOUT), is(true));
        assertThat(sidebar.isSidebarMenuItemVisible(LOGOUT_ICON), is(true));
    }

    @When("user clicks the 'Log Out' button")
    public void userClicksTheLogOutButton() {
        welcomePage.logoutButtonClick();
    }

    @When("user navigates directly to the 'Welcome' page URL")
    public void userNavigatesDirectlyToTheWelcomePageUrl() {
        welcomePage.openWelcomePage();
    }

    @When("user clicks the 'Users' section")
    public void userClicksTheManageUsersSection() {
        sidebar.sidebarMenuItemClick(SidebarMenuItem.USERS);
    }

    @And("user sees the role as {string}")
    public void userSeesTheRoleAs(String expectedRole) {
        String role = welcomePage.roleTextContent();
        assertThat("Unexpected role", role, is(expectedRole));
    }

    @And("user sees the username as {string}")
    public void userSeesTheUsernameAs(String expectedUsername) {
        String username = welcomePage.usernameTextContent();
        assertThat("Unexpected username", username, is(expectedUsername));
    }

    @Then("the 'Users' section is {string} for the user")
    public void theUsersSectionIsForTheUser(String visibility) {
        boolean expected = Boolean.parseBoolean(visibility);
        assertThat(welcomePage.isUsersVisible(), is(expected));
    }

    @When("user clicks the 'Transfer Money' section")
    public void userClicksTheTransferMoneySection() {
        sidebar.sidebarMenuItemClick(TRANSFER_MONEY);
    }
}