package playwrightexam.kubernets;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.microsoft.playwright.*;
public class AppTest {
@Test
public void loginTest() {

    Playwright playwright = Playwright.create();

    try {

        Browser browser = playwright.chromium().launch(
            new BrowserType.LaunchOptions()
                .setHeadless(true)
        );

        try {
            Page page = browser.newPage();

            page.navigate("https://www.saucedemo.com/");

            page.locator("#user-name").fill("standard_user");

            page.locator("#password").fill("secret_sauce");

            page.locator("#login-button").click();

            String title = page.locator(".title").textContent();

            Assert.assertEquals(title.trim(), "Products");

            System.out.println("Login Successful!");

        } finally {
            browser.close();
        }

    } finally {
        playwright.close();
    }

}
}