package QKART_SANITY_LOGIN.Module1;

import org.checkerframework.common.value.qual.EnsuresMinLenIf;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class Home {
    RemoteWebDriver driver;
    String url = "https://crio-qkart-frontend-qa.vercel.app";

    public Home(RemoteWebDriver driver) {
        this.driver = driver;
    }

    public void navigateToHome() {
        if (!this.driver.getCurrentUrl().equals(this.url)) {
            this.driver.get(this.url);
        }
    }

    public Boolean PerformLogout() throws InterruptedException {
        try {
            // Find and click on the Logout Button
            WebElement logout_button = driver.findElement(By.className("MuiButton-text"));
            logout_button.click();

            // SLEEP_STMT_10: Wait for Logout to complete
            // Wait for Logout to Complete
            Thread.sleep(3000);

            return true;
        } catch (Exception e) {
            // Error while logout
            return false;
        }
    }

    /*
     * Returns Boolean if searching for the given product name occurs without any errors
     */
    public Boolean searchForProduct(String product) {
        try {
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 03: MILESTONE 1
            // Clear the contents of the search box and Enter the product name in the search
            // box
            WebElement searchBox = driver.findElement(
                    By.xpath("(//input[@placeholder='Search for items/categories'])[1]"));
            searchBox.click();
            searchBox.sendKeys(product);
            // Thread.sleep(4000);

            WebDriverWait wait = new WebDriverWait(driver, 4);
            wait.until(driver -> {

                List<WebElement> searchResults = driver
                        .findElements(By.xpath("//div[@class='MuiCardContent-root css-1qw96cp']"));


                List<WebElement> noResultsMessage =
                        driver.findElements(By.xpath("//h4[text()=' No products found ']"));


                return (searchResults.size() > 0 || noResultsMessage.size() > 0);
            });
            return true;
        } catch (Exception e) {
            System.out.println("Error while searching for a product: " + e.getMessage());
            return false;
        }
    }

    /*
     * Returns Array of Web Elements that are search results and return the same
     */
    public List<WebElement> getSearchResults() {
        List<WebElement> searchResults = new ArrayList<WebElement>() {};
        try {
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 03: MILESTONE 1
            // Find all webelements corresponding to the card content section of each of
            // search results
            searchResults = driver
                    .findElements(By.xpath("//div[@class='MuiCardContent-root css-1qw96cp']"));



            return searchResults;
        } catch (Exception e) {
            System.out.println("There were no search results: " + e.getMessage());
            return searchResults;

        }
    }

    /*
     * Returns Boolean based on if the "No products found" text is displayed
     */
    public Boolean isNoResultFound() {
        Boolean status = false;
        try {
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 03: MILESTONE 1
            // Check the presence of "No products found" text in the web page. Assign status
            // = true if the element is *displayed* else set status = false
            WebElement noProductFound =
                    driver.findElement(By.xpath("//h4[text()=' No products found ']"));
            status = noProductFound.isDisplayed();



            return status;
        } catch (Exception e) {
            return status;
        }
    }

    /*
     * Return Boolean if add product to cart is successful
     */
    public Boolean addProductToCart(String productName) {
        try {
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 05: MILESTONE 4
            /*
             * Iterate through each product on the page to find the WebElement corresponding to the
             * matching productName
             * 
             * Click on the "ADD TO CART" button for that element
             * 
             * Return true if these operations succeeds
             */
            List<WebElement> productTitleElements = driver.findElements(
                    By.xpath("//p[@class='MuiTypography-root MuiTypography-body1 css-yg30e6']"));
            List<WebElement> addToCartElements =
                    driver.findElements(By.xpath("//button[text()='Add to cart']"));
            for (int i = 0; i < productTitleElements.size(); i++) {
                WebElement titleElement = productTitleElements.get(i);
                String title = titleElement.getText();
                if (title.equals(productName)) {
                    WebElement addToCartButton = addToCartElements.get(i);
                    addToCartButton.click();
                    Thread.sleep(3000);
                    return true;

                }
            }
            System.out.println("Unable to find the given product");
            return false;
        } catch (Exception e) {
            System.out.println("Exception while performing add to cart: " + e.getMessage());
            return false;
        }
    }

    /*
     * Return Boolean denoting the status of clicking on the checkout button
     */
    public Boolean clickCheckout() {
        Boolean status = false;
        try {
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 05: MILESTONE 4
            // Find and click on the the Checkout button
            WebElement checkOutButton = driver.findElement(By.xpath("//button[text()='Checkout']"));
            checkOutButton.click();

            return status;
        } catch (Exception e) {
            System.out.println("Exception while clicking on Checkout: " + e.getMessage());
            return status;
        }
    }

    /*
     * Return Boolean denoting the status of change quantity of product in cart operation
     */
    public Boolean changeProductQuantityinCart(String productName, int quantity) {
        try {
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 06: MILESTONE 5

            // Find the item on the cart with the matching productName

            // Increment or decrement the quantity of the matching product until the current
            // quantity is reached (Note: Keep a look out when then input quantity is 0,
            // here we need to remove the item completely from the cart)
            List<WebElement> parentWebElements =
                    driver.findElements(By.xpath("//div[@class='MuiBox-root css-1gjj37g']"));
            for (WebElement parentElement : parentWebElements) {
                WebElement titleElement = parentElement.findElement(By.xpath("./div[1]"));
                String title = titleElement.getText();

                if (title.equals(productName)) {
                    while (true) {
                        WebElement quantityElement =
                                parentElement.findElement(By.xpath("./div[2]/div[1]/div"));
                        String actualQuantityText = quantityElement.getText();

                        int actualQuantity = Integer.parseInt(actualQuantityText);
                        if (quantity > actualQuantity) {
                            WebElement plusButton = parentElement
                                    .findElement(By.xpath("./div[2]/div[1]/button[2]"));
                            plusButton.click();

                            // REMOVED: Thread.sleep(5000);
                            // REMOVED: SLEEP_STMT_11

                            // NEW CODE: Wait for quantity to be updated after clicking plus button
                            int expectedQuantity = actualQuantity + 1;
                            WebDriverWait wait = new WebDriverWait(driver, 5);
                            wait.until(driver -> {
                                WebElement updatedQuantityElement =
                                        parentElement.findElement(By.xpath("./div[2]/div[1]/div"));
                                String updatedQuantityText = updatedQuantityElement.getText();
                                int updatedQuantity = Integer.parseInt(updatedQuantityText);
                                return updatedQuantity == expectedQuantity;
                            });

                        } else if (quantity < actualQuantity) {
                            WebElement minusButton = parentElement
                                    .findElement(By.xpath("./div[2]/div[1]/button[1]"));
                            minusButton.click();

                            // REMOVED: Thread.sleep(5000);
                            // REMOVED: SLEEP_STMT_11

                            // NEW CODE: Wait for quantity to be updated after clicking minus button
                            int expectedQuantity = actualQuantity - 1;
                            WebDriverWait wait = new WebDriverWait(driver, 5);

                            // Special handling when quantity becomes 0 (item removed from cart)
                            if (expectedQuantity == 0) {
                                wait.until(driver -> {
                                    List<WebElement> remainingItems = driver.findElements(
                                            By.xpath("//div[@class='MuiBox-root css-1gjj37g']"));
                                    // Check if the item is removed from the cart
                                    for (WebElement item : remainingItems) {
                                        WebElement itemTitle =
                                                item.findElement(By.xpath("./div[1]"));
                                        if (itemTitle.getText().equals(productName)) {
                                            return false; // Item still exists
                                        }
                                    }
                                    return true; // Item removed successfully
                                });
                            } else {
                                wait.until(driver -> {
                                    WebElement updatedQuantityElement = parentElement
                                            .findElement(By.xpath("./div[2]/div[1]/div"));
                                    String updatedQuantityText = updatedQuantityElement.getText();
                                    int updatedQuantity = Integer.parseInt(updatedQuantityText);
                                    return updatedQuantity == expectedQuantity;
                                });
                            }

                        } else if (quantity == actualQuantity) {
                            break;
                        }
                    }
                }
            }
            return true;
        } catch (Exception e) {
            if (quantity == 0)
                return true;
            System.out.println("exception occurred when updating cart: " + e.getMessage());
            return false;
        }
    }

    /*
     * Return Boolean denoting if the cart contains items as expected
     */
    public Boolean verifyCartContents(List<String> expectedCartContents) {
        try {
            WebElement cartParent = driver.findElement(By.className("cart"));
            List<WebElement> cartContents = cartParent.findElements(By.className("css-zgtx0t"));

            ArrayList<String> actualCartContents = new ArrayList<String>() {};
            for (WebElement cartItem : cartContents) {
                actualCartContents.add(
                        cartItem.findElement(By.className("css-1gjj37g")).getText().split("\n")[0]);
            }

            for (String expected : expectedCartContents) {
                if (!actualCartContents.contains(expected)) {
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            System.out.println("Exception while verifying cart contents: " + e.getMessage());
            return false;
        }
    }
}
