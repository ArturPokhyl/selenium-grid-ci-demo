package driver;

import config.TestConfig;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Управление WebDriver экземплярами
 * Использует ThreadLocal для поддержки параллельного выполнения
 */
public class DriverManager
{
	private DriverManager() {}

	private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

	public static WebDriver get() {
		WebDriver driver = DRIVER.get();
		if (driver == null) {
			driver = WebDriverFactory.create();
			driver.manage().window().maximize();
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(TestConfig.implicitWait()));
			DRIVER.set(driver);
		}
		return driver;
	}

	public static void quit() {
		WebDriver driver = DRIVER.get();
		if (driver != null) {
			driver.quit();
			DRIVER.remove();
		}
	}
}
