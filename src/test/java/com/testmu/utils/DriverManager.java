package com.testmu.utils;

import com.testmu.config.ConfigManager;
import com.testmu.config.FrameworkConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.github.bonigarcia.wdm.config.WebDriverManagerException;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Thread-safe WebDriver factory using ThreadLocal.
 * Supports Chrome, Firefox, and Edge.
 */
public class DriverManager {

    private static final Logger logger = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final FrameworkConfig config = ConfigManager.getConfig();
    private static final String EDGE_VERSION = "148.0.3967.83";
    private static final String EDGE_BINARY = "C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe";
    private static final String FIREFOX_BINARY = "C:/Program Files/Mozilla Firefox/firefox.exe";

    private DriverManager() {}

    public static WebDriver getDriver() {
        if (driverThreadLocal.get() == null) {
            initDriver(config.browser());
        }
        return driverThreadLocal.get();
    }

    public static void initDriver(String browser) {
        logger.info("Initializing {} driver | headless={}", browser, config.headless());
        WebDriver driver;

        switch (browser.toLowerCase()) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions foxOpts = new FirefoxOptions();
                foxOpts.setBinary(FIREFOX_BINARY);
                if (config.headless()) foxOpts.addArguments("-headless");
                driver = new FirefoxDriver(foxOpts);
                break;

            case "edge":
                String edgeDriverPath = ensureEdgeDriver();
                System.setProperty("webdriver.edge.driver", edgeDriverPath);
                EdgeOptions edgeOpts = new EdgeOptions();
                edgeOpts.setBinary(EDGE_BINARY);
                if (config.headless()) edgeOpts.addArguments("--headless=new");
                edgeOpts.addArguments(
                    "--no-sandbox",
                    "--disable-dev-shm-usage",
                    "--disable-gpu",
                    "--window-size=1920,1080",
                    "--disable-extensions",
                    "--disable-infobars"
                );
                driver = new EdgeDriver(edgeOpts);
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOpts = new ChromeOptions();
                if (config.headless()) {
                    chromeOpts.addArguments("--headless=new");
                }
                chromeOpts.addArguments(
                    "--no-sandbox",
                    "--disable-dev-shm-usage",
                    "--disable-gpu",
                    "--window-size=1920,1080",
                    "--disable-extensions",
                    "--disable-infobars"
                );
                driver = new ChromeDriver(chromeOpts);
                break;
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.implicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.pageLoadTimeout()));
        driver.manage().window().maximize();
        driverThreadLocal.set(driver);
        logger.info("Driver initialized successfully.");
    }

    private static String ensureEdgeDriver() {
        Path driverPath = Paths.get(System.getProperty("user.home"), ".cache", "selenium", "msedgedriver", "win64", EDGE_VERSION, "msedgedriver.exe");
        if (Files.exists(driverPath)) {
            logger.info("Using cached Edge driver: {}", driverPath);
            return driverPath.toString();
        }

        try {
            Path cacheDir = driverPath.getParent();
            Files.createDirectories(cacheDir);
            Path zipPath = cacheDir.resolve("edgedriver_win64.zip");
            String downloadUrl = "https://msedgedriver.microsoft.com/" + EDGE_VERSION + "/edgedriver_win64.zip";
            logger.info("Downloading Edge driver from {}", downloadUrl);
            FileUtils.copyURLToFile(new URL(downloadUrl), zipPath.toFile());

            try (ZipInputStream zipInputStream = new ZipInputStream(Files.newInputStream(zipPath))) {
                ZipEntry entry;
                while ((entry = zipInputStream.getNextEntry()) != null) {
                    if (entry.getName().endsWith("msedgedriver.exe")) {
                        Files.copy(zipInputStream, driverPath, StandardCopyOption.REPLACE_EXISTING);
                        break;
                    }
                }
            }

            if (!Files.exists(driverPath)) {
                throw new IOException("Edge driver executable was not found in downloaded archive");
            }

            logger.info("Downloaded and extracted Edge driver to {}", driverPath);
            return driverPath.toString();
        } catch (IOException ioException) {
            logger.warn("Direct Edge driver download failed, falling back to WebDriverManager: {}", ioException.getMessage());
            try {
                WebDriverManager.edgedriver().setup();
                return System.getProperty("webdriver.edge.driver");
            } catch (WebDriverManagerException wdmException) {
                throw new RuntimeException("Unable to initialize Edge driver", wdmException);
            }
        }
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            logger.info("Quitting driver.");
            driver.quit();
            driverThreadLocal.remove();
        }
    }
}
