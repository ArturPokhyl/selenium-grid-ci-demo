package pages;

import static locators.CartPageLocators.CART_ITEM;
import static locators.InventoryPageLocators.*;

/**
 * Page Object для страницы товаров (inventory) saucedemo.com
 */
public class InventoryPage extends BasePage
{
	/**
	 * Перейти в корзину
	 */
	public CartPage goToCart()
	{
		click(SHOPPING_CART_LINK);

		// Ожидаем загрузки страницы корзины - проверяем видимость элемента корзины
		waitForVisibility(CART_ITEM);
		sleep(1000); // Пауза для демонстрации

		return new CartPage();
	}
}


