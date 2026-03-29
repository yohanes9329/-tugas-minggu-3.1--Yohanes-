package com.juaracoding;

import com.juaracoding.Utils.Utils;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class CheckoutTest {
    private WebDriver driver;
    private final String baseUrl = "https://www.saucedemo.com/";
    private final String username = "standard_user";
    private final String password = "secret_sauce";
    private final Utils utils = new Utils();

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    private void initializeDriver() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    private void loginAndOpenCheckout() {
        initializeDriver();
        driver.get(baseUrl);
        utils.delay(1);

        driver.findElement(By.id("user-name")).sendKeys(username);
        utils.delay(1);
        driver.findElement(By.id("password")).sendKeys(password);
        utils.delay(1);
        driver.findElement(By.id("login-button")).click();
        utils.delay(1);

        Assert.assertTrue(driver.findElement(By.id("inventory_container")).isDisplayed(),
                "Inventory page should be displayed after login");

        driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();
        utils.delay(1);
        driver.findElement(By.className("shopping_cart_link")).click();
        utils.delay(1);

        Assert.assertTrue(driver.findElement(By.id("cart_contents_container")).isDisplayed(),
                "Cart page should be displayed before checkout");

        driver.findElement(By.id("checkout")).click();
        utils.delay(1);

        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-one.html"),
                "User should land on checkout step one page");
    }

    private void fillCheckoutInformation(String firstName, String lastName, String postalCode) {
        WebElement firstNameField = driver.findElement(By.id("first-name"));
        WebElement lastNameField = driver.findElement(By.id("last-name"));
        WebElement postalCodeField = driver.findElement(By.id("postal-code"));

        firstNameField.clear();
        lastNameField.clear();
        postalCodeField.clear();

        if (firstName != null && !firstName.isEmpty()) {
            firstNameField.sendKeys(firstName);
            utils.delay(1);
        }
        if (lastName != null && !lastName.isEmpty()) {
            lastNameField.sendKeys(lastName);
            utils.delay(1);
        }
        if (postalCode != null && !postalCode.isEmpty()) {
            postalCodeField.sendKeys(postalCode);
            utils.delay(1);
        }
    }

    // ===================== POSITIVE TEST =====================

    @Test(priority = 1)
    public void testCheckoutSuccess() {
        loginAndOpenCheckout();
        fillCheckoutInformation("Yohanes", "Tester", "12345");

        driver.findElement(By.id("continue")).click();
        utils.delay(1);

        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-two.html"),
                "User should go to checkout overview page");
        Assert.assertTrue(driver.findElement(By.className("summary_info")).isDisplayed(),
                "Checkout overview information should be visible");

        driver.findElement(By.id("finish")).click();
        utils.delay(1);

        WebElement completeHeader = driver.findElement(By.className("complete-header"));
        Assert.assertTrue(completeHeader.isDisplayed(),
                "Checkout completion message should be visible");
        Assert.assertEquals(completeHeader.getText(), "Thank you for your order!",
                "Successful checkout should display confirmation message");
    }

    @Test(priority = 2)
    public void testCheckoutOverviewDisplayed() {
        loginAndOpenCheckout();
        fillCheckoutInformation("Yohanes", "Tester", "12345");

        driver.findElement(By.id("continue")).click();
        utils.delay(1);

        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-two.html"),
                "User should be on checkout overview page");

        // validasi item summary tampil
        Assert.assertTrue(driver.findElement(By.className("cart_item")).isDisplayed(),
                "Cart item should be visible in checkout overview");

        // validasi total price tampil
        Assert.assertTrue(driver.findElement(By.className("summary_total_label")).isDisplayed(),
                "Total price label should be visible");
    }

    @Test(priority = 3)
    public void testCheckoutCancelFromStepOne() {
        loginAndOpenCheckout();

        driver.findElement(By.id("cancel")).click();
        utils.delay(1);

        Assert.assertTrue(driver.getCurrentUrl().contains("cart.html"),
                "User should return to cart page after cancel on step one");
        Assert.assertTrue(driver.findElement(By.id("cart_contents_container")).isDisplayed(),
                "Cart page should be displayed after cancel");
    }

    @Test(priority = 4)
    public void testCheckoutCancelFromStepTwo() {
        loginAndOpenCheckout();
        fillCheckoutInformation("Yohanes", "Tester", "12345");

        driver.findElement(By.id("continue")).click();
        utils.delay(1);

        driver.findElement(By.id("cancel")).click();
        utils.delay(1);

        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"),
                "User should return to inventory page after cancel on step two");
    }

    // ===================== NEGATIVE TEST =====================

    @Test(priority = 5)
    public void testCheckoutFailedWhenFirstNameEmpty() {
        loginAndOpenCheckout();
        fillCheckoutInformation("", "Tester", "12345");

        driver.findElement(By.id("continue")).click();
        utils.delay(1);

        WebElement errorMessage = driver.findElement(By.cssSelector("h3[data-test='error']"));
        Assert.assertTrue(errorMessage.isDisplayed(),
                "Error message should be displayed when first name is empty");
        Assert.assertTrue(errorMessage.getText().contains("First Name is required"),
                "Expected first name validation message");
        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-one.html"),
                "User should stay on checkout step one page");
    }

    @Test(priority = 6)
    public void testCheckoutFailedWhenLastNameEmpty() {
        loginAndOpenCheckout();
        fillCheckoutInformation("Yohanes", "", "12345");

        driver.findElement(By.id("continue")).click();
        utils.delay(1);

        WebElement errorMessage = driver.findElement(By.cssSelector("h3[data-test='error']"));
        Assert.assertTrue(errorMessage.isDisplayed(),
                "Error message should be displayed when last name is empty");
        Assert.assertTrue(errorMessage.getText().contains("Last Name is required"),
                "Expected last name validation message");
        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-one.html"),
                "User should stay on checkout step one page");
    }

    @Test(priority = 7)
    public void testCheckoutFailedWhenPostalCodeEmpty() {
        loginAndOpenCheckout();
        fillCheckoutInformation("Yohanes", "Tester", "");

        driver.findElement(By.id("continue")).click();
        utils.delay(1);

        WebElement errorMessage = driver.findElement(By.cssSelector("h3[data-test='error']"));
        Assert.assertTrue(errorMessage.isDisplayed(),
                "Error message should be displayed when postal code is empty");
        Assert.assertTrue(errorMessage.getText().contains("Postal Code is required"),
                "Expected postal code validation message");
        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-one.html"),
                "User should stay on checkout step one page");
    }

    @Test(priority = 8)
    public void testCheckoutFailedWhenAllFieldsEmpty() {
        loginAndOpenCheckout();
        fillCheckoutInformation("", "", "");

        driver.findElement(By.id("continue")).click();
        utils.delay(1);

        WebElement errorMessage = driver.findElement(By.cssSelector("h3[data-test='error']"));
        Assert.assertTrue(errorMessage.isDisplayed(),
                "Error message should be displayed when all fields are empty");
        Assert.assertTrue(errorMessage.getText().contains("First Name is required"),
                "Expected first name validation message when all fields empty");
        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-one.html"),
                "User should stay on checkout step one page");
    }
}