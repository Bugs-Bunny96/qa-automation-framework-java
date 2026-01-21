package org.example.utils;

import com.microsoft.playwright.Locator;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class TestUtils {

    /**
     * Find an input element inside the given field containers by its label text.
     *
     * @param fieldContainers list of Playwright locators, each representing a field container (label + input + error)
     * @param labelText       label text to search for
     * @return input locator corresponding to that label
     */
    public static Locator getFieldContainerByLabel(List<Locator> fieldContainers, String labelText) {
        return fieldContainers.stream()
                .filter(container -> {
                    Locator label = container.locator("label");
                    String text = label.innerText().trim();
                    return text.equals(labelText) || text.equals(labelText + " *");
                })
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        String.format("No field found for label '%s'. Actual labels: %s",
                                labelText, fieldContainers.stream()
                                        .map(fc -> fc.locator("label").innerText().trim())
                                        .toList())
                ));
    }

    public static Locator getInputFieldByLabel(List<Locator> fieldContainers, String labelText) {
        Locator fieldContainer = getFieldContainerByLabel(fieldContainers, labelText);
        return fieldContainer.locator("input");
    }

    /**
     * Returns the placeholder text of an input element associated with a given label.
     *
     * @param loginFormFields list of field container locators
     * @param labelText       label text to search for
     * @return placeholder string
     */
    public static String getPlaceholderByLabel(List<Locator> loginFormFields, String labelText) {
        Locator input = getInputFieldByLabel(loginFormFields, labelText);
        return Optional.ofNullable(input.getAttribute("placeholder"))
                .orElseThrow(() -> new NoSuchElementException("Input field for label '" + labelText + "' does not have a placeholder attribute"));
    }

    public static String getLabelTextByName(List<Locator> fieldContainers, String labelName) {
        Locator container = getFieldContainerByLabel(fieldContainers, labelName);
        Locator labelContainer = container.locator("label");
        return labelContainer.innerText().replace("\n", "");
    }

    public static Locator getErrorByLabel(List<Locator> fieldContainers, String labelText) {
        Locator container = getFieldContainerByLabel(fieldContainers, labelText);
        return container.locator("[data-testid$='-error']");
    }

    public static String getErrorTextByLabel(List<Locator> fieldContainers, String labelText) {
        Locator error = getErrorByLabel(fieldContainers, labelText);
        String text = error.innerText();
        return text == null ? "" : text.trim();
    }
}
