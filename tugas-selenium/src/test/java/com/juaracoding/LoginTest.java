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

public class LoginTest {
    private WebDriver driver;
    private final String baseUrl = "https://www.saucedemo.com/";
    private Utils utils = new Utils();

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void initializeDriver() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @Test(priority = 1)
    public void testLoginSuccess() {
        initializeDriver();
        driver.get(baseUrl);

        WebElement username = driver.findElement(By.id("user-name"));
        WebElement password = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.id("login-button"));

        username.sendKeys("standard_user");
        password.sendKeys("secret_sauce");
        loginButton.click();
        utils.delay(3);

        WebElement inventoryContainer = driver.findElement(By.id("inventory_container"));
        Assert.assertTrue(inventoryContainer.isDisplayed(), "Inventory container should be visible after successful login");

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("inventory.html"), "After login user should land on inventory page");
    }

    @Test(priority = 2)
    public void testLoginInvalidPassword() {
        initializeDriver();
        driver.get(baseUrl);

        WebElement username = driver.findElement(By.id("user-name"));
        WebElement password = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.id("login-button"));

        username.sendKeys("standard_user");
        password.sendKeys("wrong_password");
        loginButton.click();
        utils.delay(3);

        WebElement errorMessage = driver.findElement(By.cssSelector("h3[data-test='error']"));
        Assert.assertTrue(errorMessage.isDisplayed(), "Error message should be displayed for wrong password");
        Assert.assertTrue(errorMessage.getText().contains("Username and password do not match"), "Expected invalid credentials message");
    }

    @Test(priority = 3)
    public void testLoginLockedOutUser() {
        initializeDriver();
        driver.get(baseUrl);

        WebElement username = driver.findElement(By.id("user-name"));
        WebElement password = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.id("login-button"));

        username.sendKeys("locked_out_user");
        password.sendKeys("secret_sauce");
        loginButton.click();
        utils.delay(3);

        WebElement errorMessage = driver.findElement(By.cssSelector("h3[data-test='error']"));
        Assert.assertTrue(errorMessage.isDisplayed(), "Error message should be displayed for locked out user");
        Assert.assertTrue(errorMessage.getText().contains("Sorry, this user has been locked out."), "Expected locked out message");
    }
}
