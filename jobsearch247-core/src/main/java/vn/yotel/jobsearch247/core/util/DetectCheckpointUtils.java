package vn.yotel.jobsearch247.core.util;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import vn.yotel.commons.context.AppContext;
import vn.yotel.jobsearch247.core.jpa.LogRequestFacebook;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.LogRequestFacebookService;

@Slf4j
public class DetectCheckpointUtils {
    public static LogRequestFacebookService logRequestFacebookService = null;
    public static String nodeId = null;
    FbAccountScanService fbAccountScanService = null;

    public static boolean detectCheckpointLv1() {
        WebDriver webDriver = WebDriverRunner.getWebDriver();
        String currentUrl = webDriver.getCurrentUrl();
        if (currentUrl.contains("checkpoint")) {
            log.debug("detectCheckpointLv1(), currentUrl contains 'checkpoint' => checkpoint");
            return true;
        }

        SelenideElement divMobileLoginBarElement = Selenide.$x("//div[@id='mobile_login_bar']");
        if (divMobileLoginBarElement.exists()) {
            log.debug("detectCheckpointLv1(), divMobileLoginBarElement exists => checkpoint");
            return true;
        }
        return false;
    }

    @SneakyThrows
    public static boolean detectCheckpointLv2(String fbAccountId) {
        if (detectCheckpointLv1()) {
            return true;
        }
        Selenide.open("https://m.facebook.com/");
        Thread.sleep(5000);
        if (logRequestFacebookService != null) {
            logRequestFacebookService.createLog(fbAccountId, nodeId, LogRequestFacebook.Action.FOR_DETECT_CHECKPOINT, null, null);
        } else {
            log.debug("DetectCheckpointUtils, detectCheckpointLv2(): logRequestFacebookService == null");
        }
        SelenideElement iptBtnLoginElement = Selenide.$x("//input[@type='submit' and @name='login']");
        if (iptBtnLoginElement.exists()) {
            log.debug("DetectCheckpointUtils, detectCheckpointLv2(): //input[@type='submit' and @name='login'] exist => checkpoint");
            return true;
        }

//        SelenideElement textareaWritePostElement = Selenide.$x("//textarea[@name='xc_message']");
        SelenideElement formWritePostElement = Selenide.$x("//form[@id='mbasic-composer-form']");
        if (formWritePostElement.exists()) {
            log.debug("DetectCheckpointUtils, //form[@id='mbasic-composer-form'] exits => logged");
        }
        return false;
    }
}
