package tests;

import base.TestBase;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;

import static pages.Pages.loginPage;

/**
 * Тесты функциональности корзины на saucedemo.com
 */
public class CartTest extends TestBase
{
	private static final String USERNAME = "standard_user";
	private static final String PASSWORD = "secret_sauce";
	private static final String EXPECTED_ITEM_NAME = "Sauce Labs Backpack";
	private static final String EXPECTED_ITEM_PRICE = "$29.99";

	@Test(description = "Авторизация и проверка товара в корзине")
	public void testLoginAndCheckCart()
	{
		log.info("=== Тест: авторизация и проверка товара в корзине ===");

		// 1. Открываем сайт, авторизуемся и переходим в корзину
		CartPage cartPage = loginPage()
				.open()
				.login(USERNAME, PASSWORD)
				.goToCart();

		// 2. Проверяем название товара в корзине
		String actualItemName = cartPage.getItemName();
		log.info("Название товара в корзине: " + actualItemName);
		Assert.assertEquals(actualItemName, EXPECTED_ITEM_NAME,
				"Название товара не совпадает с ожидаемым");

		// 3. Проверяем цену товара
		String actualItemPrice = cartPage.getItemPrice();
		log.info("Цена товара в корзине: " + actualItemPrice);
		Assert.assertEquals(actualItemPrice, EXPECTED_ITEM_PRICE,
				"Цена товара не совпадает с ожидаемой");

		log.info("Авторизация и проверка корзины выполнены успешно");
	}
}