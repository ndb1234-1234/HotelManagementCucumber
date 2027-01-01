Feature: Hotel Details

  @Positive
  Scenario: View hotel details for an available hotel
    Given the user is on the PHPTRAVELS hotels page
    When the user selects an available hotel from the results
    Then the hotel details page should be displayed

  @Negative
  Scenario: Open hotel details using an invalid hotel ID
    Given the user navigates to a hotel details page with an invalid hotel ID
    Then an error or fallback page should be displayed