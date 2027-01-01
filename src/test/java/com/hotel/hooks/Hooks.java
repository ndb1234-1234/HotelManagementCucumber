
package com.hotel.hooks;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class Hooks {

    public static WebDriver driver;

    @Before
    public void setUp() {

        driver = new ChromeDriver();

        driver.manage().window().maximize();

        driver.get("https://phptravels.net/stays");

        System.out.println("PHPTRAVELS website opened");
    }

    @After
    public void tearDown() {

        if (driver != null) {
            driver.quit();
            driver = null;
        }

        System.out.println("Browser closed");
    }
}
