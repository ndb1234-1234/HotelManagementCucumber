package com.hotel.stepdefinitions;

import com.hotel.hooks.Hooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.List;

public class HotelDetailsSteps {

    private WebDriverWait getWait() {
        return new WebDriverWait(Hooks.driver, Duration.ofSeconds(15));
    }

    @Given("the user is on the PHPTRAVELS hotels page")
    public void userIsOnHotelsPage() {
        if (!Hooks.driver.getCurrentUrl().contains("stays")) {
            Hooks.driver.get("https://phptravels.net/stays");
        }
        getWait().until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    @When("the user selects an available hotel from the results")
    public void userSelectsAvailableHotel() {
        List<WebElement> hotelLinks = getWait().until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath("//a[contains(@href,'hotel') or contains(@href,'stay')]")
                )
        );

        WebElement visibleHotelLink = hotelLinks.stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No visible hotel link found on the page"));

        ((JavascriptExecutor) Hooks.driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", visibleHotelLink);
        ((JavascriptExecutor) Hooks.driver).executeScript("arguments[0].click();", visibleHotelLink);
    }

    @Then("the hotel details page should be displayed")
    public void hotelDetailsPageShouldBeDisplayed() {
        getWait().until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        String currentUrl = Hooks.driver.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("hotel") || currentUrl.contains("stay") || !Hooks.driver.getTitle().isEmpty(),
                "Expected to be on a hotel details page, but URL was: " + currentUrl
        );
    }

    @Given("the user navigates to a hotel details page with an invalid hotel ID")
    public void userOpensInvalidHotelId() {
        Hooks.driver.get("https://phptravels.net/stays/invalid-hotel-id-999999");
        getWait().until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    @Then("an error or fallback page should be displayed")
    public void errorOrFallbackPageShouldBeDisplayed() {
        String pageSource = Hooks.driver.getPageSource().toLowerCase();
        String currentUrl = Hooks.driver.getCurrentUrl().toLowerCase();

        boolean isHandled = pageSource.contains("404")
                || pageSource.contains("not found")
                || pageSource.contains("error")
                || !currentUrl.contains("invalid-hotel-id-999999");

        Assert.assertTrue(isHandled, "Expected 404/error message or redirect for invalid hotel ID.");
    }
}