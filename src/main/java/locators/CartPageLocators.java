package locators;

import org.openqa.selenium.By;

/**
 * Локаторы для страницы корзины saucedemo.com
 */
public class CartPageLocators
{
	public static final By CART_ITEM = By.className("cart_item");
	public static final By ITEM_NAME = By.className("inventory_item_name");
	public static final By ITEM_PRICE = By.className("inventory_item_price");

	private CartPageLocators() {
		// Utility class
	}
}
