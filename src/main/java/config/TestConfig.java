package config;

/**
 * Конфигурация тестов
 * Все параметры могут быть переопределены через System Properties
 */
public class TestConfig
{
	private TestConfig() {}

	/**
	 * Режим запуска: local - локальный драйвер, remote - Selenium Grid
	 */
	public static String runMode() {
		return System.getProperty("run.mode", "local");
	}

	public static String hubUrl() {
		return System.getProperty("selenium.hub.url", "http://localhost:4444/wd/hub");
	}

	public static String browser() {
		return System.getProperty("browser", "chrome");
	}

	public static String baseUrl() {
		return System.getProperty("base.url", "https://fill.dev");
	}

	public static int implicitWait() {
		return Integer.parseInt(System.getProperty("implicit.wait", "10"));
	}

	public static int explicitWait() {
		return Integer.parseInt(System.getProperty("explicit.wait", "10"));
	}
}
