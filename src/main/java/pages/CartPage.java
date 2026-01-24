package pages;
import static locators.CartPageLocators.*;
/**
 * Page Object для страницы корзины saucedemo.com
 */
public class CartPage extends BasePage
{
/**
 * Получить название товара в корзине
 */
public String getItemName()
{
return getText(ITEM_NAME);
}
/**
 * Получить цену товара в корзине
 */
public String getItemPrice()
{
return getText(ITEM_PRICE);
}
/**
 * Проверить, что товар есть в корзине
 */
public boolean isItemInCart()
{
return isDisplayed(CART_ITEM);
}
}