@room_booking
Feature: Hotel Room Booking
  As a registered guest
  I want to search for and book an available room
  So that I can confirm my stay

  Background:
    Given the user is logged into the Hotel Management application
    And the user navigates to the "Room Booking" page

  @smoke @positive
  Scenario Outline: Successfully book an available room
    When the user selects room type "<roomType>"
    And enters check-in date "<checkIn>" and check-out date "<checkOut>"
    And selects "<guests>" guests
    And clicks on the "Search Availability" button
    Then available rooms for "<roomType>" should be displayed
    When the user selects the first available room
    And confirms the booking
    Then a booking confirmation message should be displayed
    And a unique booking reference ID should be generated

    Examples:
      | roomType | checkIn    | checkOut   | guests |
      | Deluxe   | 2027-02-10 | 2027-02-12 | 2      |
      | Suite    | 2027-03-05 | 2027-03-08 | 4      |

  @negative
  Scenario: Prevent booking when check-out date is before check-in date
    When the user selects room type "Standard"
    And enters check-in date "2027-02-15" and check-out date "2027-02-10"
    And clicks on the "Search Availability" button
    Then an error message "Check-out date must be after check-in date" should be displayed