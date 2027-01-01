
package com.hotel.stepdefinitions;

import com.hotel.hooks.Hooks;
import com.hotel.pages.BookingPage;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

public class HotelSearchSteps {

    BookingPage bookingPage;


    @Given("user is on the hotel booking page")
    public void userIsOnHotelBookingPage() {

        String currentUrl = Hooks.driver.getCurrentUrl();

        if (!currentUrl.contains("/stays")) {
            throw new AssertionError(
                    "Hotel booking page was not opened");
        }

        bookingPage = new BookingPage(Hooks.driver);

        // Close demo notice for both positive and negative scenarios
        bookingPage.closeDemoNotice();

        System.out.println(
                "Hotel booking page verified");
    }


    @When("user enters destination {string}")
    public void userEntersDestination(String destination) {

        bookingPage.enterDestination(destination);

        System.out.println(
                "Destination entered: " + destination);
    }


    @When("user enters check-in date {string}")
    public void userEntersCheckInDate(String date) {

        bookingPage.selectDate("checkin_date", date);

        System.out.println(
                "Check-in date selected: " + date);
    }


    @When("user enters check-out date {string}")
    public void userEntersCheckOutDate(String date) {

        bookingPage.selectDate("checkout_date", date);

        System.out.println(
                "Check-out date selected: " + date);
    }


    @When("user clicks the search button")
    public void userClicksSearchButton() {

        bookingPage.clickSearchButton();

        System.out.println(
                "Search button clicked");
    }


    @Then("hotel search results should be displayed")
    public void hotelSearchResultsShouldBeDisplayed() {

        bookingPage.verifySearchResults();

        System.out.println(
                "Hotel search results verification completed");
    }


    @Then("destination validation message should be displayed")
    public void destinationValidationMessageShouldBeDisplayed() {

        bookingPage.verifyDestinationValidationMessage();

        System.out.println(
                "Negative hotel search scenario passed");
    }
}
