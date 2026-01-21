package org.example.context;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.example.enums.ContextKey;
import org.example.logging.LoggerWrapper;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class ScenarioContext {
    private static final LoggerWrapper logger = LoggerWrapper.get(ScenarioContext.class);

    private final Map<ContextKey, Object> storage = new EnumMap<>(ContextKey.class);

    private Page page;
    private BrowserContext browserContext;

    public BrowserContext getBrowserContext() {
        return browserContext;
    }

    public Page getPage() {
        return page;
    }

    public void setPage(Page page) {
        this.page = page;
        logger.debug("Page set in ScenarioContext");
    }

    public void setBrowserContext(BrowserContext browserContext) {
        this.browserContext = browserContext;
        logger.debug("BrowserContext set in ScenarioContext");
    }

    public <T> void put(ContextKey key, T value) {
        storage.put(key, value);
        logger.debug("Put value for key={}", key);
    }

    public <T> T get(ContextKey key, Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");
        Object storedValue = storage.get(key);
        return storedValue == null ? null : type.cast(storedValue);
    }

    public <T> T require(ContextKey key, Class<T> type) {
        T value = get(key, type);
        if (value == null) {
            logger.error("Missing required value for key={}", key);
            throw new IllegalStateException("Missing value for key: " + key);
        }
        return value;
    }

    public void setBrowserOffline(boolean offline) {
        if (browserContext == null) {
            logger.error("BrowserContext is null, cannot change offline mode");
            return;
        }
        browserContext.setOffline(offline);
        logger.info("BrowserContext offline mode set to {}", offline);
    }

    public void clear() {
        storage.clear();
        page = null;
        browserContext = null;
        logger.info("ScenarioContext cleared");
    }
}
