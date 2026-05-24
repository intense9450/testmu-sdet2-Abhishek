import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.nio.file.*;
import java.util.*;

public class Inspect {
    public static void main(String[] args) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        WebDriver driver = new ChromeDriver(options);
        try {
            String[] urls = {"https://reqres.in/login", "https://app.reqres.in/", "https://demo.reqres.in"};
            for (String url : urls) {
                driver.get(url);
                System.out.println("=== URL=" + url + " => " + driver.getCurrentUrl() + " ===");
                System.out.println("TITLE=" + driver.getTitle());
                String pageSource = driver.getPageSource();
                String lower = pageSource.toLowerCase(Locale.ROOT);
                System.out.println("HAS_EMAIL=" + lower.contains("email"));
                System.out.println("HAS_PASSWORD=" + lower.contains("password"));
                System.out.println("HAS_LOGIN=" + lower.contains("login"));
                System.out.println("HAS_DATA_TESTID=" + lower.contains("data-testid"));
                List<WebElement> inputs = driver.findElements(By.tagName("input"));
                System.out.println("INPUT_COUNT=" + inputs.size());
                for (int i = 0; i < inputs.size(); i++) {
                    WebElement e = inputs.get(i);
                    System.out.println("INPUT " + i + " type=" + e.getAttribute("type") + " name=" + e.getAttribute("name") + " id=" + e.getAttribute("id") + " placeholder=" + e.getAttribute("placeholder") + " aria-label=" + e.getAttribute("aria-label") + " value=" + e.getAttribute("value"));
                }
                List<WebElement> buttons = driver.findElements(By.tagName("button"));
                System.out.println("BUTTON_COUNT=" + buttons.size());
                for (int i = 0; i < buttons.size(); i++) {
                    WebElement e = buttons.get(i);
                    System.out.println("BUTTON " + i + " text=" + e.getText() + " type=" + e.getAttribute("type") + " id=" + e.getAttribute("id") + " aria-label=" + e.getAttribute("aria-label"));
                }
                if (url.equals("https://demo.reqres.in")) {
                    inputs.get(0).sendKeys("demo@example.com");
                    buttons.get(0).click();
                    Thread.sleep(2000);
                    String afterRequest = driver.findElement(By.tagName("body")).getText().replace("\n", " | ");
                    System.out.println("AFTER_REQUEST_BODY=" + afterRequest.substring(0, Math.min(1200, afterRequest.length())));
                }
                if (url.equals("https://reqres.in/login") || url.equals("https://app.reqres.in/")) {
                    String innerHtml = (String) ((JavascriptExecutor) driver).executeScript("return document.body.innerHTML;");
                    System.out.println("BODY_INNER_HTML=" + innerHtml.substring(0, Math.min(1200, innerHtml.length())));
                }
                String bodyText = driver.findElement(By.tagName("body")).getText().replace("\n", " | ");
                System.out.println("BODY_TEXT=" + bodyText.substring(0, Math.min(800, bodyText.length())));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }
}
