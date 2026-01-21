package org.example.steps.ui;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.context.ScenarioContext;
import org.example.enums.SidebarMenuItem;
import org.example.pages.AccessDeniedPage;
import org.example.pages.PortalDashboardPage;
import org.example.pages.Sidebar;
import org.example.pages.WelcomePage;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PortalDashboardSteps {
    private final ScenarioContext scenarioContext;
    private final WelcomePage welcomePage;
    private final PortalDashboardPage dashboardPage;
    private final AccessDeniedPage accessDeniedPage;

    public PortalDashboardSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.welcomePage = new WelcomePage(scenarioContext.getPage());
        this.dashboardPage = new PortalDashboardPage(scenarioContext.getPage());
        this.accessDeniedPage = new AccessDeniedPage(scenarioContext.getPage());
    }

    @When("user clicks on the {string} section")
    public void userClicksOnTheSection(String sectionName) {
        Sidebar sidebar = new Sidebar(scenarioContext.getPage());
        SidebarMenuItem menuItem = SidebarMenuItem.valueOf(sectionName.toUpperCase());
        sidebar.sidebarMenuItemClick(menuItem);
    }

    @Then("user is redirected to the 'Dashboard' page")
    public void userIsRedirectedToTheDashboardPage() {
        assertTrue(dashboardPage.isDashboardPageLoaded(), "Dashboard page is not loaded");
    }

    @Then("user does not see a section {string} from the sidebar menu")
    public void userDoesNotSeeASectionFromTheSidebarMenu(String expectedName) {
        Sidebar sidebar = new Sidebar(scenarioContext.getPage());
        SidebarMenuItem menuItem = SidebarMenuItem.valueOf(expectedName.toUpperCase());

        boolean isVisible = sidebar.isSidebarMenuItemVisible(menuItem);

        assertThat("Expected sidebar item '" + expectedName + "' to be hidden, but it is visible.",
                isVisible, is(false));
    }

    @When("user navigates directly to the 'Dashboard' page URL")
    public void userNavigatesDirectlyToTheDashboardPageURL() {
        dashboardPage.openPortalDashboardPage();
    }

    @Then("user sees an access denied message")
    public void userSeesAnAccessDeniedMessage() {
        assertThat(accessDeniedPage.isAccessDeniedPageLoaded(), is(true));
    }
}
