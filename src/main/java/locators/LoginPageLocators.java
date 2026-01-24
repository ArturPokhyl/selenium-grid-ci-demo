package locators;

import org.openqa.selenium.By;

/**
 * Локаторы для страницы авторизации saucedemo.com
 */
public class LoginPageLocators
{
	public static final By USERNAME_FIELD = By.id("user-name");
	public static final By PASSWORD_FIELD = By.id("password");
	public static final By LOGIN_BUTTON = By.id("login-button");

	private LoginPageLocators() {
		// Utility class
	}
}

