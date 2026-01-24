package pages;

/**
 * Фабрика для создания Page Object экземпляров
 * Позволяет использовать синтаксис: Pages.loginPage().open()
 * Вместо: new LoginPage().open()
 */
public class Pages
{
	private Pages() {
		// Utility class
	}

	/**
	 * Получить экземпляр LoginPage
	 */
	public static LoginPage loginPage() {
		return new LoginPage();
	}

	/**
	 * Получить экземпляр InventoryPage
	 */
	public static InventoryPage inventoryPage() {
		return new InventoryPage();
	}

	/**
	 * Получить экземпляр CartPage
	 */
	public static CartPage cartPage() {
		return new CartPage();
	}
}

