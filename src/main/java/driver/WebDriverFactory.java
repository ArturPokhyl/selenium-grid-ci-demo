package driver;

import config.TestConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;
import java.util.Collections;

public class WebDriverFactory
{
	private WebDriverFactory() {}

	public static WebDriver create() {
		String runMode = TestConfig.runMode();
		String browser = TestConfig.browser().toLowerCase();

		if ("local".equalsIgnoreCase(runMode)) {
			return createLocalDriver(browser);
		} else {
			return createRemoteDriver(browser);
		}
	}

	private static WebDriver createLocalDriver(String browser) {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--start-maximized");
		options.addArguments("--disable-blink-features=AutomationControlled");

		// Отключаем попап о сохранении паролей
		options.setExperimentalOption("prefs", Collections.singletonMap("profile.password_manager_leak_detection", false));

		return switch (browser) {
			case "chrome" -> new ChromeDriver(options);
			default -> throw new IllegalArgumentException("Unsupported browser for local mode: " + browser);
		};
	}

	private static WebDriver createRemoteDriver(String browser) {
		String hubUrl = TestConfig.hubUrl();
		ChromeOptions options = new ChromeOptions();// Опции для работы в Docker-контейнере

		// 1. ПУТЬ: Должен СТРОГО совпадать с путем в Dockerfile
		options.addArguments("--user-data-dir=/home/seluser/chrome-profile");
		options.addArguments("--profile-directory=Default");

		// 2. АНТИ-ДЕТЕКТ: Чтобы Chrome разрешил автозаполнение и не "палил" селениум
		options.addArguments("--disable-blink-features=AutomationControlled");
		options.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));
		options.setExperimentalOption("useAutomationExtension", false);

		// 3. СТАБИЛЬНОСТЬ: Стандартные флаги для Docker
		options.addArguments("--no-sandbox");
		options.addArguments("--disable-dev-shm-usage");
		options.addArguments("--window-size=1920,1080");

		// 4. Отключаем попап о сохранении паролей
		options.setExperimentalOption("prefs", Collections.singletonMap("profile.password_manager_leak_detection", false));

		// Игнорируем сертификаты, если демо-стенд самоподписный
		options.setAcceptInsecureCerts(true);

		try {
			return switch (browser) {
				case "chrome" -> new RemoteWebDriver(new URL(hubUrl), options);
				default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
			};
		} catch (Exception e) {
			throw new RuntimeException("Failed to create RemoteWebDriver. hubUrl=" + hubUrl +
				". Hint: Run 'docker-compose up -d' or use -Drun.mode=local", e);
		}
	}
}
