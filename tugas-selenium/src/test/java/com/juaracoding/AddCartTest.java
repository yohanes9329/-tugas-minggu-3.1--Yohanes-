package com.juaracoding;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import com.juaracoding.Utils.Utils;

import java.time.Duration;

public class AddCartTest {
    private WebDriver driver;
    private final String baseUrl = "https://www.saucedemo.com/";
    private final String username = "standard_user";
    private final String password = "secret_sauce";
    private Utils utils = new Utils();

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void login() {
        driver.get(baseUrl);
        WebElement userField = driver.findElement(By.id("user-name"));
        WebElement passField = driver.findElement(By.id("password"));
        WebElement loginBtn = driver.findElement(By.id("login-button"));

        userField.sendKeys(username);
        passField.sendKeys(password);
        loginBtn.click();

        WebElement inventoryContainer = driver.findElement(By.id("inventory_container"));
        Assert.assertTrue(inventoryContainer.isDisplayed(), "Should login successfully");
    }

    @Test(priority = 1)
    public void testAddSingleItemToCart() {
        login();

        WebElement addToCartBtn = driver.findElement(By.id("add-to-cart-sauce-labs-backpack"));
        addToCartBtn.click();
        utils.delay(2);

        WebElement cartBadge = driver.findElement(By.className("shopping_cart_badge"));
        Assert.assertEquals(cartBadge.getText(), "1", "Cart badge should show 1 item");

        utils.delay(2);
        WebElement cartLink = driver.findElement(By.className("shopping_cart_link"));
        cartLink.click();
        utils.delay(2);

        WebElement cartItem = driver.findElement(By.className("cart_item"));
        Assert.assertTrue(cartItem.isDisplayed(), "Item should be visible in cart");
        Assert.assertTrue(cartItem.getText().contains("Backpack"), "Cart item should contain product name");
    }

    @Test(priority = 2)
    public void testAddMultipleItemsToCart() {
        login();

        WebElement addBackpack = driver.findElement(By.id("add-to-cart-sauce-labs-backpack"));
        WebElement addBikeLight = driver.findElement(By.id("add-to-cart-sauce-labs-bike-light"));
        WebElement addBolt = driver.findElement(By.id("add-to-cart-sauce-labs-bolt-t-shirt"));

        addBackpack.click();
        utils.delay(2);
        addBikeLight.click();
        utils.delay(2);
        addBolt.click();
            utils.delay(2);

        WebElement cartBadge = driver.findElement(By.className("shopping_cart_badge"));
        Assert.assertEquals(cartBadge.getText(), "3");

        WebElement cartLink = driver.findElement(By.className("shopping_cart_link"));
        cartLink.click();
        utils.delay(2);

        java.util.List<WebElement> cartItems = driver.findElements(By.className("cart_item"));
        Assert.assertEquals(cartItems.size(), 3, "Cart should contain 3 items");
    }

    @Test(priority = 3)
    public void testRemoveItemFromCart() {
        login();

        WebElement addToCartBtn = driver.findElement(By.id("add-to-cart-sauce-labs-backpack"));
        addToCartBtn.click();

        WebElement cartBadge = driver.findElement(By.className("shopping_cart_badge"));
        Assert.assertEquals(cartBadge.getText(), "1", "Cart badge should show 1 item");

        WebElement cartLink = driver.findElement(By.className("shopping_cart_link"));
        cartLink.click();

        WebElement removeBtn = driver.findElement(By.id("remove-sauce-labs-backpack"));
        removeBtn.click();
            utils.delay(2);

        java.util.List<WebElement> cartItems = driver.findElements(By.className("cart_item"));
        Assert.assertEquals(cartItems.size(), 0, "Cart should be empty after removal");

        java.util.List<WebElement> badges = driver.findElements(By.className("shopping_cart_badge"));
        Assert.assertEquals(badges.size(), 0, "Cart badge should disappear when cart is empty");
    }

   
    }
