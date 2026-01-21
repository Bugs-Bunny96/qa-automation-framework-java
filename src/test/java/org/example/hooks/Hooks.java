package org.example.hooks;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.ScreenshotType;
import io.cucumber.java.*;
import org.example.browser.BrowserFactory;
import org.example.config.ConfigManager;
import org.example.context.ScenarioContext;
import org.example.logging.LoggerWrapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Hooks {
    private static final LoggerWrapper logger = LoggerWrapper.get(Hooks.class);
    private static final Path VIDEO_DIR = Paths.get(ConfigManager.getInstance().videoDir());
    private static final Path LOG_FILE = Paths.get(ConfigManager.getInstance().logFile());
    private final boolean enableScreenshotAfterEachStep = ConfigManager.getInstance().enableScreenshotAfterEachStep();
    private final double screenshotTimeoutMs = ConfigManager.getInstance().screenshotTimeoutMs();
    private final int videoWidth = ConfigManager.getInstance().videoWidth();
    private final int videoHeight = ConfigManager.getInstance().videoHeight();
    private final boolean enableVideoRecording = ConfigManager.getInstance().enableVideoRecording();

    private static BrowserFactory browserFactory;
    private final ScenarioContext scenarioContext;

    public Hooks(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
    }

    private static boolean isUi(Scenario scenario) {
        return scenario.getSourceTagNames().contains("@ui");
    }

    @BeforeAll
    public static void beforeAll() {
        logger.info("Initializing BrowserFactory");
        browserFactory = BrowserFactory.getInstance();
    }

    @AfterAll
    public static void afterAll() {
        if (browserFactory != null) {
            logger.info("Shutting down BrowserFactory");
            browserFactory.close();
        }
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        logger.info("Starting scenario: {}", scenario.getName());

        if (!isUi(scenario)) {
            logger.debug("Scenario is not @ui - skipping UI context creation");
            return;
        }

        initUiContext();
    }

    @AfterStep
    public void afterStep(Scenario scenario) {
        if (!shouldCaptureFailedStepScreenshot(scenario)) {
            return;
        }
        captureAndAttachFailedStepScreenshot(scenario);
    }

    @After
    public void afterScenario(Scenario scenario) {
        logger.info("Finishing scenario: {} (status={})", scenario.getName(), scenario.getStatus());

        Page page = currentPage();

        attachVideoIfAvailable(scenario, page);
        attachLogFile(scenario);
        closeBrowserContextSafely();
        scenarioContext.clear();
        logger.debug("ScenarioContext cleared");
    }

    private Page currentPage() {
        return scenarioContext.getPage();
    }

    private void initUiContext() {
        logger.debug("Scenario marked as @ui - creating BrowserContext and Page");

        BrowserContext browserContext;
        if (enableVideoRecording) {
            Browser.NewContextOptions options = new Browser.NewContextOptions()
                    .setRecordVideoDir(VIDEO_DIR)
                    .setRecordVideoSize(videoWidth, videoHeight);
            browserContext = browserFactory.getNewContext(options);
            logger.debug("Video recording is ENABLED");
        } else {
            browserContext = browserFactory.getNewContext();
            logger.debug("Video recording is DISABLED");
        }

        scenarioContext.setBrowserContext(browserContext);
        scenarioContext.setPage(browserContext.newPage());
        logger.debug("BrowserContext and Page initialized");
    }

    private boolean shouldCaptureFailedStepScreenshot(Scenario scenario) {
        return isUi(scenario)
                && currentPage() != null
                && (enableScreenshotAfterEachStep || scenario.isFailed());
    }

    private void captureAndAttachFailedStepScreenshot(Scenario scenario) {
        Page page = currentPage();
        if (page == null) {
            return;
        }
        try {
            byte[] png = page.screenshot(new Page.ScreenshotOptions()
                    .setType(ScreenshotType.PNG)
                    .setTimeout(screenshotTimeoutMs));
            scenario.attach(png, "image/png", "Failed step screenshot");
            logger.info("Attached failed-step screenshot via @AfterStep");
        } catch (PlaywrightException e) {
            logger.error(e, "AfterStep screenshot failed");
        }
    }

    private void attachVideoIfAvailable(Scenario scenario, Page page) {
        if (page == null || page.video() == null) return;

        try {
            page.close();
            Path videoPath = page.video().path();
            if (Files.isReadable(videoPath)) {
                byte[] video = Files.readAllBytes(videoPath);
                String attachmentName = scenarioDisplayName(scenario) + " - video";
                scenario.attach(video, "video/webm", attachmentName);
                logger.info("Attached video: {}", videoPath);
            } else {
                logger.debug("Video not readable: {}", videoPath);
            }
        } catch (IOException | PlaywrightException e) {
            logger.error(e, "Video attachment failed");
        }
    }

    private void attachLogFile(Scenario scenario) {
        try {
            if (Files.exists(LOG_FILE)) {
                scenario.attach(Files.readAllBytes(LOG_FILE), "text/plain", "Framework log");
                logger.info("Attached log file: {}", LOG_FILE);
            } else {
                logger.debug("Log file not found: {}", LOG_FILE);
            }
        } catch (IOException e) {
            logger.error(e, "Failed to read log file: {}", LOG_FILE);
        }
    }

    private void closeBrowserContextSafely() {
        BrowserContext browserContext = scenarioContext.getBrowserContext();
        if (browserContext == null) return;
        try {
            logger.debug("Closing BrowserContext");
            browserContext.close();
        } catch (PlaywrightException e) {
            logger.error(e, "browserContext.close() failed");
        }
    }

    private String scenarioDisplayName(Scenario scenario) {
        return scenario.getName().replaceAll("[\\r\\n]+", " ").trim();
    }
}
