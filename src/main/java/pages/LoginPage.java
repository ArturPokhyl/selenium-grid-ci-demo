package pages;

import static locators.InventoryPageLocators.INVENTORY_ITEM;
import static locators.InventoryPageLocators.SHOPPING_CART_LINK;
import static locators.LoginPageLocators.*;

/**
 * Page Object для страницы авторизации saucedemo.com
 */
public class LoginPage extends BasePage
{
	public LoginPage open()
	{
		driver.get("https://www.saucedemo.com/");
		return this;
	}

	/**
	 * Ввести логин
	 */
	public LoginPage enterUsername(String username)
	{
		type(USERNAME_FIELD, username);
		sleep(500); // Пауза для демонстрации
		return this;
	}

	/**
	 * Ввести пароль
	 */
	public LoginPage enterPassword(String password)
	{
		type(PASSWORD_FIELD, password);
		sleep(500); // Пауза для демонстрации
		return this;
	}

	/**
	 * Кликнуть кнопку Login
	 */
	public InventoryPage clickLogin()
	{
		click(LOGIN_BUTTON);

		// Ожидаем загрузки страницы товаров - проверяем видимость товаров и кнопки корзины
		waitForVisibility(INVENTORY_ITEM);
		waitForVisibility(SHOPPING_CART_LINK);
		sleep(1000); // Пауза для демонстрации

		return new InventoryPage();
	}

	/**
	 * Выполнить авторизацию: ввод логина + пароля + клик по Login
	 */
	public InventoryPage login(String username, String password)
	{
		enterUsername(username);
		enterPassword(password);
		return clickLogin();
	}
}

