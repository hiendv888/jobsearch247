package vn.yotel.jobsearch247.core.util;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.util.List;

import static com.codeborne.selenide.Selenide.$$x;

@Slf4j
public class RemoveCacheUtils {
    public static void removeCache() {
        try {
            log.info("call removeCache()");
            WebDriver driver = WebDriverRunner.getWebDriver();
            driver.navigate().to("about:preferences#privacy");

            List<SelenideElement> clearSiteDataButton = $$x("//*[@id='clearSiteDataButton']");
            clearSiteDataButton.get(0).click();
            Thread.sleep(500);

            String script = "const browser = document.querySelector('browser.dialogFrame');" +
                            "var clearSiteDateElement = browser.contentDocument.documentElement.querySelector('#clearSiteData');" +
                            "var statusCheckedClearSiteData = clearSiteDateElement.getAttribute('checked');" +
                            "if (statusCheckedClearSiteData == 'true') {" +
                                "clearSiteDateElement.click();"+
                            "}" +
                            "var clearCacheElement = browser.contentDocument.documentElement.querySelector('#clearCache');" +
                            "var statusClearCache = clearCacheElement.getAttribute('checked');" +
                            "if (statusClearCache != 'true') {" +
                                "clearCacheElement.click();" +
                            "}" +
                            "var dialogElement = browser.contentDocument.documentElement.querySelector('dialog[buttons=\"accept,cancel\"]');" +
                            "var shadowRoot = dialogElement.shadowRoot;" +
                            "var btnClearElement = shadowRoot.querySelector('button[dlgtype=\"accept\"]');" +
                            "if (btnClearElement != null) {" +
                                "console.log('click clear data');" +
                                "btnClearElement.click();" +
                            "} else {" +
                                "btnClearElement = shadowRoot.querySelector('#clearButton');" +
                                "if (btnClearElement != null) {" +
                                    "btnClearElement.click();" +
                                "}" +
                            "}" +
                            "";

            JavascriptExecutor driver1 = (JavascriptExecutor) driver;
            driver1.executeScript(script);
            try {
                driver.switchTo().alert().accept();
            } catch (Throwable t) {
            }
        } catch (Throwable t) {
//            log.error("{}", t);
        }
    }
}
