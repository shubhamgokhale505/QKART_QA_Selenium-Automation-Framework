package QKART_TESTNG;

import QKART_TESTNG.pages.Checkout;
import QKART_TESTNG.pages.Home;
import QKART_TESTNG.pages.Login;
import QKART_TESTNG.pages.Register;
import QKART_TESTNG.pages.SearchResult;

import static org.testng.Assert.*;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.BrowserType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;


@Listeners(QKART_TESTNG.ListenerClass.class)
public class QKART_Tests {

        static RemoteWebDriver driver;
        public static String lastGeneratedUserName;

        @BeforeSuite(alwaysRun = true)
        public static void createDriver() throws MalformedURLException {
                // Launch Browser using Zalenium
                final DesiredCapabilities capabilities = new DesiredCapabilities();
                capabilities.setBrowserName(BrowserType.CHROME);
                driver = new RemoteWebDriver(new URL("http://localhost:8082/wd/hub"), capabilities);
                System.out.println("createDriver()");
        }

        /*
         * Testcase01: Verify registration happens correctly
         */
        @Test(priority = 1, description = "Verify registration happens correctly",
                        groups = {"Sanity_test"})
        @Parameters({"TC1_Username", "TC1_Password"})
        public void TestCase01(@Optional("testUser") String username,
                        @Optional("abc@123") String password) throws InterruptedException {
                // Visit the Registration page and register a new user
                Register registration = new Register(driver);
                registration.navigateToRegisterPage();
                Boolean registrationStatus = registration.registerUser(username, password, true);
                assertTrue(registrationStatus, "Failed to register new user");

                // Save the last generated username
                lastGeneratedUserName = registration.lastGeneratedUsername;

                // Visit the login page and login with the previously registered user
                Login login = new Login(driver);
                login.navigateToLoginPage();
                Boolean loginStatus = login.PerformLogin(lastGeneratedUserName, password);
                assertTrue(loginStatus, "Failed to login with registered user");

                // Visit the home page and log out the logged in user
                Home home = new Home(driver);
                Boolean logoutStatus = home.PerformLogout();
                assertTrue(logoutStatus, "Failed to logout user");
        }

        @Test(priority = 2, description = "Verify re-registering an already registered user fails",
                        groups = {"Sanity_test"})
        public void TestCase02() throws InterruptedException {
                // Visit the Registration page and register a new user
                Register registration = new Register(driver);
                registration.navigateToRegisterPage();
                Boolean firstRegistration = registration.registerUser("testUser", "abc@123", true);
                assertTrue(firstRegistration, "First registration should succeed");

                // Save the last generated username
                lastGeneratedUserName = registration.lastGeneratedUsername;

                // Try to register again with the same username
                registration.navigateToRegisterPage();
                Boolean secondRegistration =
                                registration.registerUser(lastGeneratedUserName, "abc@123", false);

                // Verify duplicate registration fails
                assertFalse(secondRegistration, "Duplicate registration should fail");
        }

        @Test(priority = 3, description = "Verify the functionality of search text box",
                        groups = {"Sanity_test"})
        public void TestCase03() throws InterruptedException {
                Home homePage = new Home(driver);
                homePage.navigateToHome();

                Boolean searchStatus = homePage.searchForProduct("YONEX");
                Assert.assertTrue(searchStatus, "Unable to search for given product");

                List<WebElement> searchResults = homePage.getSearchResults();

                for (WebElement webElement : searchResults) {
                        SearchResult resultelement = new SearchResult(webElement);
                        String elementText = resultelement.getTitleofResult();
                        Assert.assertTrue(elementText.toUpperCase().contains("YONEX"),
                                        "Search result does not contain 'YONEX': " + elementText);
                }
        }

        @Test(priority = 4,
                        description = "Verify the existence of size chart for certain items and validate contents of size chart",
                        groups = {"Regression_test"})
        public void TestCase04() throws InterruptedException {

                // Visit home page
                Home homePage = new Home(driver);
                homePage.navigateToHome();

                // Search for product and get card content element of search results
                Boolean searchStatus = homePage.searchForProduct("Running Shoes");
                assertTrue(searchStatus, "Unable to search for 'Running Shoes'");

                List<WebElement> searchResults = homePage.getSearchResults();
                assertTrue(searchResults.size() > 0, "No search results found for 'Running Shoes'");

                // Create expected values
                List<String> expectedTableHeaders =
                                Arrays.asList("Size", "UK/INDIA", "EU", "HEEL TO TOE");
                List<List<String>> expectedTableBody =
                                Arrays.asList(Arrays.asList("6", "6", "40", "9.8"),
                                                Arrays.asList("7", "7", "41", "10.2"),
                                                Arrays.asList("8", "8", "42", "10.6"),
                                                Arrays.asList("9", "9", "43", "11"),
                                                Arrays.asList("10", "10", "44", "11.5"),
                                                Arrays.asList("11", "11", "45", "12.2"),
                                                Arrays.asList("12", "12", "46", "12.6"));

                // Verify size chart presence and content for each search result
                for (WebElement webElement : searchResults) {
                        SearchResult result = new SearchResult(webElement);

                        // Verify size chart link exists
                        assertTrue(result.verifySizeChartExists(),
                                        "Size Chart Link does not exist for product");

                        // Verify size dropdown exists
                        Boolean dropdownExists = result.verifyExistenceofSizeDropdown(driver);
                        assertTrue(dropdownExists, "Size dropdown does not exist");

                        // Open the size chart
                        Boolean sizeChartOpened = result.openSizechart();
                        assertTrue(sizeChartOpened, "Failed to open Size Chart");

                        // Verify size chart contents match expected values
                        Boolean contentsValid = result.validateSizeChartContents(
                                        expectedTableHeaders, expectedTableBody, driver);
                        assertTrue(contentsValid,
                                        "Size Chart contents do not match expected values");

                        // Close the size chart modal
                        Boolean sizeChartClosed = result.closeSizeChart(driver);
                        assertTrue(sizeChartClosed, "Failed to close Size Chart");
                }
        }

        @Test(priority = 5,
                        description = "Verify that a new user can add multiple products in to the cart and Checkout",
                        groups = {"Sanity_test"})
        @Parameters({"TC5_ProductNameToSearchFor", "TC5_ProductNameToSearchFor2",
                        "TC5_AddressDetails"})
        public void TestCase05(@Optional("YONEX Smash Badminton Racquet") String product1,
                        @Optional("Tan Leatherette Weekender Duffle") String product2,
                        @Optional("Addr line 1 addr Line 2 addr line 3") String address)
                        throws InterruptedException {
                Register registration = new Register(driver);
                registration.navigateToRegisterPage();
                Boolean registrationStatus = registration.registerUser("testUser", "abc@123", true);
                Assert.assertTrue(registrationStatus, "Failed to register new user");

                lastGeneratedUserName = registration.lastGeneratedUsername;

                Login login = new Login(driver);
                login.navigateToLoginPage();
                Boolean loginStatus = login.PerformLogin(lastGeneratedUserName, "abc@123");
                Assert.assertTrue(loginStatus, "User login failed");

                Home homePage = new Home(driver);
                homePage.navigateToHome();

                Boolean searchStatus1 = homePage.searchForProduct("YONEX");
                Assert.assertTrue(searchStatus1, "Failed to search for YONEX");
                Boolean addProduct1 = homePage.addProductToCart(product1);
                Assert.assertTrue(addProduct1, "Failed to add YONEX Racquet to cart");

                Boolean searchStatus2 = homePage.searchForProduct("Tan");
                Assert.assertTrue(searchStatus2, "Failed to search for Tan");
                Boolean addProduct2 = homePage.addProductToCart(product2);
                Assert.assertTrue(addProduct2, "Failed to add Tan Duffle to cart");

                homePage.clickCheckout();

                Checkout checkoutPage = new Checkout(driver);
                Boolean addressAdded = checkoutPage.addNewAddress(address);
                Assert.assertTrue(addressAdded, "Failed to add new address");

                Boolean addressSelected = checkoutPage.selectAddress(address);
                Assert.assertTrue(addressSelected, "Failed to select address");

                Boolean orderPlaced = checkoutPage.placeOrder();
                Assert.assertTrue(orderPlaced, "Failed to place order");

                WebDriverWait wait = new WebDriverWait(driver, 30);
                wait.until(ExpectedConditions
                                .urlToBe("https://crio-qkart-frontend-qa.vercel.app/thanks"));

                String currentUrl = driver.getCurrentUrl();
                Assert.assertTrue(currentUrl.endsWith("/thanks"),
                                "Order was not successful - not redirected to thanks page");

                homePage.navigateToHome();
                Boolean logoutStatus = homePage.PerformLogout();
                Assert.assertTrue(logoutStatus, "Failed to logout user");
        }

        @Test(priority = 6, description = "Verify that the contents of the cart can be edited",
                        groups = {"Regression_test"})
        @Parameters({"TC6_ProductNameToSearch1", "TC6_ProductNameToSearch2"})
        public void TestCase06(@Optional("Xtend Smart Watch") String product1,
                        @Optional("Yarine Floor Lamp") String product2)
                        throws InterruptedException {
                Home homePage = new Home(driver);
                Register registration = new Register(driver);
                Login login = new Login(driver);

                registration.navigateToRegisterPage();
                Boolean registrationStatus = registration.registerUser("testUser", "abc@123", true);
                Assert.assertTrue(registrationStatus, "User registration failed");
                lastGeneratedUserName = registration.lastGeneratedUsername;

                login.navigateToLoginPage();
                Boolean loginStatus = login.PerformLogin(lastGeneratedUserName, "abc@123");
                Assert.assertTrue(loginStatus, "User login failed");

                homePage.navigateToHome();
                Boolean searchStatus1 = homePage.searchForProduct("Xtend");
                Assert.assertTrue(searchStatus1, "Search for Xtend product failed");
                homePage.addProductToCart(product1);

                Boolean searchStatus2 = homePage.searchForProduct("Yarine");
                Assert.assertTrue(searchStatus2, "Search for Yarine product failed");
                homePage.addProductToCart(product2);

                homePage.changeProductQuantityinCart(product1, 2);
                homePage.changeProductQuantityinCart(product2, 0);
                homePage.changeProductQuantityinCart(product1, 1);

                homePage.clickCheckout();

                Checkout checkoutPage = new Checkout(driver);
                checkoutPage.addNewAddress("Addr line 1 addr Line 2 addr line 3");
                checkoutPage.selectAddress("Addr line 1 addr Line 2 addr line 3");
                checkoutPage.placeOrder();

                try {
                        WebDriverWait wait = new WebDriverWait(driver, 30);
                        wait.until(ExpectedConditions.urlToBe(
                                        "https://crio-qkart-frontend-qa.vercel.app/thanks"));
                } catch (TimeoutException e) {
                        Assert.fail("Error while placing order: " + e.getMessage());
                }

                Assert.assertTrue(driver.getCurrentUrl().endsWith("/thanks"),
                                "Order placement failed - URL does not end with /thanks");

                homePage.navigateToHome();
                homePage.PerformLogout();
        }

        @Test(priority = 7,
                        description = "Verify that insufficient balance error is thrown when the wallet balance is not enough",
                        groups = {"Regression_test"})
        @Parameters({"TC7_ProductName", "TC7_Qty"})
        public void TestCase07(@Optional("Stylecon 9 Seater RHS Sofa Set ") String productName,
                        @Optional("60") int quantity) throws InterruptedException {
                Register registration = new Register(driver);
                registration.navigateToRegisterPage();
                Boolean registrationStatus = registration.registerUser("testUser", "abc@123", true);
                Assert.assertTrue(registrationStatus, "User registration failed");
                lastGeneratedUserName = registration.lastGeneratedUsername;

                Login login = new Login(driver);
                login.navigateToLoginPage();
                Boolean loginStatus = login.PerformLogin(lastGeneratedUserName, "abc@123");
                Assert.assertTrue(loginStatus, "User login failed");

                Home homePage = new Home(driver);
                homePage.navigateToHome();
                Boolean searchStatus = homePage.searchForProduct("Stylecon");
                Assert.assertTrue(searchStatus, "Search for Stylecon product failed");
                homePage.addProductToCart(productName);

                homePage.changeProductQuantityinCart(productName, quantity);

                homePage.clickCheckout();

                Checkout checkoutPage = new Checkout(driver);
                checkoutPage.addNewAddress("Addr line 1 addr Line 2 addr line 3");
                checkoutPage.selectAddress("Addr line 1 addr Line 2 addr line 3");

                checkoutPage.placeOrder();
                Thread.sleep(3000);

                Boolean insufficientBalanceStatus = checkoutPage.verifyInsufficientBalanceMessage();
                Assert.assertTrue(insufficientBalanceStatus,
                                "Insufficient balance error message was not displayed");
        }

        @Test(priority = 8,
                        description = "Verify that a product added to a cart is available when a new tab is added",
                        groups = {"Regression_test"})
        public void TestCase08() throws InterruptedException {
                Register registration = new Register(driver);
                registration.navigateToRegisterPage();
                Boolean registrationStatus = registration.registerUser("testUser", "abc@123", true);
                Assert.assertTrue(registrationStatus, "User registration failed");
                lastGeneratedUserName = registration.lastGeneratedUsername;

                Login login = new Login(driver);
                login.navigateToLoginPage();
                Boolean loginStatus = login.PerformLogin(lastGeneratedUserName, "abc@123");
                Assert.assertTrue(loginStatus, "User login failed");

                Home homePage = new Home(driver);
                homePage.navigateToHome();

                Boolean searchStatus = homePage.searchForProduct("YONEX");
                Assert.assertTrue(searchStatus, "Search for YONEX product failed");
                homePage.addProductToCart("YONEX Smash Badminton Racquet");

                String currentURL = driver.getCurrentUrl();

                driver.findElement(By.linkText("Privacy policy")).click();
                Set<String> handles = driver.getWindowHandles();
                driver.switchTo().window(handles.toArray(new String[handles.size()])[1]);

                driver.get(currentURL);
                Thread.sleep(2000);

                List<String> expectedResult = Arrays.asList("YONEX Smash Badminton Racquet");
                Boolean cartVerificationStatus = homePage.verifyCartContents(expectedResult);
                Assert.assertTrue(cartVerificationStatus,
                                "Cart contents verification failed in new tab");

                driver.close();
                driver.switchTo().window(handles.toArray(new String[handles.size()])[0]);
        }

        @Test(priority = 9,
                        description = "Verify that privacy policy and about us links are working fine",
                        groups = {"Regression_test"})
        public void TestCase09() throws InterruptedException {
                Register registration = new Register(driver);
                registration.navigateToRegisterPage();
                Boolean registrationStatus = registration.registerUser("testUser", "abc@123", true);
                Assert.assertTrue(registrationStatus, "User registration failed");
                lastGeneratedUserName = registration.lastGeneratedUsername;

                Login login = new Login(driver);
                login.navigateToLoginPage();
                Boolean loginStatus = login.PerformLogin(lastGeneratedUserName, "abc@123");
                Assert.assertTrue(loginStatus, "User login failed");

                Home homePage = new Home(driver);
                homePage.navigateToHome();

                String basePageURL = driver.getCurrentUrl();

                driver.findElement(By.linkText("Privacy policy")).click();
                Boolean urlUnchanged = driver.getCurrentUrl().equals(basePageURL);
                Assert.assertTrue(urlUnchanged,
                                "Parent page URL changed on privacy policy link click");

                Set<String> handles = driver.getWindowHandles();
                driver.switchTo().window(handles.toArray(new String[handles.size()])[1]);
                WebElement PrivacyPolicyHeading =
                                driver.findElement(By.xpath("//*[@id=\"root\"]/div/div[2]/h2"));
                Boolean privacyPolicyHeadingStatus =
                                PrivacyPolicyHeading.getText().equals("Privacy Policy");
                Assert.assertTrue(privacyPolicyHeadingStatus,
                                "Privacy Policy page heading verification failed");

                driver.switchTo().window(handles.toArray(new String[handles.size()])[0]);
                driver.findElement(By.linkText("Terms of Service")).click();

                handles = driver.getWindowHandles();
                driver.switchTo().window(handles.toArray(new String[handles.size()])[2]);
                WebElement TOSHeading =
                                driver.findElement(By.xpath("//*[@id=\"root\"]/div/div[2]/h2"));
                Boolean tosHeadingStatus = TOSHeading.getText().equals("Terms of Service");
                Assert.assertTrue(tosHeadingStatus,
                                "Terms of Service page heading verification failed");

                driver.close();
                driver.switchTo().window(handles.toArray(new String[handles.size()])[1]).close();
                driver.switchTo().window(handles.toArray(new String[handles.size()])[0]);
        }

        @Test(priority = 10, description = "Verify that the contact us dialog works fine",
                        groups = {"Regression_test"})
        public void TestCase10() throws InterruptedException {
                Home homePage = new Home(driver);
                homePage.navigateToHome();

                driver.findElement(By.xpath("//*[text()='Contact us']")).click();

                WebElement name = driver.findElement(By.xpath("//input[@placeholder='Name']"));
                name.sendKeys("crio user");
                WebElement email = driver.findElement(By.xpath("//input[@placeholder='Email']"));
                email.sendKeys("criouser@gmail.com");
                WebElement message =
                                driver.findElement(By.xpath("//input[@placeholder='Message']"));
                message.sendKeys("Testing the contact us page");

                WebElement contactUs = driver.findElement(By.xpath(
                                "/html/body/div[2]/div[3]/div/section/div/div/div/form/div/div/div[4]/div/button"));

                contactUs.click();

                WebDriverWait wait = new WebDriverWait(driver, 30);
                wait.until(ExpectedConditions.invisibilityOf(contactUs));
        }

        @Test(priority = 11,
                        description = "Ensure that the Advertisement Links on the QKART page are clickable",
                        groups = {"Sanity_test"})
        public void TestCase11() throws InterruptedException {
                Register registration = new Register(driver);
                registration.navigateToRegisterPage();
                Boolean registrationStatus = registration.registerUser("testUser", "abc@123", true);
                Assert.assertTrue(registrationStatus, "User registration failed");
                lastGeneratedUserName = registration.lastGeneratedUsername;

                Login login = new Login(driver);
                login.navigateToLoginPage();
                Boolean loginStatus = login.PerformLogin(lastGeneratedUserName, "abc@123");
                Assert.assertTrue(loginStatus, "User login failed");

                Home homePage = new Home(driver);
                homePage.navigateToHome();

                Boolean searchStatus = homePage.searchForProduct("YONEX Smash Badminton Racquet");
                Assert.assertTrue(searchStatus, "Search for YONEX product failed");
                homePage.addProductToCart("YONEX Smash Badminton Racquet");
                homePage.changeProductQuantityinCart("YONEX Smash Badminton Racquet", 1);
                homePage.clickCheckout();

                Checkout checkoutPage = new Checkout(driver);
                checkoutPage.addNewAddress("Addr line 1  addr Line 2  addr line 3");
                checkoutPage.selectAddress("Addr line 1  addr Line 2  addr line 3");
                checkoutPage.placeOrder();
                Thread.sleep(3000);

                String currentURL = driver.getCurrentUrl();

                List<WebElement> Advertisements = driver.findElements(By.xpath("//iframe"));
                Boolean advertisementCountStatus = Advertisements.size() == 3;
                Assert.assertTrue(advertisementCountStatus,
                                "Expected 3 advertisements but found " + Advertisements.size());

                WebElement Advertisement1 = driver.findElement(
                                By.xpath("//*[@id=\"root\"]/div/div[2]/div/iframe[1]"));
                driver.switchTo().frame(Advertisement1);
                driver.findElement(By.xpath("//button[text()='Buy Now']")).click();
                driver.switchTo().parentFrame();

                Boolean ad1ClickableStatus = !driver.getCurrentUrl().equals(currentURL);
                Assert.assertTrue(ad1ClickableStatus, "Advertisement 1 is not clickable");

                driver.get(currentURL);
                Thread.sleep(3000);

                WebElement Advertisement2 = driver.findElement(
                                By.xpath("//*[@id=\"root\"]/div/div[2]/div/iframe[2]"));
                driver.switchTo().frame(Advertisement2);
                driver.findElement(By.xpath("//button[text()='Buy Now']")).click();
                driver.switchTo().parentFrame();

                Boolean ad2ClickableStatus = !driver.getCurrentUrl().equals(currentURL);
                Assert.assertTrue(ad2ClickableStatus, "Advertisement 2 is not clickable");
        }


        @AfterSuite(alwaysRun = true)
        public static void quitDriver() {
                System.out.println("quit()");
                driver.quit();
        }

        public static void logStatus(String type, String message, String status) {

                System.out.println(String.format("%s |  %s  |  %s | %s",
                                String.valueOf(java.time.LocalDateTime.now()), type, message,
                                status));
        }

        public static void takeScreenshot(WebDriver driver, String screenshotType,
                        String description) {
                try {
                        File theDir = new File("/screenshots");
                        if (!theDir.exists()) {
                                theDir.mkdirs();
                        }
                        String timestamp = String.valueOf(java.time.LocalDateTime.now());
                        String fileName = String.format("screenshot_%s_%s_%s.png", timestamp,
                                        screenshotType, description);
                        TakesScreenshot scrShot = ((TakesScreenshot) driver);
                        File SrcFile = scrShot.getScreenshotAs(OutputType.FILE);
                        File DestFile = new File("screenshots/" + fileName);
                        FileUtils.copyFile(SrcFile, DestFile);
                } catch (Exception e) {
                        e.printStackTrace();
                }
        }
}

