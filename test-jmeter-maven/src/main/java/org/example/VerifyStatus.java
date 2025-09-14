package org.example;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.nio.file.Paths;

public class VerifyStatus {
    public static void main(String[] args){
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );
            Page page = browser.newPage();
            page.navigate("https://www.qatarairways.com/en-us/homepage.html");
            page.waitForLoadState(LoadState.NETWORKIDLE);
            // Accept cookies if the consent button appears
            page.getByLabel("Accept all").click();
            System.out.println("cookies allowed");
            page.locator("#mat-input-3").fill("JFK");
            page.locator("span.mat-option-text:has-text(' John F Kennedy International Airport')").first().click();



            page.locator("#mat-input-4").fill("DEL");
            page.locator("span.mat-option-text:has-text('Delhi')").first().click();

// Wait for the date input to be visible, then fill the date
            //page.locator("#dpFromDate").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
// Select only the editable input (not readonly)
            page.locator("input#dpFromDate:not([readonly])").fill("26 Sep 2025");
            page.locator("div.ngb-dp-month-name:has-text('September 2025')").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            page.locator("input#dpFromDate:not([readonly])").press("Tab");
            //add a wait after tab operation
            page.waitForCondition(() ->
                    page.locator("input#dpFromDate:not([readonly])").inputValue().equals("26 Sep 2025")
            );
            if (page.locator("input#dpFromDate:not([readonly])").inputValue().equals("26 Sep 2025")) {
                System.out.println("updated date");
            } else {
                System.out.println("not updated");
            }

            page.locator("input#dpToDate:not([readonly])").fill("28 Oct 2025");
            page.waitForTimeout(2000);
            page.locator("input#dpToDate:not([readonly])").press("Tab");
            page.waitForTimeout(2000);
            System.out.println("Departure date filled and Tab pressed");
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(Paths.get("search-results.png")));



            System.out.println("Departure date filled");




            System.out.println("Delhi selected from autocomplete");
            browser.close();
        }
    }

}
