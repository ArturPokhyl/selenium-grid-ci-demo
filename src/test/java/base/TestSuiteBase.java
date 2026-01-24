package base;

import driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.*;

public abstract class TestSuiteBase
{
	protected Logger log;
	protected WebDriver driver;

	@BeforeClass(alwaysRun = true)
	public void beforeClassSuiteBase() {
		log = LoggerFactory.getLogger(this.getClass());
		log.info("=== Test class started: {} ===", this.getClass().getSimpleName());
	}

	@BeforeMethod(alwaysRun = true)
	@Parameters({"run.mode", "browser"})
	public void beforeMethodSuiteBase(@Optional("local") String runMode, @Optional("chrome") String browser) {
		// Set system properties from TestNG parameters
		System.setProperty("run.mode", runMode);
		System.setProperty("browser", browser);
		log.info("Run mode from TestNG XML: {}", runMode);
		log.info("Browser from TestNG XML: {}", browser);

		driver = DriverManager.get();
		log.info("Driver created. Thread={}", Thread.currentThread().getName());
	}

	@AfterMethod(alwaysRun = true)
	public void afterMethodSuiteBase() {
		try {
			log.info("Quitting driver. Thread={}", Thread.currentThread().getName());
		} finally {
			DriverManager.quit();
		}
	}

	@AfterClass(alwaysRun = true)
	public void afterClassSuiteBase() {
		log.info("=== Test class finished: {} ===", this.getClass().getSimpleName());
	}
}
