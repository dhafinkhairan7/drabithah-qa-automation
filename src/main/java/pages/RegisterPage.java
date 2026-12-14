package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;
import java.util.stream.Collectors;

public class RegisterPage extends BasePage {

    private final By nameInput = By.name("name");
    private final By usernameInput = By.name("username");
    private final By emailInput = By.name("email");
    private final By passwordInput = By.id("password");
    private final By confirmPasswordInput = By.id("password_confirmation");
    private final By passwordCheckmark = By.id("passwordCheckmark");
    private final By submitButton = By.cssSelector("button[type='submit']");
    private final By pageHeading = By.cssSelector("h1.brand-title");
    private final By errorMessages = By.cssSelector(".alert-danger li, .text-danger");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/register");
        waitForVisible(pageHeading);
    }

    public void register(String name, String username, String email, String password, String confirmPassword) {
        type(nameInput, name);
        type(usernameInput, username);
        type(emailInput, email);
        type(passwordInput, password);
        type(confirmPasswordInput, confirmPassword);
        click(submitButton);
    }

    public boolean isPasswordRuleCheckmarkVisible() {
        WebElement checkmark = driver.findElement(passwordCheckmark);
        return checkmark.isDisplayed();
    }

    public String getErrorMessageText() {
        waitForVisible(errorMessages);
        List<WebElement> errors = driver.findElements(errorMessages);
        return errors.stream()
                .map(e -> e.getText().trim())
                .filter(text -> !text.isEmpty())
                .collect(Collectors.joining(" | "));
    }

    public boolean isRedirectedAfterRegister() {
        return wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/register")));
    }
}