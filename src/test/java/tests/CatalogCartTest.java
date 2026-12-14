package tests;

import base.BaseTest;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CatalogPage;
import pages.LoginPage;

import java.time.Duration;
import java.util.List;

public class CatalogCartTest extends BaseTest {

    

    @Test(priority = 1, description = "TC_05 - Filter produk berdasarkan segmen aroma (Manis vs Segar)")
    public void testFilterProductsByScentSegment() {
        CatalogPage catalogPage = new CatalogPage(driver);
        catalogPage.open(BASE_URL);

        // Uji filter Aroma Manis
        catalogPage.filterBySweetScent();
        Assert.assertTrue(catalogPage.isScentFilterActive("Aroma Manis"),
                "Tombol filter 'Aroma Manis' seharusnya memiliki status active.");
        List<String> sweetProducts = catalogPage.getDisplayedProductNames();
        Assert.assertFalse(sweetProducts.isEmpty(),
                "Daftar produk untuk kategori Aroma Manis tidak boleh kosong.");

        // Uji filter Aroma Segar
        catalogPage.filterByFreshScent();
        Assert.assertTrue(catalogPage.isScentFilterActive("Aroma Segar"),
                "Tombol filter 'Aroma Segar' seharusnya memiliki status active.");
        List<String> freshProducts = catalogPage.getDisplayedProductNames();
        Assert.assertFalse(freshProducts.isEmpty(),
                "Daftar produk untuk kategori Aroma Segar tidak boleh kosong.");

        Assert.assertNotEquals(sweetProducts, freshProducts,
                "Produk hasil filter Aroma Manis dan Aroma Segar seharusnya berbeda.");
    }

    @Test(priority = 2, description = "TC_06 - Boundary Testing penambahan jumlah item melebihi batas stok tersedia (40 item)")
    public void testAddToCartExceedingStockBoundary() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);
        Assert.assertTrue(loginPage.isRedirectedAfterLogin(), "Login pelanggan harus berhasil sebelum uji keranjang.");

        CatalogPage catalogPage = new CatalogPage(driver);
        catalogPage.open(BASE_URL);

        int maxStock = catalogPage.getFirstAvailableProductStock();
        catalogPage.addFirstAvailableProductToCart();
        catalogPage.openCart(BASE_URL);

        try {
            // Tambah jumlah hingga mencapai batas maksimal stok (misal 40)
            int currentQty = catalogPage.getCartItemQuantity();
            while (currentQty < maxStock) {
                catalogPage.clickIncreaseQuantity();
                currentQty = catalogPage.getCartItemQuantity();
            }

            // Coba klik '+' satu kali lagi untuk menguji batas (maxStock + 1)
            catalogPage.clickIncreaseQuantity();
            int qtyAfterExceedAttempt = catalogPage.getCartItemQuantity();

            Assert.assertTrue(qtyAfterExceedAttempt <= maxStock,
                    "Jumlah item di keranjang (" + qtyAfterExceedAttempt + ") tidak boleh melebihi stok tersedia (" + maxStock + ").");
        } finally {
            // Bersihkan item keranjang agar database/sesi tetap bersih untuk eksekusi berikutnya
            catalogPage.openCart(BASE_URL);
            catalogPage.removeCartItemIfPresent();
        }
    }

    @Test(priority = 3, description = "TC_07 - Security Access Control mengakses halaman checkout tanpa sesi login")
    public void testUnauthorizedCheckoutAccessRedirectsToLogin() {
        driver.get(BASE_URL + CatalogPage.CHECKOUT_PATH);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        boolean redirectedToLogin = wait.until(ExpectedConditions.urlContains("/login"));

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(redirectedToLogin && loginPage.isLoginPageDisplayed(),
                "Pengguna tanpa sesi login harus otomatis dialihkan ke halaman /login saat mengakses /checkout.");
    }
}