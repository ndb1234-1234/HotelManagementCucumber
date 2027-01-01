
Feature: Hotel Search Functionality

  Scenario: Search hotels with valid details

    Given user is on the hotel booking page
    When user enters destination "Dubai"
    And user enters check-in date "10-01-2027"
    And user enters check-out date "12-01-2027"
    And user clicks the search button
    Then hotel search results should be displayed


  Scenario: Search hotels without entering destination

    Given user is on the hotel booking page
    When user enters check-in date "10-01-2027"
    And user enters check-out date "12-01-2027"
    And user clicks the search button
    Then destination validation message should be displayed
