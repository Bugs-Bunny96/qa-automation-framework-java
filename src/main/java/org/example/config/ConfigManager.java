package org.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.function.Function;

public class ConfigManager {

    private static final String BASE_API_URL = "base.api.url";
    private static final String BASE_UI_URL = "base.ui.url";
    private static final String PW_TIMEOUT = "playwright.timeout.ms";
    private static final String PAGE_TIMEOUT = "page.timeout.ms";
    private static final String API_TIMEOUT = "api.timeout.ms";
    private static final String BROWSER = "browser";
    private static final String HEADLESS = "headless";
    private static final String VIDEO_DIR = "video.dir";
    private static final String LOG_FILE = "log.file";
    private static final String ENABLE_SCREENSHOT_AFTER_EACH_STEP = "enable.screenshot.after.each.step";
    private static final String SCREENSHOT_TIMEOUT_MS = "screenshot.timeout.ms";
    private static final String VIDEO_WIDTH = "video.width";
    private static final String VIDEO_HEIGHT = "video.height";
    private static final String ENABLE_VIDEO_RECORDING = "enable.video.recording";
    private static final String DB_URL = "db.url";
    private static final String DB_USER = "db.user";
    private static final String DB_PASS = "db.pass";

    private static final class Holder {
        static final ConfigManager INSTANCE = new ConfigManager();
    }

    public static ConfigManager getInstance() {
        return Holder.INSTANCE;
    }

    private static Properties props = new Properties();

    private ConfigManager() {
        props = loadFromClassPathOrThrow("application.properties");
    }

    private static Properties loadFromClassPathOrThrow(String resourceName) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null)
            cl = ConfigManager.class.getClassLoader();
        try (InputStream in = cl.getResourceAsStream(resourceName)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + resourceName + " on class path");
            }
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + resourceName + " " + e.getMessage(), e);

        }
    }

    private static <T> T parseOrDefault(String expression, Function<String, T> parser, T defaultValue) {
        if (expression == null || expression.trim().isEmpty()) {
            return defaultValue;
        }
        return parser.apply(expression);
    }

    public String baseApiUrl() {
        return props.getProperty(BASE_API_URL).trim();
    }

    public String baseUiUrl() {
        return props.getProperty(BASE_UI_URL).trim();
    }

    public int playwrightTimeoutMs() {
        return parseOrDefault(props.getProperty(PW_TIMEOUT).trim(), Integer::parseInt, 3000);
    }

    public String dbUrl() {
        return props.getProperty(DB_URL);
    }

    public String dbUser() {
        return props.getProperty(DB_USER);
    }

    public String dbPass() {
        return props.getProperty(DB_PASS);
    }

    public String pageTimeoutMs() {
        return props.getProperty(PAGE_TIMEOUT).trim();
    }

    public String apiTimeoutMs() {
        return props.getProperty(API_TIMEOUT).trim();
    }

    public String browser() {
        return props.getProperty(BROWSER).trim().toLowerCase();
    }

    public String videoDir() {
        return props.getProperty(VIDEO_DIR).trim();
    }

    public int videoWidth() {
        return parseOrDefault(props.getProperty(VIDEO_WIDTH), Integer::parseInt, 1280);
    }

    public int videoHeight() {
        return parseOrDefault(props.getProperty(VIDEO_HEIGHT), Integer::parseInt, 720);
    }

    public boolean enableVideoRecording() {
        return Boolean.parseBoolean(props.getProperty(ENABLE_VIDEO_RECORDING));
    }

    public String logFile() {
        return props.getProperty(LOG_FILE).trim();
    }

    public boolean enableScreenshotAfterEachStep() {
        return Boolean.parseBoolean(props.getProperty(ENABLE_SCREENSHOT_AFTER_EACH_STEP));
    }

    public double screenshotTimeoutMs() {
        String value = props.getProperty(SCREENSHOT_TIMEOUT_MS);
        if (value == null || value.isBlank()) return 10000.0;
        return Double.parseDouble(value.trim());
    }

    public boolean headless() {
        String value = props.getProperty(HEADLESS);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing value for " + HEADLESS);
        }

        String trimmed = value.trim().toLowerCase();
        if (trimmed.equals("true")) {
            return true;
        } else if (trimmed.equals("false")) {
            return false;
        } else {
            throw new IllegalStateException(
                    "Invalid boolean value for " + HEADLESS
            );
        }
    }
}
