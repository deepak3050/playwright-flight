package org.example;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;


public class VerifyStatus {
    public static void main(String[] args){
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );
            Page page = browser.newPage();
            page.navigate("https://www.qatarairways.com/en-us/homepage.html");
            // Accept cookies if the consent button appears
            page.waitForSelector("a#cookie-accept-all");
            page.click("a#cookie-accept-all");
            page.wait(3000);
            page.locator("#mat-input-3").fill("JFK");
            page.getByText("New York, United States of AmericaJohn F Kennedy International Airport", new Page.GetByTextOptions().setExact(true)).click();

            page.locator("#mat-input-4").click();
            page.locator("#mat-input-4").fill("DEL");
            page.getByText("Indira Gandhi International Airport", new Page.GetByTextOptions().setExact(true)).click();
            page.getByText("16", new Page.GetByTextOptions().setExact(true)).first().click();
            page.getByText("26").nth(3).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Search")).click();

            browser.close();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
