package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.example.enums.Role;
import org.example.enums.SidebarMenuItem;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class Sidebar {
    private final Page page;
    private final Map<SidebarMenuItem, Locator> locators = new EnumMap<>(SidebarMenuItem.class);

    public Sidebar(Page page) {
        this.page = page;

        locators.put(SidebarMenuItem.DASHBOARD, page.getByTestId("dashboard-btn"));
        locators.put(SidebarMenuItem.TRANSACTIONS, page.getByTestId("transactions-btn"));
        locators.put(SidebarMenuItem.ACCOUNTS, page.getByTestId("accounts-btn"));
        locators.put(SidebarMenuItem.BANKS, page.getByTestId("banks-btn"));
        locators.put(SidebarMenuItem.AI_CHATBOT, page.getByTestId("ai-chatbot-text"));
        locators.put(SidebarMenuItem.SETTINGS, page.getByTestId("settings-btn"));
        locators.put(SidebarMenuItem.USERS, page.getByTestId("users-btn"));
        locators.put(SidebarMenuItem.LOGOUT, page.getByTestId("logout-btn"));
        locators.put(SidebarMenuItem.LOGOUT_ICON, page.getByTestId("logout-icon"));
        locators.put(SidebarMenuItem.TRANSFER_MONEY, page.getByTestId("transfer-money-text"));
    }

    public static Set<SidebarMenuItem> getExpectedMenuItemsForRole(Role role) {
        return switch (role) {
            case SYSTEM_ADMINISTRATOR -> EnumSet.of(
                    SidebarMenuItem.BANKS, SidebarMenuItem.ACCOUNTS, SidebarMenuItem.TRANSACTIONS,
                    SidebarMenuItem.DASHBOARD, SidebarMenuItem.AI_CHATBOT, SidebarMenuItem.SETTINGS,
                    SidebarMenuItem.USERS, SidebarMenuItem.LOGOUT, SidebarMenuItem.LOGOUT_ICON);

            case BANK_OPERATOR -> EnumSet.of(
                    SidebarMenuItem.ACCOUNTS, SidebarMenuItem.TRANSACTIONS, SidebarMenuItem.SETTINGS,
                    SidebarMenuItem.LOGOUT, SidebarMenuItem.LOGOUT_ICON);

            case CUSTOMER -> EnumSet.of(
                    SidebarMenuItem.TRANSFER_MONEY, SidebarMenuItem.TRANSACTIONS, SidebarMenuItem.LOGOUT, SidebarMenuItem.LOGOUT_ICON);
        };
    }

    public Locator locator(SidebarMenuItem item) {
        return locators.get(item);
    }

    public void sidebarMenuItemClick(SidebarMenuItem item) {
        locator(item).click();
    }

    public boolean isSidebarMenuItemVisible(SidebarMenuItem item) {
        Locator locator = locator(item);
        return locator.isVisible();
    }

    public Set<SidebarMenuItem> getVisibleMenuItems() {
        Set<SidebarMenuItem> result = EnumSet.noneOf(SidebarMenuItem.class);
        for (var e : locators.entrySet()) {
            if (e.getValue().isVisible()) {
                result.add(e.getKey());
            }
        }
        return result;
    }
}
