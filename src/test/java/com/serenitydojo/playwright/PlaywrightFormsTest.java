package com.serenitydojo.playwright;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@UsePlaywright(HeadlessChromeOptions.class)
public class PlaywrightFormsTest {
    @DisplayName("Interacting with text fields")
    @Nested
    class WhenInteractingWithTextFields {

        @BeforeEach
        void openContactPage(Page page) {
            page.navigate("https://practicesoftwaretesting.com/contact");
        }

        @DisplayName("Complete the form")
        @Test
        void completeForm(Page page) throws URISyntaxException {
            var firstNameField = page.getByLabel("First name");
            var lastNameField = page.getByLabel("Last name");
            var emailField = page.getByLabel("Email");
            var messageField = page.getByLabel("Message");
            var subjectField = page.getByLabel("Subject");
            var uploadField = page.getByLabel("Attachment");

            firstNameField.fill("Sarah-Jane");
            lastNameField.fill("Smith");
            emailField.fill("Sarah-Jane@correo.com");
            messageField.fill("Hello, world!");
            //subjectField.selectOption("Warranty");
            subjectField.selectOption(new SelectOption().setIndex(5));

            Path fileUpload = Paths.get(ClassLoader.getSystemResource("data/dample-data.txt").toURI());
            page.setInputFiles("#attachment", fileUpload);

            PlaywrightAssertions.assertThat(firstNameField).hasValue("Sarah-Jane");
            PlaywrightAssertions.assertThat(lastNameField).hasValue("Smith");
            PlaywrightAssertions.assertThat(emailField).hasValue("Sarah-Jane@correo.com");
            PlaywrightAssertions.assertThat(messageField).hasValue("Hello, world!");
            PlaywrightAssertions.assertThat(subjectField).hasValue("warranty");

            String uploadFile = uploadField.inputValue();
            Assertions.assertThat(uploadFile).endsWith("dample-data.txt");
        }

        @DisplayName("Mandatory fields")
        @ParameterizedTest
        @ValueSource(strings = {"First name","Last name", "Email", "Message"})
        void mandatoryFields(String fieldName, Page page) {
            var firstNameField = page.getByLabel("First name");
            var lastNameField = page.getByLabel("Last name");
            var emailField = page.getByLabel("Email");
            var messageField = page.getByLabel("Message");
            //var sendButton = page.getByLabel("Send");
            var sendButton = page.getByTestId("contact-submit");

            firstNameField.fill("Sarah-Jane");
            lastNameField.fill("Smith");
            emailField.fill("Sarah-Jane@correo.com");
            messageField.fill("Hello, world!");

            page.getByLabel(fieldName).clear();

            sendButton.click();

            //var errorMessage = page.getByRole(AriaRole.ALERT).getByText("First name is required");
            var errorMessage = page.getByRole(AriaRole.ALERT).getByText(fieldName + " is required");
            //var errorMessage = page.getByRole(AriaRole.ALERT).getByText("El nombre es obligatorio");
            //var errorMessage = page.getByTestId("first-name-error");

            PlaywrightAssertions.assertThat(errorMessage).isVisible();

        }
    }
}
