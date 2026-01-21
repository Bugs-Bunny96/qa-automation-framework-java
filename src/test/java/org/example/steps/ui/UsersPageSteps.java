package org.example.steps.ui;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.context.ScenarioContext;
import org.example.pages.AccessDeniedPage;
import org.example.pages.UsersPage;
import org.example.pages.WelcomePage;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class UsersPageSteps {

    private final ScenarioContext scenarioContext;
    private final UsersPage manageUserPage;
    private final WelcomePage welcomePage;
    private final AccessDeniedPage accessDeniedPage;

    public UsersPageSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.manageUserPage = new UsersPage(scenarioContext.getPage());
        this.welcomePage = new WelcomePage(scenarioContext.getPage());
        this.accessDeniedPage = new AccessDeniedPage(scenarioContext.getPage());
    }

    @Then("user is redirected to the 'Users' page")
    public void userIsRedirectedToTheManageUsersPage() {
        assertThat(manageUserPage.isManageUsersPageLoaded(), is(true));
    }

    @And("user sees the 'Add User' button")
    public void userSeesTheAddUserButton() {
        assertThat(manageUserPage.isAddButtonVisible(), is(true));
    }

    @Given("user is on the 'Users' page")
    public void userIsOnTheManageUsersPage() {
        manageUserPage.openManageUsersPage();
    }

    @When("user clicks the 'Add User' button")
    public void userClicksTheAddUserButton() {
        manageUserPage.addUserButtonClick();
    }

    @And("direct URL access to 'Users' page is allowed")
    public void directAccessToManageUsersIsAllowed() {
        manageUserPage.openManageUsersPage();
        assertThat("Add new user page should be visible",
                manageUserPage.isManageUsersPageLoaded(), is(true));
    }

    @And("direct URL access to 'Users' page is blocked")
    public void directAccessToManageUsersIsBlocked() {
        manageUserPage.openManageUsersPage();
        assertThat("Direct access must be blocked to Add new user page",
                accessDeniedPage.isAccessDeniedPageLoaded(), is(true));
    }
}
