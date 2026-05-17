Selenium Maven Project (Otofulfilment Test Automation)

This repository contains a Selenium project implemented using Java with Maven, developed in Eclipse IDE. 
The project is designed for automated browser testing and leverages several powerful libraries and frameworks for efficient test execution and management.

**Project Setup**

Follow these steps to set up and run the project:

**Prerequisites:**

Install Java JDK (version 8 or later).

Install Eclipse IDE.

Install Maven (ensure it's added to your system's PATH).

Clone this repository to your local machine.

**Import Project:**

Open Eclipse IDE.

Go to File > Import... > Existing Maven Projects.

Browse to the location where you cloned the repository.

Select the root folder of the project and click Finish.

**Maven Dependencies**

The project uses the following Maven dependencies:

WebDriverManager

Automates the management of browser driver binaries (e.g., ChromeDriver, GeckoDriver).

TestNG

A testing framework for designing and managing test cases.

Selenium Java

Provides the Selenium library for browser automation.

Maven Core

Handles project lifecycle management and dependency resolution.

The pom.xml file includes these dependencies:

<dependencies>
    <!-- Selenium Java -->
    <dependency>
        <groupId>org.seleniumhq.selenium</groupId>
        <artifactId>selenium-java</artifactId>
        <version>4.x.x</version>
    </dependency>

    <!-- WebDriverManager -->
    <dependency>
        <groupId>io.github.bonigarcia</groupId>
        <artifactId>webdrivermanager</artifactId>
        <version>5.x.x</version>
    </dependency>

    <!-- TestNG -->
    <dependency>
        <groupId>org.testng</groupId>
        <artifactId>testng</artifactId>
        <version>7.x.x</version>
        <scope>test</scope>
    </dependency>

    <!-- Maven Core -->
    <dependency>
        <groupId>org.apache.maven</groupId>
        <artifactId>maven-core</artifactId>
        <version>3.x.x</version>
    </dependency>
</dependencies>

**Running the Tests**

**Using Maven**

Navigate to the project directory in the terminal or command prompt.

Use the following command to run the tests using Maven:

mvn test

Test reports will be generated in the target/surefire-reports directory.

**Using TestNG**

Open the project in Eclipse IDE.

Locate the TestNG XML file (e.g., testng.xml) in the project.

Right-click on the testng.xml file.

Select Run As > TestNG Suite.

The results of the test execution will be displayed in the TestNG Results tab in Eclipse.

**Running a Java Class with TestNG**

Open the Java class file that contains the TestNG test methods in Eclipse.

Right-click on the class file in the Project Explorer or in the editor.

Navigate to Run As > TestNG Test.

The results of the test execution will be displayed in the TestNG Results tab in Eclipse.

**Directory Structure**

src/main/java: Contains the main Java classes.

src/test/java: Contains the test classes.

pom.xml: The Maven configuration file.


[![Java CI with Maven](https://github.com/oto-fulfilment/qa-automation/actions/workflows/maven.yml/badge.svg)](https://github.com/oto-fulfilment/qa-automation/actions/workflows/maven.yml)

testng.xml: Configuration file for TestNG test execution.

**Contributions**

Feel free to fork the repository, make improvements, and submit a pull request. Ensure your code adheres to best practices and includes necessary comments.
