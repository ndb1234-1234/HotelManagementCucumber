package com.hotel.stepdefinitions;

import com.hotel.hooks.Hooks;
import com.hotel.pages.BookingPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

public class RoomBookingSteps {

    private BookingPage getBookingPage() {
        WebDriver driver = Hooks.getDriver();
        if (driver == null) {
            throw new IllegalStateException("WebDriver is null. Ensure Hooks.@Before ran before the step.");
        }
        return new BookingPage(driver);
    }

    @Given("the user is logged into the Hotel Management application")
    public void userIsLoggedIntoHotelManagementApp() {
        getBookingPage().closeDemoNotice();
    }

    @And("the user navigates to the {string} page")
    public void userNavigatesToPage(String pageName) {
        getBookingPage().navigateToBookingPage();
    }

    @When("the user selects room type {string}")
    public void userSelectsRoomType(String roomType) {
        getBookingPage().selectRoomType(roomType);
    }

    @And("enters check-in date {string} and check-out date {string}")
    public void entersDates(String checkIn, String checkOut) {
        getBookingPage().enterDates(checkIn, checkOut);
    }

    @And("selects {string} guests")
    public void selectsGuests(String guests) {
        getBookingPage().selectGuests(guests);
    }

    @And("clicks on the {string} button")
    public void clicksButton(String buttonName) {
        if ("Search Availability".equalsIgnoreCase(buttonName)) {
            getBookingPage().clickSearch();
        } else if ("Confirm Booking".equalsIgnoreCase(buttonName)) {
            getBookingPage().confirmBooking();
        } else {
            throw new IllegalArgumentException("Unsupported button: " + buttonName);
        }
    }

    @Then("available rooms for {string} should be displayed")
    public void availableRoomsDisplayed(String roomType) {
        Assert.assertTrue(getBookingPage().areRoomsDisplayed(), "No rooms available for: " + roomType);
    }

    @When("the user selects the first available room")
    public void selectsFirstRoom() {
        getBookingPage().selectFirstAvailableRoom();
    }

    @And("confirms the booking")
    public void confirmsBooking() {
        getBookingPage().confirmBooking();
    }

    @Then("a booking confirmation message should be displayed")
    public void confirmationMessageDisplayed() {
        Assert.assertTrue(getBookingPage().isConfirmationDisplayed(), "Booking confirmation not displayed!");
    }

    @And("a unique booking reference ID should be generated")
    public void bookingRefIdGenerated() {
        String refId = getBookingPage().getBookingRefId();
        Assert.assertFalse(refId == null || refId.trim().isEmpty(), "Booking reference ID is empty!");
    }

    @Then("an error message {string} should be displayed")
    public void errorMessageDisplayed(String expectedError) {
        Assert.assertEquals(getBookingPage().getErrorMessage(), expectedError);
    }
}