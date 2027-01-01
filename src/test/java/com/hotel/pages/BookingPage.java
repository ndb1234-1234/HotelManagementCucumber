package com.hotel.pages;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BookingPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Demo notice
    private final By demoButton = By.id("acknowledgeDemoWarning");
    private final By demoModal = By.id("demoWarningModal");

    // Destination
    private final By destinationBox = By.id("st_dest_trigger");
    private final By destinationInput = By.id("st_dest_input");
    private final By resultRows = By.cssSelector("#st_dest_panel [data-row]");

    // Calendar
    private final By openCalendar = By.cssSelector(".datepicker:not(.hidden):not(.is-leaving)");

    // Search button
    private final By searchButton = By.cssSelector("button.search-btn");

    // Negative scenario validation message
    private final By destinationValidationMessage =
            By.xpath("//*[normalize-space()='Please select a destination!']");

    // Room booking locators (update to match PHPTRAVELS DOM)
    private final By roomBookingLink = By.linkText("Room Booking");
    private final By roomTypeDropdown = By.id("roomType");
    private final By guestCountDropdown = By.id("guestCount");
    private final By availableRoomsList = By.cssSelector(".room-card");
    private final By firstRoomSelectBtn = By.cssSelector(".room-card .book-now-btn");
    private final By confirmBookingBtn = By.id("confirmBooking");
    private final By confirmationMsg = By.id("bookingConfirmation");
    private final By bookingRefId = By.id("bookingRefId");
    private final By errorAlert = By.cssSelector(".error-alert");

    public BookingPage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver cannot be null");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    // Close demo notice
    public void closeDemoNotice() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(demoButton))
                    .click();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(demoModal));
            System.out.println("Demo notice closed");
        } catch (TimeoutException e) {
            if (driver.findElements(demoModal).stream().anyMatch(WebElement::isDisplayed)) {
                throw e;
            }
            System.out.println("Demo notice did not appear");
        }
    }

    // Enter and select destination
    public void enterDestination(String city) {
        wait.until(ExpectedConditions.elementToBeClickable(destinationBox)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(destinationInput)).sendKeys(city);

        wait.until(d -> {
            for (WebElement row : d.findElements(resultRows)) {
                if (row.isDisplayed()
                        && row.findElement(By.cssSelector("span.font-semibold"))
                        .getText()
                        .trim()
                        .equalsIgnoreCase(city)) {
                    row.click();
                    return true;
                }
            }
            return false;
        });

        System.out.println("Destination selected: " + city);
    }

    // Select check-in or check-out date
    // inputName: checkin_date or checkout_date
    // Date format: dd-MM-yyyy
    public void selectDate(String inputName, String date) {
        LocalDate target = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        String month = target.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));
        String day = String.valueOf(target.getDayOfMonth());

        By input = By.name(inputName);

        WebElement calendar = driver.findElements(openCalendar)
                .stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElse(null);

        if (calendar == null) {
            wait.until(ExpectedConditions.elementToBeClickable(input)).click();
            calendar = wait.until(d -> d.findElements(openCalendar)
                    .stream()
                    .filter(WebElement::isDisplayed)
                    .findFirst()
                    .orElse(null));
        }

        if (calendar == null) {
            throw new AssertionError("Calendar did not open for: " + inputName);
        }

        By title = By.cssSelector(".datepicker-days th.switch");
        By next = By.cssSelector(".datepicker-days th.next");

        boolean monthFound = false;
        for (int i = 0; i < 24; i++) {
            String displayedMonth = calendar.findElement(title).getText().trim();
            if (displayedMonth.equalsIgnoreCase(month)) {
                monthFound = true;
                break;
            }
            calendar.findElement(next).click();
        }

        if (!monthFound) {
            throw new AssertionError("Could not find calendar month: " + month);
        }

        calendar.findElements(
                        By.cssSelector(".datepicker-days div.day:not(.old):not(.new):not(.disabled)"))
                .stream()
                .filter(cell -> cell.getText().trim().equals(day))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Date not available: " + date))
                .click();

        String expectedValue = target.format(DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH));
        wait.until(ExpectedConditions.attributeToBe(input, "value", expectedValue));

        System.out.println(inputName + " selected: " + date);
    }

    // Click Search button
    public void clickSearchButton() {
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
        System.out.println("Search button clicked");
    }

    // Verify successful search results
    public void verifySearchResults() {
        wait.until(ExpectedConditions.urlMatches(".*\\/stays\\/[^/]+/\\d{2}-\\d{2}-\\d{4}/.*"));
        System.out.println("Search results page opened");
    }

    // Verify destination validation message
    public void verifyDestinationValidationMessage() {
        WebElement message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(destinationValidationMessage));

        if (!message.isDisplayed()) {
            throw new AssertionError("Destination validation message was not displayed");
        }

        System.out.println("Destination validation verified: " + message.getText());
    }

    // --- Room Booking methods ---

    public void navigateToBookingPage() {
        if (!driver.findElements(roomBookingLink).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(roomBookingLink)).click();
        }
    }

    public void selectRoomType(String roomType) {
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(roomTypeDropdown));
        new Select(dropdown).selectByVisibleText(roomType);
    }

    public void enterDates(String checkIn, String checkOut) {
        DateTimeFormatter inputFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter appFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        selectDate("checkin_date", LocalDate.parse(checkIn, inputFmt).format(appFmt));
        selectDate("checkout_date", LocalDate.parse(checkOut, inputFmt).format(appFmt));
    }

    public void selectGuests(String guests) {
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(guestCountDropdown));
        new Select(dropdown).selectByVisibleText(guests);
    }

    public void clickSearch() {
        clickSearchButton();
    }

    public boolean areRoomsDisplayed() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(availableRoomsList));
        return !driver.findElements(availableRoomsList).isEmpty();
    }

    public void selectFirstAvailableRoom() {
        wait.until(ExpectedConditions.elementToBeClickable(firstRoomSelectBtn)).click();
    }

    public void confirmBooking() {
        wait.until(ExpectedConditions.elementToBeClickable(confirmBookingBtn)).click();
    }

    public boolean isConfirmationDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(confirmationMsg)).isDisplayed();
    }

    public String getBookingRefId() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(bookingRefId)).getText().trim();
    }

    public String getErrorMessage() {
        if (!driver.findElements(destinationValidationMessage).isEmpty()) {
            return driver.findElement(destinationValidationMessage).getText().trim();
        }
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorAlert)).getText().trim();
    }
}