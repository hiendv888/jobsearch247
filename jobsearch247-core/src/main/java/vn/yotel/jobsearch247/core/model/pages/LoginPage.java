package vn.yotel.jobsearch247.core.model.pages;

import com.codeborne.selenide.*;
import com.google.common.base.Strings;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.*;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.commons.context.AppContext;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.jpa.LogRequestFacebook;
import vn.yotel.jobsearch247.core.model.exceptions.CheckpointException;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.LogRequestFacebookService;
import vn.yotel.jobsearch247.core.util.DetectCheckpointUtils;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

import static com.codeborne.selenide.Configuration.headless;
import static com.codeborne.selenide.Selenide.*;

@Slf4j
public class LoginPage extends AbstractPage {

    private static final String URL = "https://www.facebook.com/";

    private static final SelenideElement LOGIN_INPUT = $(By.xpath("//*[@id='email']"));
    private static final SelenideElement PASSWORD_INPUT = $(By.xpath("//*[@id='pass']"));
//    private static final SelenideElement LOGIN_BUTTON = $(By.xpath("//*[@value='Log In']"));
    private static final SelenideElement LOGIN_BUTTON = $(By.xpath("//*[@value='Đăng nhập' or @name='login']"));
    private static final SelenideElement SWITCH_TO_ENGLISH_URL = $x("//a[@title='English (US)']");
    LogRequestFacebookService logRequestFacebookService = (LogRequestFacebookService) AppContext.getBean("logRequestFacebookService");
    FbAccountScanService fbAccountScanService = (FbAccountScanService) AppContext.getBean("fbAccountScanService");
    SysParamService sysParamService = (SysParamService) AppContext.getBean("sysParamService");
    String nodeId = (String) AppContext.getBean("nodeId");
    public long timeMillisLastLogin;
    Map<String, Object> mapGroup_ConfigScan = (Map<String, Object>) AppContext.getBean("mapGroup_ConfigScan");
    HazelcastInstance hazelcastClient = HazelcastUtil.hazelcastClient();
    FbAccountScan thisFbAccountScan;
    String code2FA = null;


    @SneakyThrows
    void reloadHazelcastParameters() {
        boolean loadSuccess = false;
        while (!loadSuccess) {
            if (hazelcastClient != null) {
//            hazelcastClient.shutdown();
                hazelcastClient = null;
            }
            hazelcastClient = HazelcastUtil.hazelcastClient();
            loadSuccess = loadParamsHazelcast();
            if (!loadSuccess) {
                log.error("reload Hz params fail");
                Thread.sleep(5000);
            }
        }
    }

    boolean loadParamsHazelcast() {
        try {
            if (hazelcastClient == null) {
                hazelcastClient = HazelcastUtil.hazelcastClient();
            }
            if (hazelcastClient != null && hazelcastClient.getLifecycleService().isRunning()) {
                IMap iMap = hazelcastClient.getMap(Constants.HzKey.PREFIX+Constants.HzKey.MAP_PARAMS);
                iMap.size();
                return true;
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return false;
    }

    @SneakyThrows
    public boolean doLogIn(String fbAccountId, String pass) throws CheckpointException{
        try {
            /** Check status acc */
                FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(Long.valueOf(fbAccountId));
                if (fbAccountScan == null || fbAccountScan.getStatus() != 1) {
                    if (fbAccountScan == null) {
                        log.debug("login fail, fbAccountScan {} is not exist", fbAccountScan.getFbAccountId());
                    }
                    if (fbAccountScan.getStatus() != FbAccountScan.Status.ACTIVE.value()) {
                        log.debug("login fail, fbAccountScan.getStatus() = {}", fbAccountScan.getStatus());
                    }
                    return false;
                }
                thisFbAccountScan = fbAccountScan;

            String OS = System.getProperty("os.name").toLowerCase();
            log.debug("os: {}", OS);
            if ((OS.indexOf("win") >= 0)) {
                System.setProperty("webdriver.gecko.driver", "geckodriver.exe");
            } else {
                System.setProperty("webdriver.gecko.driver", "geckodriver");
            }

            headless = true;
            boolean logged = false;

            Map<String, String> configFromFile = null;
            try {
                configFromFile = (Map<String, String>) AppContext.getBean("configFromFile");
                if (configFromFile != null) {
                    String pathToFirefoxBinary = configFromFile.get("webdriver.firefox.bin");
                    if (!Strings.isNullOrEmpty(pathToFirefoxBinary)) {
                        System.setProperty("webdriver.firefox.bin", pathToFirefoxBinary);
                    }

                    String pathToGeckoDriver = configFromFile.get("webdriver.gecko.driver");
                    if (!Strings.isNullOrEmpty(pathToGeckoDriver)) {
                        System.setProperty("webdriver.gecko.driver", pathToGeckoDriver);
                    }
                }
            } catch (Throwable t) {}

            FirefoxOptions firefoxOptions = new FirefoxOptions();
            firefoxOptions.setHeadless(headless);

            FirefoxProfile firefoxProfile = null;
            if (!Strings.isNullOrEmpty(fbAccountScan.getBrowserProfileName())) {
                try {
                    ProfilesIni profilesIni = new ProfilesIni();
                    firefoxProfile = profilesIni.getProfile(fbAccountScan.getBrowserProfileName());
                    logged = true;
                } catch (Throwable t) {
                    firefoxProfile = new FirefoxProfile();
                }
            } else {
                firefoxProfile = new FirefoxProfile();
            }
            firefoxProfile.setPreference("browser.cache.disk.enable", false);

            firefoxProfile.setPreference("app.update.auto", false);
            firefoxProfile.setPreference("app.update.checkInstallTime", false);
            if (!Strings.isNullOrEmpty(fbAccountScan.getUserAgent())) {
                firefoxProfile.setPreference("general.useragent.override",
                        fbAccountScan.getUserAgent());
            } else {
                firefoxProfile.setPreference("general.useragent.override",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:83.0) Gecko/20100101 Firefox/83.0");
            }

            firefoxOptions.setProfile(firefoxProfile);
            FirefoxDriver firefoxDriver = new FirefoxDriver(firefoxOptions);
            WebDriverRunner.setWebDriver(firefoxDriver);

            if (!logged) {
                /** Use cookies */
                try {
                    if (!Strings.isNullOrEmpty(fbAccountScan.getCookies())) {
                        open("https://m.facebook.com/");

                        List<Cookie> listCookie = new ArrayList<>();
                        String[] arrCookie = fbAccountScan.getCookies().split(";");
                        for (String strOneCookie : arrCookie) {
                            try {
                                strOneCookie = strOneCookie.trim();
                                String[] fields = strOneCookie.split("=");
                                WebDriverRunner.getWebDriver().manage().addCookie(new Cookie(fields[0].trim(), fields[1].trim()));
                            } catch (Throwable t) {
                                log.error("{}", t);
                            }
                        }
                        open("https://m.facebook.com");
                        Thread.sleep(3000);

                        SelenideElement imgElement = $x("//i[@class='img _1-yc profpic']");
                        if (imgElement.exists()) {
                            logged = true;
                            List<String> listLoggedByCookies = (List<String>) AppContext.getBean("listLoggedByCookies");
                            listLoggedByCookies.add(fbAccountId);
                        }
                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }
            }

            if (!logged) {
                /** order login, sleep to next login */
                try {
                    orderAndSleepToNextLogin(fbAccountId);
                } catch (HazelcastClientNotActiveException | HazelcastException e) {
                    reloadHazelcastParameters();
                    orderAndSleepToNextLogin(fbAccountId);
                } catch (Throwable t) {
                    log.error("{}", t);
                }

//            System.setProperty("selenide.headless", "true");
//            System.setProperty("browser.cache.disk.enable", "false");
//            System.setProperty("browser.cache.memory.enable", "false");
//            System.setProperty("browser.cache.offline.enable", "false");
//            System.setProperty("network.http.use-cache", "false");
//            System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver-v0.27.0-linux64/geckodriver");
//            System.setProperty("webdriver.gecko.driver", "/home/jobsearch247/apps/tomcat-scan-cmt/geckodriver");


//            try {
//                disableCacheFirefox();
//            } catch (Throwable t) {
//                log.error("{}", t);
//            }

                open(URL);
//            open("https://www.google.com/");
//            WebDriverRunner.getWebDriver().manage().window()/*.fullscreen()*/;
//            setEnglishLanguage();

                LOGIN_INPUT.setValue(fbAccountId);
                PASSWORD_INPUT.setValue(pass);
                LOGIN_BUTTON.click();

                JSONObject configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_" + fbAccountScan.getGroup() + "_");
                logRequestFacebookService.createLog(fbAccountId, nodeId, LogRequestFacebook.Action.LOGIN,
                        null, configScan.getInt("limit_request_one_hour"));
                Thread.sleep(3000);

                pass2FA();

                if (DetectCheckpointUtils.detectCheckpointLv2(fbAccountId)) {
                    log.debug("LoginPage, doLogIn(): detect checkpoint by DetectCheckpointUtils.detectCheckpointLv2()");
                    throw new CheckpointException();
                }

                Set<Cookie> cookies = WebDriverRunner.getWebDriver().manage().getCookies();
                String strCookies = "";
                int i=0;
                for(Cookie cookie : cookies) {
                    strCookies += cookie.getName()+"="+cookie.getValue();
                    if (i!=cookies.size()-1) {
                        strCookies += ";";
                    }
                    i++;
                }
                thisFbAccountScan.setCookies(strCookies);
                fbAccountScanService.update(thisFbAccountScan);
            }

            if (Strings.isNullOrEmpty(thisFbAccountScan.getFbAccountName())) {
                scanAccountName();
            }

            checkAndSetLanguage();

            hazelcastClient = null;

            return true;
        } catch (CheckpointException e) {
            throw  e;
        } catch (Throwable t) {
            log.error("{}", t);
            return false;
        }
    }

    @SneakyThrows
    void pass2FA() {
        try {
            code2FA = null;
            WebDriver webDriver = WebDriverRunner.getWebDriver();
            String currentPage = webDriver.getCurrentUrl();
            if (currentPage.contains("checkpoint") && !Strings.isNullOrEmpty(thisFbAccountScan.getKey2FA())) {
                SelenideElement inputLoginCodeElement = $x("//input[@id='approvals_code']");
                if (inputLoginCodeElement.exists()) {
                    scanCode2FA();
//                    while (code2FA == null) {
//                        Thread.sleep(100);
//                    }
                    if (!Strings.isNullOrEmpty(code2FA) && !code2FA.equals("Error")) {
                        inputLoginCodeElement.setValue(code2FA);
                        $x("//button[@id='checkpointSubmitButton']").click();
                        Thread.sleep(2000);

                        if (webDriver.getCurrentUrl().contains("checkpoint")) {
                            $x("//input[@value='dont_save']").click();
                            $x("//button[@id='checkpointSubmitButton']").click();
                        }
                    }
                }
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    @SneakyThrows
    void checkAndSetLanguage() {
        try {
            open("https://m.facebook.com/language.php");
            Thread.sleep(2000);
            if ($x("//a[@data-sigil='MBackNavBarClick']").getText().equals("Select Language")) {
                $x("//div[@value='vi_VN']").click();
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    void scanCode2FA() {
        WebDriver driver = WebDriverRunner.getWebDriver();
        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;

        jsExecutor.executeScript("window.open('about:blank','_blank');");
        List<String> tabs = new ArrayList<String>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(1));
        try {
            open("https://gauth.apps.gbraad.nl/");

            SelenideElement deleteOldElement = $x("//a[contains(@class,'ui-icon-delete')]");
            while (deleteOldElement.exists()) {
                deleteOldElement.click();
            }

            SelenideElement aEditElement = $x("//a[@id='edit']");
            aEditElement.click();

            SelenideElement aAddButtonElement = $x("//a[@id='addButton']");
            aAddButtonElement.click();

            SelenideElement inputKeyAccountElement = $x("//input[@id='keyAccount']");
            inputKeyAccountElement.setValue(thisFbAccountScan.getFbAccountId()+"");

            SelenideElement inputKeSecretElement = $x("//input[@id='keySecret']");
            inputKeSecretElement.setValue(thisFbAccountScan.getKey2FA());

            SelenideElement aAddKeyButtonElement = $x("//a[@id='addKeyButton']");
            aAddKeyButtonElement.click();

            SelenideElement codeElement = $x("//p[text()='"+ thisFbAccountScan.getFbAccountId() +"']").parent().$x(".//h3");
            code2FA = codeElement.getText();

        } catch (Throwable t) {
            log.error("{}", t);
            code2FA = "Error";
        } finally {
            driver.close();
            tabs = new ArrayList<String>(driver.getWindowHandles());
            driver.switchTo().window(tabs.get(0));
        }
    }

    void scanAccountName() {
        try {
            SelenideElement imgElement = $x("//i[@class='img _1-yc profpic']");
            if (imgElement.exists()) {
                String ariaLabel = imgElement.attr("aria-label");
                ariaLabel = ariaLabel.replaceAll(", profile picture", "");
                thisFbAccountScan.setFbAccountName(ariaLabel);
                fbAccountScanService.update(thisFbAccountScan);
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }

    @SneakyThrows
    void orderAndSleepToNextLogin(String fbAccountId) {
        IMap iMap = hazelcastClient.getMap(Constants.HzKey.PREFIX+Constants.HzKey.MAP_PARAMS);
        long cfgMinSecondsBetweenLogin = sysParamService.getAsLong("_CONFIG_MIN_SECONDS_BETWEEN_LOGIN_", 60l);
        long currentTimeMillis = System.currentTimeMillis();
        if (iMap == null) {
            log.debug("iMap == null");
        } else {
            if (iMap.get(Constants.HzKey.TIME_MILLIS_LAST_LOGIN) == null) {
                log.debug("init timeMillisLastLogin");
                iMap.put(Constants.HzKey.TIME_MILLIS_LAST_LOGIN, System.currentTimeMillis()-60000);
            }
        }
        timeMillisLastLogin = (long) iMap.get(Constants.HzKey.TIME_MILLIS_LAST_LOGIN);
        while (currentTimeMillis < timeMillisLastLogin + (cfgMinSecondsBetweenLogin*1000)) {
            Random random = new Random();
            int ran = random.nextInt(10000);
            long millisWait = timeMillisLastLogin + (cfgMinSecondsBetweenLogin*1000) - currentTimeMillis;
            log.debug("{} sleep {} to next login", fbAccountId, millisWait);
            System.out.println("{}"+ fbAccountId +" sleep "+ millisWait +" to next login");
            Thread.sleep(millisWait+ran);
            cfgMinSecondsBetweenLogin = sysParamService.getAsLong("_CONFIG_MIN_SECONDS_BETWEEN_LOGIN_", 60l);
            currentTimeMillis = System.currentTimeMillis();
            timeMillisLastLogin = (long) iMap.get(Constants.HzKey.TIME_MILLIS_LAST_LOGIN);
        }
        timeMillisLastLogin = System.currentTimeMillis();
        iMap.put(Constants.HzKey.TIME_MILLIS_LAST_LOGIN, timeMillisLastLogin);
    }

    private void setEnglishLanguage(){
        if(!LOGIN_BUTTON.is(Condition.exist)){
            SWITCH_TO_ENGLISH_URL.click();
        }
    }

    public void doLogOut() {
        open(Constants.HomePage.urlHomePage);
        SelenideElement btnLogoutElement = $x(Constants.HomePage.BTN_LOGOUT_ELEMENT);
        btnLogoutElement.click();
        List<SelenideElement> listBtnConfirmLogout = $$x(Constants.HomePage.BTN_CONFIRM_LOGOUT_ELEMENTS);
        if (listBtnConfirmLogout.size()>1) {
            listBtnConfirmLogout.get(1).click();
        } else if (listBtnConfirmLogout.size()>0) {
            listBtnConfirmLogout.get(0).click();
        }
    }

    @SneakyThrows
    public void disableCacheFirefox() {
        WebDriver driver = WebDriverRunner.getWebDriver();
        driver.navigate().to("about:config");
        SelenideElement btnWaringElement = Selenide.$x("//button[@id='warningButton']");
        if (!btnWaringElement.exists()) {
            log.debug("//button[@id='warningButton'] not exist");
            return;
        }
        btnWaringElement.click();

        SelenideElement aboutCfgSearchElement = Selenide.$x("//input[@id='about-config-search']");
        if (!aboutCfgSearchElement.exists()) {
            log.error("//input[@id='about-config-search'] not exist");
            return;
        }
        aboutCfgSearchElement.setValue("browser.cache.disk.enable");
        Thread.sleep(3000);
        getValueEnableCacheFirefox();
        List<SelenideElement> listCgfElement = $$x("//table[@id='prefs']//tr[@class='']");
        for (SelenideElement e : listCgfElement) {
            SelenideElement cfgNameElement = e.$x(".//th[@scope='row']");
            if (cfgNameElement.exists()&& cfgNameElement.getText().equals("browser.cache.disk.enable")) {
                SelenideElement btnElement = e.$x(".//td[@class='cell-edit']//button[@class='button-toggle']");
                if(btnElement.exists()) {
                    btnElement.click();
                }
                return;
            }
        }
    }

    boolean getValueEnableCacheFirefox() {
        List<SelenideElement> listElement = $$x("//table[@id='prefs']//tr[@class='']");
        for (SelenideElement e : listElement) {
            SelenideElement cfgNameElement = e.$x(".//th[@scope='row']");
            if (cfgNameElement.exists()&& cfgNameElement.getText().equals("browser.cache.disk.enable")) {
                SelenideElement cfgValueElement = e.$x(".//td[@class='cell-value']");
                if (cfgValueElement.exists()) {
                    String value = cfgValueElement.getText();
                    if (value.equals("true")) {
                        return true;
                    } else if (value.equals("false")) {
                        return false;
                    }
                }
                break;
            }
        }
        return false;
    }
}
