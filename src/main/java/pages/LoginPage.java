package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;
import java.util.stream.Collectors;

public class LoginPage extends BasePage {

    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By submitButton = By.cssSelector("button[type='submit']");
    private final By registerLink = By.linkText("Buat Akun Baru");
    private final By pageHeading = By.cssSelector("h1.brand-title");
    private final By errorMessages = By.cssSelector(".alert-danger li, .text-danger");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitForVisible(pageHeading);
    }

    public void login(String email, String password) {
        type(emailInput, email);
        type(passwordInput, password);
        click(submitButton);
    }

    public void clickRegisterLink() {
        click(registerLink);
    }

    public boolean isLoginPageDisplayed() {
        return isDisplayed(pageHeading) && getText(pageHeading).equalsIgnoreCase("Selamat Datang");
    }

    public String getErrorMessageText() {
        waitForVisible(errorMessages);
        List<WebElement> errors = driver.findElements(errorMessages);
        return errors.stream()
                .map(e -> e.getText().trim())
                .filter(text -> !text.isEmpty())
                .collect(Collectors.joining(" | "));
    }

    public boolean isRedirectedAfterLogin() {
        return wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
    }
}