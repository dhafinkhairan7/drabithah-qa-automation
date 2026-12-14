package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.RegisterPage;

public class AuthTest extends BaseTest {

    

    @Test(priority = 1, description = "TC_01 - Login berhasil dengan kredensial User (Pelanggan) valid")
    public void testLoginValidCredentials() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);

        Assert.assertTrue(loginPage.isRedirectedAfterLogin(),
                "User seharusnya diarahkan keluar dari halaman /login setelah berhasil masuk.");
    }

    @Test(priority = 2, description = "TC_02 - Login gagal ketika password salah")
    public void testLoginInvalidPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login(VALID_EMAIL, "WrongPassword!999");

        String errorMsg = loginPage.getErrorMessageText();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Pesan error validasi seharusnya muncul saat password salah.");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
                "User harus tetap berada di halaman /login.");
    }

    @Test(priority = 3, description = "TC_03 - Registrasi gagal menggunakan email yang sudah terdaftar")
    public void testRegisterDuplicateEmail() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);

        String uniqueSuffix = String.valueOf(System.currentTimeMillis()).substring(8);
        registerPage.register(
                "QA Tester Duplicate",
                "qatester" + uniqueSuffix,
                VALID_EMAIL,
                "ValidPass@123",
                "ValidPass@123"
        );

        String errorMsg = registerPage.getErrorMessageText();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Pesan error duplikasi email seharusnya ditampilkan.");
        Assert.assertTrue(driver.getCurrentUrl().contains("/register"),
                "Registrasi duplikat harus tetap tertahan di halaman /register.");
    }

    @Test(priority = 4, description = "TC_04 - Registrasi gagal saat password tidak memenuhi aturan kompleksitas")
    public void testRegisterWeakPassword() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);

        String uniqueSuffix = String.valueOf(System.currentTimeMillis()).substring(7);
        registerPage.register(
                "QA Weak Password",
                "weakuser" + uniqueSuffix,
                "weak" + uniqueSuffix + "@test.com",
                "password123",
                "password123"
        );

        Assert.assertFalse(registerPage.isPasswordRuleCheckmarkVisible(),
                "Indikator centang hijau password harus tetap tersembunyi untuk password lemah.");
        String errorMsg = registerPage.getErrorMessageText();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Pesan error kompleksitas password seharusnya muncul setelah submit.");
    }
}