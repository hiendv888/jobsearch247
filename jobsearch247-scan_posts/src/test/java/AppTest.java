import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.method.P;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.service.CookieService;
import vn.yotel.jobsearch247.core.service.impl.CookieServiceImpl;
import vn.yotel.jobsearch247.core.util.DateTimeUtils;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;
import vn.yotel.jobsearch247.core.util.TelegramNotifierUtils;
import vn.yotel.jobsearch247.scan_posts.thread.ProcessScanPostsByFbAccountScan;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static vn.yotel.jobsearch247.core.model.ui.PostUiRepresentation.POST;
import static vn.yotel.jobsearch247.core.model.ui.PostUiRepresentation.POST_TIMESTAMP;
//import static com.codeborne.selenide.Selenide.*;

@Slf4j
public class AppTest {
    Logger logger = LoggerFactory.getLogger(AppTest.class);

    @SneakyThrows
    @Test
    public void test() {
    }

    @Test
    public void test2() throws ParseException {
        HazelcastInstance hazelcastClient = HazelcastUtil.hazelcastClient();
//        Queue<Long /* fbPostId */> offerScanCommentQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX+"offerScanCommentQueue");
//        offerScanCommentQueue.clear();
//        log.debug("clear queue,size= {}", offerScanCommentQueue.size());
        IMap listFbGroupIdScanningPost = hazelcastClient.getMap(Constants.HzKey.PREFIX+"listFbGroupIdScanningPost");
        listFbGroupIdScanningPost.clear();
        log.debug("clear listFbGroupIdScanningPost,size= {}", listFbGroupIdScanningPost.size());


//        String url = "https://www.facebook.com/groups/2308012456093396/";
//        Selenide.open(url);
//        List<SelenideElement> posts = $$x(POST);
//        if (posts.get(0) == null) logger.info("post is null");
//        else {
//            SelenideElement post = posts.get(0);
//            SelenideElement abbr = post.$x(POST_TIMESTAMP);
//            if (abbr == null) logger.info("abbr is null");
//            String utime = abbr.attr("data-utime");
//            logger.info("utime = " + utime);
//            String title = abbr.attr("title");
//            Date createPost = getDateFromTitle(title);
//            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
//            logger.info("createPost: " + sdf.format(createPost));
//        }

//        long utime = 1594368001l;
//        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
//        Date createPost = new DateTime(Long.valueOf(utime)).toDate();
//        logger.info("createPost: " + sdf.format(createPost));
    }

    public Date getDateFromTitle(String timeTitle) throws ParseException {
        // Thursday, 9 July 2020 at 03:50
//        Pattern pattern = Pattern.compile(", ([0-9]{1,2}) ([a-zA-Z]{1,7}) ([0-9]{4}) at ([0-9]{1,2}):([0-9]{1,2})");
//        Matcher matcher = pattern.matcher("Thursday, 9 July 2020 at 03:50");
//        if (matcher.find()) {
//            Map<String, Integer> map = getMapMonth();
//            Integer dateNum = Integer.valueOf(matcher.group(1));
//            String strMonth = matcher.group(2);
//            Integer monthNum = map.get(strMonth);
//            Integer yearNum = Integer.valueOf(matcher.group(3));
//            Integer hourNum = Integer.valueOf(matcher.group(4));
//            Integer minuteNum = Integer.valueOf(matcher.group(5));
//            DateTime dateTime = new DateTime(yearNum, monthNum, dateNum, hourNum, minuteNum);
//            return dateTime.toDate();
//        }
//
//        return new Date();


        SimpleDateFormat sdf = new SimpleDateFormat("E, MMMM dd, yyyy 'at' h:mm a");
        Date date = sdf.parse(timeTitle);
        return date;
    }

    private Map getMapMonth() {
        Map<String, Integer> map = new HashMap<>();
        map.put("January", 1);
        map.put("February", 2);
        map.put("March", 3);
        map.put("April", 4);
        map.put("May", 5);
        map.put("June", 6);
        map.put("July", 7);
        map.put("August", 8);
        map.put("September", 9);
        map.put("October", 10);
        map.put("November", 11);
        map.put("December", 12);
        return map;
    }

    @SneakyThrows
    @Test
    public void saveCookie() {
//        Configuration.browser = BrowserType.CHROME;
        LoginPage loginPage = new LoginPage();
        loginPage.doLogIn("hoatv@yotel.vn", "caigidenhoy");
        Long fbAccountScanId = 100052792650443L;
        CookieService cookieService = new CookieServiceImpl();
        cookieService.saveCookieForAccountFb(fbAccountScanId);
    }

    @Test
    public void setCookie() {
        Long fbAccountScanId = 100052792650443L;
        CookieService cookieService = new CookieServiceImpl();
        cookieService.setCookieForAccountFb(fbAccountScanId);
//        Selenide.open("https://www.facebook.com/groups/2308012456093396/permalink/2832170310344272/");
        WebDriver driver = WebDriverRunner.getWebDriver();
        driver.get("https://www.facebook.com/groups/2308012456093396/permalink/2832170310344272/");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testScan() throws ParseException {
//        String href = "https://www.facebook.com/groups/2308012456093396/permalink/2832112693683367/?comment_id=2832115513683085";
////        Pattern pattern = Pattern.compile(", ([0-9]{1,2}) ([a-zA-Z]{1,7}) ([0-9]{4}) at ([0-9]{1,2}):([0-9]{1,2})");
//        Pattern pattern = Pattern.compile("https://www.facebook.com/groups/([0-9a-zA-z]{1,})/permalink/([0-9]{1,})/\\?comment_id=([0-9]{1,})");
//        Matcher matcher = pattern.matcher(href);
//        if (matcher.find()) {
//            String fbGroupId = matcher.group(1);
//            logger.info("fbGroupId = " + fbGroupId);
//            String fbPostId = matcher.group(2);
//            logger.info("fbPostId = " + fbPostId);
//            String fbCmtId = matcher.group(3);
//            logger.info("fbCmtId = " + fbCmtId);
//        }

        String strTime = "Monday, July 13, 2020 at 8:26 AM";
        Date date = getDateFromTitle(strTime);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        logger.info(sdf.format(date));
    }

    @Test
    public void scanContentForOnePost() throws InterruptedException {
        Date date = DateTimeUtils.getDateFromTitle("1 hr ", new Date());
        System.out.println(date.toString());

//        String link = "https://m.facebook.com/groups/2308012456093396?view=permalink&id=2839427436285226&refid=18&_ft_=qid.6851842709485500147%3Amf_story_key.2839427436285226%3Agroup_id.2308012456093396%3Atop_level_post_id.2839427436285226%3Atl_objid.2839427436285226%3Acontent_owner_id_new.100004426332326%3Apage_id.2308012456093396%3Asrc.22%3Astory_location.6%3Afilter.GroupStoriesByActivityEntQuery%3Atds_flgs.3%3Apage_insights.%7B%222308012456093396%22%3A%7B%22page_id%22%3A2308012456093396%2C%22page_id_type%22%3A%22group%22%2C%22actor_id%22%3A100004426332326%2C%22dm%22%3A%7B%22isShare%22%3A0%2C%22originalPostOwnerID%22%3A0%7D%2C%22psn%22%3A%22EntGroupMallPostCreationStory%22%2C%22post_context%22%3A%7B%22object_fbtype%22%3A657%2C%22publish_time%22%3A1595296472%2C%22story_name%22%3A%22EntGroupMallPostCreationStory%22%2C%22story_fbid%22%3A%5B2839427436285226%5D%7D%2C%22role%22%3A1%2C%22sl%22%3A6%7D%7D&__tn__=%2As-R";
//        Selenide.open(link);
        SelenideElement headerElement = $x("//header");
        SelenideElement contentElement = headerElement.$(By.xpath("following-sibling::*"));
        String content = contentElement.getText();
//        headerElement.

//        System.out.println("content: " + nextSibling.getText());
//        contentElement = Selenide.$x(By.xpath("following-sibling::"))
    }

    @Test
    public void removeCache() throws InterruptedException {
        System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver-v0.27.0-linux64/geckodriver");
        WebDriver driver = WebDriverRunner.getWebDriver();
        driver.navigate().to("about:preferences#privacy");

        List<SelenideElement> clearSiteDataButton = $$x("//*[@id='clearSiteDataButton']");
        System.out.println("clearSiteDataButton.size() = " + clearSiteDataButton.size());
        if (clearSiteDataButton.size() == 0) {
            while (true) {
                Thread.sleep(3000);
            }
        }
        clearSiteDataButton.get(0).click();
        Thread.sleep(3000);

//        Thread.sleep(2000);
//        SelenideElement clearSiteDateCheckboxElement = $x("//*[@id='clearSiteData']");
//        if (clearSiteDateCheckboxElement.exists()) {
//            if ((clearSiteDateCheckboxElement.attr("checked")).equals("true")) {
//                clearSiteDateCheckboxElement.click();
//            } else {
//                System.out.println("clearSiteDateCheckboxElement.attr(\"checked\") = "+clearSiteDateCheckboxElement.attr("checked"));
//            }
//        } else {
//            System.out.println("clearSiteDateCheckboxElement not exit");
//        }


//        String dialog_selector = "#dialogOverlay-0 > vbox:nth-child(1) > browser:nth-child(2)";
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
                "console.log(btnClearElement)" +
                "";
//                "browser.contentDocument.documentElement.querySelector('#clearButton').click();" + dlgtype
//                "console.log(browser)"+

//        String script = "var clearSiteDateElement = document.querySelector('#clearSiteData');" +
////                "var statusCheckedClearSiteData = clearSiteDateElement.attr('checked');" +
//                "console.log(clearSiteDateElement)" +
////                "console.log(statusCheckedClearSiteData)" +
//                "";

        JavascriptExecutor driver1 = (JavascriptExecutor) driver;
        driver1.executeScript(script);
        try {
            driver.switchTo (). alert (). accept ();
        } catch (Throwable t) {
        }
            while (true) {
                Thread.sleep(3000);
            }
    }

    @SneakyThrows
    @Test
    public void disableCacheFirefox() {
        WebDriver driver = WebDriverRunner.getWebDriver();
        driver.navigate().to("about:config");
        SelenideElement btnWaringElement = $x("//button[@id='warningButton']");
        if (!btnWaringElement.exists()) {
            log.debug("//button[@id='warningButton'] not exist");
            return;
        }
        btnWaringElement.click();

        SelenideElement aboutCfgSearchElement = $x("//input[@id='about-config-search']");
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
                break;
            }
        }

//        String dialog_selector = "\"td.cell-edit\"";
//        String script = "const browser = document.querySelector('td.cell-edit');" +
////        String script = "const browser = document.querySelector('td.cell-edit');" +
////                "btn.click();" ;
//                "browser.contentDocument.documentElement.querySelector('.button-toggle').click();";
//
//        JavascriptExecutor driver1 = (JavascriptExecutor) driver;
//        driver1.executeScript(script);

//        Thread.sleep(60000);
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

    @SneakyThrows
    boolean checkDisabledCacheFirefox() {
        WebDriver driver = WebDriverRunner.getWebDriver();
        driver.navigate().to("about:config");
        SelenideElement btnWaringElement = $x("//button[@id='warningButton']");
        if (!btnWaringElement.exists()) {
            log.debug("//button[@id='warningButton'] not exist");
            return false;
        }
        btnWaringElement.click();

        SelenideElement aboutCfgSearchElement = $x("//input[@id='about-config-search']");
        if (!aboutCfgSearchElement.exists()) {
            log.error("//input[@id='about-config-search'] not exist");
            return false;
        }
        aboutCfgSearchElement.setValue("browser.cache.disk.enable");
        Thread.sleep(3000);

        if (getValueEnableCacheFirefox() == true) {
            System.out.println("true");
            return false;
        } else {
            System.out.println("fale");
            return true;
        }
    }

    @SneakyThrows
    @Test
    public void testA(){
        System.setProperty("webdriver.gecko.driver","/home/hoatran/Downloads/geckodriver/geckodriver-v0.27.0-linux64/geckodriver");
        disableCacheFirefox();
        checkDisabledCacheFirefox();
        Thread.sleep(60000);
    }
}


