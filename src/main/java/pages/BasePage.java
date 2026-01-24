package pages;

import config.TestConfig;
import driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Базовый класс для всех Page Object классов
 * Содержит общие методы для работы с элементами
 */
public abstract class BasePage
{
	protected final WebDriver driver;
	protected final WebDriverWait wait;

	protected BasePage() {
		this.driver = DriverManager.get();
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.explicitWait()));
	}

	/**
	 * Найти элемент с ожиданием видимости
	 */
	protected WebElement find(By locator) {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
	}

	/**
	 * Кликнуть по элементу
	 */
	protected void click(By locator) {
		find(locator).click();
	}

	/**
	 * Ввести текст в поле
	 */
	protected void type(By locator, String text) {
		WebElement element = find(locator);
		element.clear();
		element.sendKeys(text);
	}

	/**
	 * Получить текст элемента
	 */
	protected String getText(By locator) {
		return find(locator).getText();
	}

	/**
	 * Проверить отображается ли элемент
	 */
	protected boolean isDisplayed(By locator) {
		try {
			return driver.findElement(locator).isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * Пауза для демонстрации (для видео)
	 */
	protected void sleep(int milliseconds) {
		try {
			Thread.sleep(milliseconds);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	/**
	 * Ожидание видимости элемента
	 */
	protected void waitForVisibility(By locator) {
		wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
	}
}
