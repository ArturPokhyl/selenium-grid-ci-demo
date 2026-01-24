package locators;

import org.openqa.selenium.By;

/**
 * Локаторы для страницы товаров (inventory) saucedemo.com
 */
public class InventoryPageLocators
{
	public static final By SHOPPING_CART_LINK = By.className("shopping_cart_link");
	public static final By INVENTORY_ITEM = By.className("inventory_item");

	private InventoryPageLocators() {
		// Utility class
	}
}
