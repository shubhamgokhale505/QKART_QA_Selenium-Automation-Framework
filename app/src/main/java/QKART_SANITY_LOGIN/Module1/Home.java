package QKART_SANITY_LOGIN.Module1;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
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
            System.out.println("PerformLogout - before click - Current URL: " + driver.getCurrentUrl());

        WebElement logout_button = null;

        // Prefer a button with visible text "Logout"
        try {
            logout_button = driver.findElement(By.xpath("//button[normalize-space(.)='Logout' or contains(normalize-space(.),'Logout')]"));
        } catch (Exception e) {
            try {
                logout_button = driver.findElement(By.linkText("Logout"));
            } catch (Exception e2) {
                // final fallback - original className
                try {
                    logout_button = driver.findElement(By.className("MuiButton-text"));
                } catch (Exception e3) {
                    System.out.println("PerformLogout - Logout button not found by any locator.");
                    return false;
                }
            }
        }
            logout_button.click();

            // Wait for Logout to Complete
            Thread.sleep(3000);

            return true;
        } catch (Exception e) {
            // Error while logout
            return false;
        }
    }

}
