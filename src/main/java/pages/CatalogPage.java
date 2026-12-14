package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;
import java.util.stream.Collectors;

public class CatalogPage extends BasePage {

    // Sesuaikan path URL jika di routes/web.php menggunakan nama berbeda (misal: /keranjang)
    public static final String CATALOG_PATH = "/produk";
    public static final String CART_PATH = "/keranjang";
    public static final String CHECKOUT_PATH = "/checkout";

    // Filter Segmen Aroma
    private final By allScentFilter = By.linkText("Semua Aroma");
    private final By sweetScentFilter = By.linkText("Aroma Manis");
    private final By freshScentFilter = By.linkText("Aroma Segar");

    // Elemen Kartu Produk di Katalog
    private final By productCards = By.cssSelector(".product-card");
    private final By productTitles = By.cssSelector(".product-card .product-title");
    private final By productStockLabel = By.cssSelector(".card-body span.fw-bold");
    private final By addToCartButton = By.cssSelector("button[title='Tambah ke Keranjang']");

    // Elemen Halaman Keranjang (cart.blade.php)
    private final By cartQuantityInput = By.cssSelector("table tbody input.form-control[readonly]");
    private final By increaseQtyButton = By.cssSelector("button[name='action'][value='increase']");
    private final By removeItemButton = By.cssSelector("button[name='action'][value='remove']");
    private final By errorNotification = By.cssSelector(".toast-error, .alert-danger");

    public CatalogPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + CATALOG_PATH);
        waitForVisible(allScentFilter);
    }

    public void openCart(String baseUrl) {
        driver.get(baseUrl + CART_PATH);
    }

    public void filterBySweetScent() {
        click(sweetScentFilter);
        wait.until(ExpectedConditions.urlContains("kategori_utama=Manis"));
    }

    public void filterByFreshScent() {
        click(freshScentFilter);
        wait.until(ExpectedConditions.urlContains("kategori_utama=Segar"));
    }

    public boolean isScentFilterActive(String filterLinkText) {
        WebElement filterBtn = waitForVisible(By.linkText(filterLinkText));
        String classes = filterBtn.getAttribute("class");
        return classes != null && classes.contains("active");
    }

    public List<String> getDisplayedProductNames() {
        waitForVisible(productTitles);
        return driver.findElements(productTitles).stream()
                .map(e -> e.getText().trim())
                .filter(text -> !text.isEmpty())
                .collect(Collectors.toList());
    }

    public int getFirstAvailableProductStock() {
        waitForVisible(productCards);
        List<WebElement> cards = driver.findElements(productCards);
        for (WebElement card : cards) {
            String stockText = card.findElement(productStockLabel).getText().trim();
            int stock = Integer.parseInt(stockText);
            if (stock > 0) {
                return stock;
            }
        }
        throw new IllegalStateException("Tidak ada produk dengan stok > 0 di halaman katalog.");
    }

    public void addFirstAvailableProductToCart() {
        waitForVisible(productCards);
        List<WebElement> cards = driver.findElements(productCards);
        Actions actions = new Actions(driver);
        JavascriptExecutor js = (JavascriptExecutor) driver;

        for (WebElement card : cards) {
            int stock = Integer.parseInt(card.findElement(productStockLabel).getText().trim());
            if (stock > 0) {
                // Gulir kartu ke tengah layar agar tidak terpotong batas bawah browser
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", card);
                actions.moveToElement(card).perform();

                WebElement addBtn = card.findElement(addToCartButton);
                js.executeScript("arguments[0].click();", addBtn);
                return;
            }
        }
        throw new IllegalStateException("Gagal menambahkan produk: semua stok habis.");
    }
    

    public int getCartItemQuantity() {
        WebElement qtyInput = waitForVisible(cartQuantityInput);
        String val = qtyInput.getAttribute("value");
        return Integer.parseInt(val != null ? val.trim() : "0");
    }

    public void clickIncreaseQuantity() {
        click(increaseQtyButton);
    }

    public void removeCartItemIfPresent() {
        List<WebElement> removeBtns = driver.findElements(removeItemButton);
        if (!removeBtns.isEmpty()) {
            removeBtns.get(0).click();
        }
    }

    public boolean isErrorNotificationDisplayed() {
        return !driver.findElements(errorNotification).isEmpty();
    }
}