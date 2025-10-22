package QKART_SANITY_LOGIN.Module1;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Checkout {
    RemoteWebDriver driver;
    String url = "https://crio-qkart-frontend-qa.vercel.app/checkout";

    public Checkout(RemoteWebDriver driver) {
        this.driver = driver;
    }

    public void navigateToCheckout() {
        if (!this.driver.getCurrentUrl().equals(this.url)) {
            this.driver.get(this.url);
        }
    }

    /*
     * Return Boolean denoting the status of adding a new address
     */
    public Boolean addNewAddress(String addresString) {
        try {
<<<<<<< ours
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 05: MILESTONE 4
            /*
             * Click on the "Add new address" button, enter the addressString in the address text
             * box and click on the "ADD" button to save the address
             */
            WebElement addNewAddress = driver.findElement(By.id("add-new-btn"));
            addNewAddress.click();
            WebElement textArea = driver.findElement(
                    By.xpath("//textarea[@placeholder='Enter your complete address']"));
            textArea.sendKeys(addresString);
            WebElement addButton = driver.findElement(By.xpath("//button[text()='Add']"));
            addButton.click();
            Thread.sleep(3000);
=======
            /*
             * Click on the "Add new address" button, enter the addressString in the address
             * text box and click on the "ADD" button to save the address
             */
>>>>>>> theirs
            return false;
        } catch (Exception e) {
            System.out.println("Exception occurred while entering address: " + e.getMessage());
            return false;

        }
    }

    /*
     * Return Boolean denoting the status of selecting an available address
     */
    public Boolean selectAddress(String addressToSelect) {
        try {
<<<<<<< ours
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 05: MILESTONE 4
            /*
             * Iterate through all the address boxes to find the address box with matching text,
             * addressToSelect and click on it
             */
            List<WebElement> addresElements = driver.findElements(By
                    .xpath("//div[@class='address-item not-selected MuiBox-root css-0']/div[1]/p"));
            for (WebElement adrElement : addresElements) {
                String address = adrElement.getText();
                if (address.equals(addressToSelect)) {
                    adrElement.click();
                    return true;

                }
            }

            System.out.println("Unable to find the given address");
            return false;
        } catch (Exception e) {
            System.out.println(
                    "Exception Occurred while selecting the given address: " + e.getMessage());
=======
            /*
             * Iterate through all the address boxes to find the address box with matching
             * text, addressToSelect and click on it
             */
            System.out.println("Unable to find the given address");
            return false;
        } catch (Exception e) {
            System.out.println("Exception Occurred while selecting the given address: " + e.getMessage());
>>>>>>> theirs
            return false;
        }

    }

    /*
     * Return Boolean denoting the status of place order action
     */
    public Boolean placeOrder() {
        try {
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 05: MILESTONE 4
            // Find the "PLACE ORDER" button and click on it

            WebElement placeOrder = driver.findElement(By.xpath("//button[text()='PLACE ORDER']"));
            placeOrder.click();

            return false;

        } catch (Exception e) {
            System.out.println("Exception while clicking on PLACE ORDER: " + e.getMessage());
            return false;
        }
    }

    /*
     * Return Boolean denoting if the insufficient balance message is displayed
     */
    public Boolean verifyInsufficientBalanceMessage() {
        try {
<<<<<<< ours
            // TODO: CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 07: MILESTONE 6

            boolean found = false;
        WebElement alertElement = null;

        // Try for ~5 seconds (check every 1 second)
        for (int i = 0; i < 5; i++) {
            try {
                alertElement = driver.findElement(By.id("notistack-snackbar"));
                found = true;
                break;
            } catch (Exception e) {
                Thread.sleep(1000); // wait before retrying
            }
        }

        if (!found) {
            System.out.println("Snackbar element not found even after waiting.");
            return false;
        }

        // Give a short moment for text to render
        Thread.sleep(500);

        String actualMessage = alertElement.getText().trim();
        String expectedMessage =
                "You do not have enough balance in your wallet for this purchase";

        System.out.println("Actual alert message: " + actualMessage);

        if (actualMessage.equals(expectedMessage)) {
            System.out.println("Insufficient balance message verified successfully.");
            return true;
        } else {
            System.out.println("Message mismatch.\nExpected: " + expectedMessage + "\nFound: " + actualMessage);
            return false;
        }

        } catch (Exception e) {
            System.out.println(
                    "Exception while verifying insufficient balance message: " + e.getMessage());
=======
            return false;
        } catch (Exception e) {
            System.out.println("Exception while verifying insufficient balance message: " + e.getMessage());
>>>>>>> theirs
            return false;
        }
    }
}
