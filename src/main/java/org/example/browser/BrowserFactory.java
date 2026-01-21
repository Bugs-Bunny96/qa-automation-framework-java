package org.example.browser;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import org.example.config.ConfigManager;
import org.example.enums.BrowserType;
import org.example.logging.LoggerWrapper;
import static java.lang.Double.parseDouble;

public final class BrowserFactory {
    private static final LoggerWrapper logger = LoggerWrapper.get(BrowserFactory.class);

    private final Playwright playwright;
    private final Browser browser;
    private final ConfigManager config = ConfigManager.getInstance();

    private BrowserFactory() {
        this.playwright = Playwright.create();

        BrowserType browserType = BrowserType.from(config.browser());
        boolean headless = config.headless();

        LaunchOptions launchOptions = new LaunchOptions()
                .setHeadless(headless);

        switch (browserType) {
            case CHROMIUM:
                this.browser = playwright.chromium().launch(launchOptions);
                break;
            case FIREFOX:
                this.browser = playwright.firefox().launch(launchOptions);
                break;
            case WEBKIT:
                this.browser = playwright.webkit().launch(launchOptions);
                break;
            default:
                throw new IllegalStateException("Unexpected BrowserKind: " + browserType);
        }
        logger.info("Browser launched: type={}, headless={}", browserType, headless);
    }

    private static final class Holder {
        static final BrowserFactory INSTANCE = new BrowserFactory();
    }

    public static BrowserFactory getInstance() {
        return Holder.INSTANCE;
    }

    public BrowserContext getNewContext() {
        BrowserContext context = browser.newContext();
        applyTimeouts(context);
        return context;
    }

    public BrowserContext getNewContext(Browser.NewContextOptions options) {
        BrowserContext context = browser.newContext(options);
        applyTimeouts(context);
        return context;
    }

    private void applyTimeouts(BrowserContext context) {
        try {
            String pageTimeoutMs = config.pageTimeoutMs();
            if (pageTimeoutMs != null && !pageTimeoutMs.isBlank()) {
                double t = parseDouble(pageTimeoutMs);
                context.setDefaultTimeout(t);
                context.setDefaultNavigationTimeout(t);
                logger.debug("Applied default timeouts: {} ms", t);
            }
        } catch (RuntimeException e) {
            logger.error("Invalid page timeout configuration: {}", e.getMessage());
        }
    }

    public void close() {
        try {
            browser.close();
        } catch (PlaywrightException e) {
            logger.error(e, "browser.close() failed: {}", e.getMessage());
        }

        try {
            playwright.close();
        } catch (PlaywrightException e) {
            logger.error(e, "playwright.close() failed: {}", e.getMessage());
        }
    }

}
