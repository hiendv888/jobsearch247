package vn.yotel.jobsearch247.cms.web.controller;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.google.common.base.Strings;
import com.google.common.cache.Cache;
import com.google.gson.Gson;
import jnr.ffi.annotations.In;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.jobsearch247.cms.AppParamsCms;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.*;
import vn.yotel.jobsearch247.core.model.OrderGetInfoModel;
import vn.yotel.jobsearch247.core.repository.FbCommentRepo;
import vn.yotel.jobsearch247.core.service.*;
import vn.yotel.jobsearch247.core.util.DateTimeUtils;

import javax.annotation.Resource;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Selenide.*;

@Controller
@RequestMapping(value = "/public")
@Slf4j
public class TestController {
    // 430155
    Logger logger = LoggerFactory.getLogger(TestController.class);

    @Resource private FbGroupService fbGroupService;
    @Resource private FbAccountScanService fbAccountScanService;
    @Resource RptSummaryPostDailyService rptSummaryPostDailyService;
    @Resource CharacterSpecialService characterSpecialService;
    @Resource FbCommentService fbCommentService;
    @Resource AppParamsCms appParamsCms;
    @Resource FbCommentRepo fbCommentRepo;

    @RequestMapping(value = "listFeedAcc")
    public String listFeedAcc() {
        return "listFeedAcc";
    }

    List<FbGroup> fbGroupList;
    boolean requireStop = false;
    Long fbAccountId = 100052792650443l;
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    class TestData {
        public Integer distanceMinutes;
        public BigInteger amount;
    }

    @Resource EnterpriseService enterpriseService;

    @SneakyThrows
    @RequestMapping(value = "/testFeed")
    @ResponseBody
    public String testFeedAcc() {
        FbGroupPost fbGroupPost = fbGroupPostService.getOneRecruitPostByFbGroupId("469383163393248");
        log.debug("{}, {}", fbGroupPost.getFbGroupId(),fbGroupPost.getOriginalPostContent());
        Thread.sleep(10000000);
        System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver-v0.27.0-linux64/geckodriver");
        open("https://m.facebook.com/");

        String cookies = "fr=1mB0KNAzGNNNImqbE.AWWfA7CBwh9cEi1mRYbcRmRS3jU.Bf3Bnn.Sx.AAA.0.0.Bf3Bny.AWWXPJNmyZI; sb=5xncX-ddxryb70LmXd_M7n6b; datr=5xncXwL7mc9lACNqZkf9HygA; wd=1920x940; c_user=100037468844198; xs=50%3AeQw3lxz5qq-QQg%3A2%3A1608260082%3A4465%3A6232; spin=r.1003122107_b.trunk_t.1608260084_s.1_v.2_";
        List<Cookie> listCookie = new ArrayList<>();
        String[] arrCookie = cookies.split(";");
        for (String strOneCookie : arrCookie) {
            try {
                strOneCookie = strOneCookie.trim();
                String[] fields = strOneCookie.split("=");
                WebDriverRunner.getWebDriver().manage().addCookie(new Cookie(fields[0].trim(), fields[1].trim()));
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }
        open("https://m.facebook.com/groups/1239628419512728/permalink/2166492683492959/");
        Thread.sleep(3000);
        checkAndFeedAcc();
        return "okie";
    }

    void checkAndFeedAcc() {
        try {
            if (true) {
                Random random = new Random();
                Integer numberAction = random.nextInt(4);

                boolean feedSuccess = false;
                numberAction = 0;
                if (numberAction == 0) {
                    // action cmt

                    SelenideElement inputCmtElement = $x("//textarea[@id='composerInput']");
                    if (inputCmtElement.exists()) {
                        FbGroupPost fbGroupPost = fbGroupPostService.getOneRecruitPost();
                        inputCmtElement.setValue(fbGroupPost.getOriginalPostContent());
                        Thread.sleep(5000);

                        SelenideElement btnSubmitCmtElement = $x("//button[@name='submit']");
                        if (btnSubmitCmtElement.exists()) {
                            btnSubmitCmtElement.click();
                        }
                        feedSuccess = true;
                        logger.info("cmt action success!");
                    } else {
                        logger.error("input cmt element not exist!");
                        WebDriver driver = WebDriverRunner.getWebDriver();
                        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;

                        jsExecutor.executeScript("window.open('about:blank','_blank');");
                        List<String> tabs = new ArrayList<String>(driver.getWindowHandles());
                        driver.switchTo().window(tabs.get(1));
                        try {
                            open("https://m.facebook.com/2617235685170280");
                            joinGroup();
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        } finally {
                            driver.close();
                            tabs = new ArrayList<String>(driver.getWindowHandles());
                            driver.switchTo().window(tabs.get(0));
                        }
                    }
                }

                List<SelenideElement> listLikeElement = $$x("//a[text()='Thích']");
                if (listLikeElement.size() > 0 && !feedSuccess) {
                    // action like
                    Integer positionLike = random.nextInt(listLikeElement.size() - 1);
                    listLikeElement.get(positionLike).click();
                    feedSuccess = true;
                    logger.info("action like success!");
                }

//                if (feedSuccess) {
//                    Integer plusMinute = random.nextInt(30);
//                    timeFeedNext = new DateTime().plusMinutes(60 + plusMinute).toDate();
//                    FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
//                    fbAccountScan.setTimeFeedNext(timeFeedNext);
//                    fbAccountScanService.update(fbAccountScan);
//                }
            }
        } catch (Throwable t) {
            logger.error("action like fail,  {}", t);
        }
    }

    void joinGroup() {
        try {
            SelenideElement btnJoinGroupElement = $x("//button[@use='special']");
            if (btnJoinGroupElement.exists()) {
                String url1 = WebDriverRunner.getWebDriver().getCurrentUrl();
                logger.debug("url1 {}", url1);
                btnJoinGroupElement.click();
                Thread.sleep(10000);
                String url2 = WebDriverRunner.getWebDriver().getCurrentUrl();
                logger.debug("url2 {}", url2);

                logger.debug("url1.equals(url2) {}", url1.equals(url2));
                if (!url1.equals(url2)) {
                    List<SelenideElement> textareaElements = $$x("//textarea");
                    logger.debug("textareaElements.size() {}", textareaElements.size());
                    for (SelenideElement eachTextareaElement : textareaElements) {
                        eachTextareaElement.setValue("ok");
                    }
                    Thread.sleep(5000);
                    SelenideElement btnSendElement = $x("//button[@use='primary']");
                    logger.debug("btnSendElement.exists() {}", btnSendElement.exists());
                    if (btnSendElement.exists()) {
                        btnSendElement.click();
                        Thread.sleep(500000);
                    }
                }
            }
        } catch (Throwable t) {
            logger.error("{}", t);
        }
    }

    @RequestMapping(value ="/scanMsisdnFromContactName")
    @ResponseBody
    public String scanMsisidnFromContacName() {
        List<Enterprise> listNoMsisdn = enterpriseService.getAllMuabanNoMsisidn();
        Pattern pattern = Pattern.compile("([0-9]{10})");
        for (Enterprise enterprise : listNoMsisdn) {
            String contactName = enterprise.getContactName();
            if (!Strings.isNullOrEmpty(contactName)) {
                contactName = contactName.replaceAll("\\.", "");
                Matcher matcher = pattern.matcher(contactName);
                if (matcher.find()) {
                    String msisdn = matcher.group();
                    log.debug("msisdn: {}", msisdn);
                    enterprise.setMsisdn(msisdn);
                    enterpriseService.update(enterprise);
                }
            }
        }
        return "success!";
    }

    @RequestMapping(value = "scanEnterprisePostLinkMuaban")
    @ResponseBody
    public String scanEnterprisePostLinkMuaban() {
        Thread thread = new Thread(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                boolean success = false;
                while (!success) {
                    Date timeNextRestartDriver = new DateTime().plusMinutes(5).toDate();
                    success = scanEnterprisePostLinkMuaban1(timeNextRestartDriver);
                }
            }
        });
        thread.start();
        return "scanning!";
    }

    @SneakyThrows
    boolean scanEnterprisePostLinkMuaban1(Date timeNextRestartDriver) {
        System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver-v0.27.0-linux64/geckodriver");
        System.setProperty("webdriver.firefox.bin", "/home/hoatran/Downloads/firefox-79.0/firefox/firefox");
        System.out.println(System.getProperty("webdriver.firefox.bin"));
        FirefoxOptions firefoxOptions = new FirefoxOptions();

        FirefoxProfile firefoxProfile = new FirefoxProfile();
        firefoxProfile.setPreference("browser.cache.disk.enable", false);

        firefoxProfile.setPreference("app.update.auto", false);
        firefoxProfile.setPreference("app.update.checkInstallTime", false);
        firefoxProfile.setPreference("general.useragent.override",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:83.0) Gecko/20100101 Firefox/83.0");

        firefoxOptions.setProfile(firefoxProfile);
        FirefoxDriver firefoxDriver = new FirefoxDriver(firefoxOptions);
        WebDriverRunner.setWebDriver(firefoxDriver);

        Integer page = sysParamService.getAsLong("_PAGE_NUMBER_SCAN_ENTERPRISE_", 1l).intValue();
        boolean forceStop = false;
        while (!forceStop) {
//            log.debug("page = {}", page);
            open("https://muaban.net/viec-tim-nguoi-ha-noi-l24-c11?cp="+page);
//            open("https://muaban.net/viec-tim-nguoi-dong-nai-l19-c11?cp="+page);
//            open("https://muaban.net/viec-tim-nguoi-hai-duong-l27-c11?cp="+page);
//            open("https://muaban.net/viec-tim-nguoi-bac-ninh-l06-c11?cp="+page);
//            open("https://muaban.net/viec-tim-nguoi-hai-phong-l28-c11?cp="+page);
//            open("https://muaban.net/viec-tim-nguoi-ho-chi-minh-l59-c11?cp="+page);
//                    open("https://muaban.net/viec-lam-tuyen-sinh-ha-noi-l24-c1?cp="+page);
//                    log.debug("https://muaban.net/viec-lam-tuyen-sinh-ha-noi-l24-c1?cp={}", page);
            List<SelenideElement> listPost = $$x("//div[@class='list-item-container list-item-container--null']//a[@class='list-item__link list-item__link--null']");
            System.out.println("listPost.size()" + listPost.size());
            if (listPost.size() == 0) {
                forceStop = true;
            }
            List<Enterprise> listNew = new ArrayList<>();
            for (SelenideElement eachPost : listPost) {
                String link = eachPost.attr("href");
                if (!Strings.isNullOrEmpty(link)) {
//                            log.debug("----------------------------------------------------------");
//                            log.debug("length() = {}, {}", link.length(), link);

                    String linkLong = null;
                    if (link.length() > 170) {
                        linkLong = link;
                        log.debug("linkLong: {}", linkLong);
                        link = linkLong.substring(link.length()-169, link.length());
                        log.debug("link: {}", link);
                    }

                    Enterprise foundFromDbByLink = enterpriseService.findOneByLink(link);
                    if (foundFromDbByLink == null) {
                        Enterprise enterprise = new Enterprise();
                        enterprise.setLink(link);
                        enterprise.setLinkLong(linkLong);
                        enterprise.setStatus(3);
                        listNew.add(enterprise);
                    }
                }

            }

            log.debug("page {}, new post size: {}", page, listNew.size());
            if (listNew.size() > 0) {
                enterpriseService.getDAO().save(listNew);
            }
            page++;
            sysParamService.createOrUpdate("_PAGE_NUMBER_SCAN_ENTERPRISE_", String.valueOf(Long.valueOf(page)));
            if (new Date().after(timeNextRestartDriver)) {
                WebDriverRunner.getWebDriver().quit();
                return false;
            }
            Thread.sleep(500);
        }
        return true;
    }

    @RequestMapping(value = "scanEnterprisePostLinkChoTot")
    @ResponseBody
    public String scanEnterprisePostLinkChoTot() {
        Thread thread = new Thread(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                boolean success = false;
                while (!success) {
                    Date timeNextRestartDriver = (new DateTime().plusMinutes(5)).toDate();
                    success = scanEnterprisePostLinkChoTot1(timeNextRestartDriver);
                }
            }
        });
        thread.start();
        return "scanning!";
    }

//
    @SneakyThrows
    boolean scanEnterprisePostLinkChoTot1(Date timeForceRestartDriver) {
        System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver-v0.27.0-linux64/geckodriver");
        System.setProperty("webdriver.firefox.bin", "/home/hoatran/Downloads/firefox-79.0/firefox/firefox");
        System.out.println(System.getProperty("webdriver.firefox.bin"));
        FirefoxOptions firefoxOptions = new FirefoxOptions();

        FirefoxProfile firefoxProfile = new FirefoxProfile();
        firefoxProfile.setPreference("browser.cache.disk.enable", false);

        firefoxProfile.setPreference("app.update.auto", false);
        firefoxProfile.setPreference("app.update.checkInstallTime", false);
        firefoxProfile.setPreference("general.useragent.override",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:83.0) Gecko/20100101 Firefox/83.0");

        firefoxOptions.setProfile(firefoxProfile);
        FirefoxDriver firefoxDriver = new FirefoxDriver(firefoxOptions);
        WebDriverRunner.setWebDriver(firefoxDriver);

        Integer page = sysParamService.getAsLong("_PAGE_NUMBER_SCAN_ENTERPRISE_", 1l).intValue();
        boolean forceStop = false;
        while (!forceStop) {
            log.debug("page = {}", page);
            open("https://www.chotot.com/dong-nai/viec-lam?page="+page);
//            open("https://www.chotot.com/binh-duong/viec-lam?page="+page);
//            open("https://www.chotot.com/hai-duong/viec-lam?page="+page);
//            open("https://www.chotot.com/bac-ninh/viec-lam?page="+page);
//            open("https://www.chotot.com/hai-phong/viec-lam?page="+page);
//            open("https://www.chotot.com/tp-ho-chi-minh/viec-lam?page="+page);
//                    log.debug("https://www.chotot.com/ha-noi/danh-sach-viec-lam?page={}", page);
//                    List<SelenideElement> listPost = $$x("//ul//div[@role='button' and @tabindex='0']//a[@class='adItem___2GCVQ']");
            List<SelenideElement> listPost = $$x("//div[@class='item___29hLU col-xs-6 col-sm-4']//div[@class='thumbnailWrapper___1Q1wS']//a");
            System.out.println("listPost.size()" + listPost.size());
            if (listPost.size() == 0) {
                forceStop = true;
            }
            List<Enterprise> listNew = new ArrayList<>();
            for (SelenideElement eachPost : listPost) {
                String link = eachPost.attr("href");
                if (!Strings.isNullOrEmpty(link)) {
//                            log.debug("----------------------------------------------------------");
//                            log.debug("length() = {}, {}", link.length(), link);

                    String linkLong = null;
                    if (link.length() > 170) {
                        linkLong = link;
                        log.debug("linkLong: {}", linkLong);
                        link = linkLong.substring(link.length()-169, link.length());
                        log.debug("link: {}", link);
                    }

                    Enterprise foundFromDbByLink = enterpriseService.findOneByLink(link);
                    if (foundFromDbByLink == null) {
                        Enterprise enterprise = new Enterprise();
                        enterprise.setLink(link);
                        enterprise.setLinkLong(linkLong);
                        enterprise.setStatus(0);
                        listNew.add(enterprise);
                    }
                }

            }

            if (listNew.size() > 0) {
                enterpriseService.getDAO().save(listNew);
            }
            page++;
            sysParamService.createOrUpdate("_PAGE_NUMBER_SCAN_ENTERPRISE_", String.valueOf(Long.valueOf(page)));
            Thread.sleep(500);
            if ((new Date()).after(timeForceRestartDriver)) {
                WebDriverRunner.getWebDriver().quit();
                return false;
            }
        }
        return true;
    }

    Queue<Enterprise> queueScanInfoMuaban = new ConcurrentLinkedQueue<>();

    @RequestMapping(value = "scanMsisdnEnterpriseMuaban")
    @ResponseBody
    public String scanMsisdnEnterpriseMuaban() {
        Thread thread = new Thread(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                if (queueScanInfoMuaban.size() == 0) {
                    List<Enterprise> allForScanInfoMuaban = enterpriseService.getAllForScanMsisdnMuaban();
                    for (Enterprise enterprise : allForScanInfoMuaban) {
                        queueScanInfoMuaban.offer(enterprise);
                    }
                }
                boolean success = false;
                while (!success) {
                    Date timeNextRestartDriver = new DateTime().plusMinutes(5).toDate();
                    success = scanMsisdnEnterpriseMuaban1(timeNextRestartDriver);
                    if (success) {
                        if (queueScanInfoMuaban.size() == 0) {
                            List<Enterprise> allForScanInfoMuaban = enterpriseService.getAllForScanMsisdnMuaban();
                            if (allForScanInfoMuaban.size() > 0) {
                                for (Enterprise enterprise : allForScanInfoMuaban) {
                                    queueScanInfoMuaban.offer(enterprise);
                                }
                                success = false;
                            }
                        }
                    }
                }
            }
        });
        thread.start();
        return "scanning!";
    }

    @SneakyThrows
    public boolean scanMsisdnEnterpriseMuaban1(Date timeNextRestartDriver) {
//        System.setProperty("webdriver.gecko.driver", "geckodriver");
//        Configuration.headless= true;

        System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver-v0.27.0-linux64/geckodriver");
        System.setProperty("webdriver.firefox.bin", "/home/hoatran/Downloads/firefox-79.0/firefox/firefox");
        System.out.println(System.getProperty("webdriver.firefox.bin"));
        FirefoxOptions firefoxOptions = new FirefoxOptions();

        FirefoxProfile firefoxProfile = new FirefoxProfile();
        firefoxProfile.setPreference("browser.cache.disk.enable", false);

        firefoxProfile.setPreference("app.update.auto", false);
        firefoxProfile.setPreference("app.update.checkInstallTime", false);
        firefoxProfile.setPreference("general.useragent.override",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:83.0) Gecko/20100101 Firefox/83.0");

        firefoxOptions.setProfile(firefoxProfile);
        FirefoxDriver firefoxDriver = new FirefoxDriver(firefoxOptions);
        WebDriverRunner.setWebDriver(firefoxDriver);

        Enterprise enterprise = null;
        boolean forceStop = false;
        do {
            enterprise = queueScanInfoMuaban.poll();
            if (enterprise != null) {
                String link = null;
                if (!Strings.isNullOrEmpty(enterprise.getLinkLong())) {
                    link = enterprise.getLinkLong();
                } else {
                    link = enterprise.getLink();
                }
                open(link);
                log.info("muaban id: {}", enterprise.getId());
//                log.info(link);

                /** scan msisdn */
                if (enterprise.getMsisdn() == null) {
                    String msisdn = "";
                    try {

                        SelenideElement msisdnInfoElement = $x("//div[@class='mobile-container__value']//span");
                        if (msisdnInfoElement.exists()) {
                            msisdn = msisdnInfoElement.attr("mobile");
                            log.debug("muaban msisdn: {}", msisdn);
                        } else {
                            log.debug("msisdnInfoElement.exists() == false");
                            SelenideElement removeInfoElement = $x("//span[text()='Rất tiếc trang bạn muốn tìm kiếm không tồn tại hoặc tin đăng đã hết hạn!']");
                            log.debug("removeInfoElement.exists() {}", removeInfoElement.exists());
                            if (removeInfoElement.exists()) {
                                enterprise.setStatus(-1);
                                enterpriseService.update(enterprise);
                                continue;
                            } else {

                            }
                        }
                    } catch (Throwable t) {

                    }
                    enterprise.setMsisdn(msisdn);
                }

                /** contact_name : tên liên hệ */
                try {
                    SelenideElement contactNameElement = $x("//div[@class='user-info__fullname']");
                    if (contactNameElement.exists()) {
                        String contactName = contactNameElement.text();
                        enterprise.setContactName(contactName);
                    }
                } catch (Throwable t) {
                    SelenideElement removeInfoElement = $x("//b[text()='Tin đăng không tồn tại hoặc bị ẩn']");
                    if (removeInfoElement.exists()) {
//                        statusRemove = true;
                    }
                    log.error("{}", t);
                }

//                if (statusRemove) {
//                    enterprise.setStatus(-1);
//                    enterpriseService.update(enterprise);
//                    continue;
//                }

                /** company_name: tên công ty */
                try {
//                    SelenideElement companyLabelElement = $x("//span[text()='Tên công ty: ']");
//                    if (companyLabelElement.exists()) {
//                        String companyName = companyLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
//                        enterprise.setCompanyName(companyName);
//                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** address: địa chỉ */
                try {
                    SelenideElement h5AddressElement = $x("//span[@class='location-clock__location']");
                    if (h5AddressElement.exists()) {
                        String address = h5AddressElement.text();
                        enterprise.setAddress(address);
                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** province: tỉnh thành */
                try {
                    SelenideElement meta2Element = $x("//li//meta[@content='2']");
                    if (meta2Element.exists()) {
                        String province = meta2Element.parent().$x(".//a//span").text();
                        enterprise.setProvince(province);
                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** district: quận huyện */
                try {
                    SelenideElement meta3Element = $x("//li//meta[@content='3']");
                    if (meta3Element.exists()) {
                        String district = meta3Element.parent().$x(".//a//span").text();
                        enterprise.setDistrict(district);
                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** job_type: Loại việc, ngành nghề */
                try {
                    SelenideElement meta5Element = $x("//li//meta[@content='6']");
                    if (meta5Element.exists()) {
                        String jobType = meta5Element.parent().$x(".//a//span").text();
                        enterprise.setJobType(jobType);
                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** title_post: tiêu đề post */
                try {
                    String titlePost = $x("//h1[@class='title']").text();
                    enterprise.setTitlePost(titlePost);
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** salary: mức lương */
                try {
                    SelenideElement salaryElement = $x("//div[@class='price-container__value']");
                    if (salaryElement.exists()) {
                        String salary = salaryElement.text();
                        enterprise.setSalary(salary);
                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** salary_type: Hình thức trả lương */
                try {
//                    SelenideElement salaryTypeLabelElement = $x("//span[text()='Hình thức trả lương: ']");
//                    if (salaryTypeLabelElement.exists()) {
//                        String salaryType = salaryTypeLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
//                        enterprise.setSalaryType(salaryType);
//                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** work_time_type: thời gian làm việc */
                try {
                    SelenideElement workTimeTypeLabelElement = $x("//div[text()='Loại hình công việc:']");
                    if (workTimeTypeLabelElement.exists()) {
                        String workTimeType = workTimeTypeLabelElement.parent().$x(".//div[@class='tech-item__value']").text();
                        enterprise.setWorkTimeType(workTimeType);
                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** experience: kinh nghiệm */
                try {
//                    SelenideElement experienceLabelElement = $x("//span[text()='Kinh nghiệm: ']");
//                    if (experienceLabelElement.exists()) {
//                        String experience = experienceLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
//                        enterprise.setExperience(experience);
//                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** need_gender: giới tính cần tuyển */
                try {
//                    SelenideElement needGenderLabelElement = $x("//span[text()='Giới tính: ']");
//                    if (needGenderLabelElement.exists()) {
//                        String needGender = needGenderLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
//                        enterprise.setNeedGender(needGender);
//                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** amount_need: số lượng cần tuyển */
                try {
//                    SelenideElement amountNeedLabelElement = $x("//span[text()='Số lượng tuyển dụng: ']");
//                    if (amountNeedLabelElement.exists()) {
//                        String amountNeed = amountNeedLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
//                        enterprise.setAmountNeed(amountNeed);
//                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** min_education: học vấn tối thiểu */
                try {
//                    SelenideElement minEducationLabelElement = $x("//span[text()='Học vấn tối thiểu: ']");
//                    if (minEducationLabelElement.exists()) {
//                        String minEducation = minEducationLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
//                        enterprise.setMinEducation(minEducation);
//                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** skill: kỹ năng, chứng chỉ */
                try {
//                        SelenideElement minEducationLabelElement = $x("//span[text()='Học vấn tối thiểu: ']");
//                        String minEducation = minEducationLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** min_age: độ tuổi tối thiểu */
                try {
                    SelenideElement minAgeLabelElement = $x("//div[text()='Tuổi:']");
                    if (minAgeLabelElement.exists()) {
                        String minAge = minAgeLabelElement.parent().$x(".//div[@class='tech-item__value']").text();
                        enterprise.setMinAge(minAge);
                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** max_age: độ tuổi tối đa */
                try {
//                    SelenideElement maxAgeLabelElement = $x("//span[text()='Tuổi tối đa: ']");
//                    if (maxAgeLabelElement.exists()) {
//                        String maxAge = maxAgeLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
//                        enterprise.setMaxAge(maxAge);
//                    }
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                /** content_post */
                try {
                    String contentPost = $x("//div[@class='body-container']").text();
                    enterprise.setContentPost(contentPost);
                } catch (Throwable t) {
                    log.error("{}", t);
                }

                log.info("scan enterprise: contactName: {}, companyName: {}, address: {}, province: {}, district: {}, jobType: {}", enterprise.getContactName(),
                        enterprise.getCompanyName(), enterprise.getAddress(), enterprise.getProvince(), enterprise.getDistrict(), enterprise.getJobType());
                enterprise.setStatus(1);
                try {
                    enterpriseService.update(enterprise);
                } catch (Throwable t) {
                    String msisdn = enterprise.getMsisdn();
                    enterprise = enterpriseService.findOne(enterprise.getId());
                    if (Strings.isNullOrEmpty(enterprise.getMsisdn()) && !Strings.isNullOrEmpty(msisdn) && msisdn.length() < 14) {
                        enterprise.setMsisdn(msisdn);
                    }
                    enterprise.setStatus(-2);
                    enterpriseService.update(enterprise);
                }
                Thread.sleep(500);
            }
        } while (enterprise != null);
        return true;
    }

    Queue<Enterprise> queueScanMsisdnChotot = new ConcurrentLinkedQueue<>();

    @RequestMapping(value = "scanMsisdnEnterpriseChoTot")
    @ResponseBody
    public String scanMsisdnEnterpriseChoTot() {
        if (queueScanMsisdnChotot.size() == 0) {
            List<Enterprise> allForScanMsisdn = enterpriseService.getAllForScanMsisdnChoTot();
            for (Enterprise enterprise : allForScanMsisdn) {
                queueScanMsisdnChotot.offer(enterprise);
            }
        }
        Thread thread = new Thread(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                boolean success = false;
                while (!success) {
                    Date timeNextRestartDriver = (new DateTime()).plusMinutes(5).toDate();
                    success = scanMsisdnChotot(timeNextRestartDriver);
                    if (success) {
                        if (queueScanMsisdnChotot.size() == 0) {
                            List<Enterprise> allForScanMsisdn = enterpriseService.getAllForScanMsisdnChoTot();
                            if (allForScanMsisdn.size() > 0) {
                                for (Enterprise enterprise : allForScanMsisdn) {
                                    queueScanMsisdnChotot.offer(enterprise);
                                }
                                Thread.sleep(10000);
                                success = false;
                            }
                        }
                    }
                }
            }
        });
        thread.start();
        return "scanning!";
    }

    @SneakyThrows
    boolean scanMsisdnChotot (Date timeForceRestartDriver) {
//        System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver-v0.27.0-linux64/geckodriver");
        System.setProperty("webdriver.gecko.driver", "geckodriver");
        Configuration.headless= true;
        JavascriptExecutor javascriptExecutor = null;
//        System.setProperty("webdriver.firefox.bin", "/home/hoatran/Downloads/firefox-79.0/firefox/firefox");
//        System.out.println(System.getProperty("webdriver.firefox.bin"));
//        FirefoxOptions firefoxOptions = new FirefoxOptions();
//
//        FirefoxProfile firefoxProfile = new FirefoxProfile();
//        firefoxProfile.setPreference("browser.cache.disk.enable", false);
//
//        firefoxProfile.setPreference("app.update.auto", false);
//        firefoxProfile.setPreference("app.update.checkInstallTime", false);
//        firefoxProfile.setPreference("general.useragent.override",
//                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:83.0) Gecko/20100101 Firefox/83.0");
//
//        firefoxOptions.setProfile(firefoxProfile);
//        FirefoxDriver firefoxDriver = new FirefoxDriver(firefoxOptions);
//        WebDriverRunner.setWebDriver(firefoxDriver);

        Enterprise enterprise = null;
        boolean isFirst = true;
        do {
//                    enterprise = enterpriseService.getOneForScanMsisdnChoTot();
            enterprise = queueScanMsisdnChotot.poll();
            if (enterprise != null) {
                try {
                    boolean statusRemove = false;
                    String link = null;
                    if (!Strings.isNullOrEmpty(enterprise.getLinkLong())) {
                        link = enterprise.getLinkLong();
                    } else {
                        link = enterprise.getLink();
                    }
                    open(link);
                    log.info("chotot id: {}", enterprise.getId());
                    if (isFirst) {
                        isFirst = false;
                        javascriptExecutor = (JavascriptExecutor) WebDriverRunner.getWebDriver();
//                        Thread.sleep(5000);
                    }
                    javascriptExecutor.executeScript("window.scrollTo(0, document.body.scrollHeight)");
//                    Thread.sleep(1000);
//                        log.info(link);

                    /** scan msisdn */
                    if (enterprise.getMsisdn() == null) {
                        String msisdn = "";
                        try {

                            SelenideElement linkContactElement = $x("//linkcontact");
                            if (linkContactElement.exists()) {
                                linkContactElement.click();
                                Thread.sleep(1200);
                            }

                            SelenideElement msisdnInfoElement = $x("//linkcontact//strong");
                            if (msisdnInfoElement.exists()) {
                                msisdn = msisdnInfoElement.text();
                                log.debug("chotot msisdn: {}", msisdn);
                            }
                        } catch (Throwable t) {
                            try {
                                SelenideElement showPhoneBtnElement = $x("//div[@class='showPhoneButton___2eg4y']");
                                if (showPhoneBtnElement.exists()) {
                                    showPhoneBtnElement.click();
                                    msisdn = showPhoneBtnElement.$x(".//span").text();
                                }
                            } catch (Throwable t2) {
                                SelenideElement removeInfoElement = $x("//b[text()='Tin đăng không tồn tại hoặc bị ẩn']");
                                if (removeInfoElement.exists()) {
                                    enterprise.setStatus(-1);
                                    enterpriseService.update(enterprise);
                                    continue;
                                }

                            }
                        }
                        enterprise.setMsisdn(msisdn);
                    }

                    /** contact_name : tên liên hệ */
                    try {
                        List<SelenideElement> lst = $$x("//div[@class='nameDiv___2aJ46']//b");
                        String contactName = lst.get(lst.size()-1).text();
                        enterprise.setContactName(contactName);
                    } catch (Throwable t) {
                        SelenideElement removeInfoElement = $x("//b[text()='Tin đăng không tồn tại hoặc bị ẩn']");
                        if (removeInfoElement.exists()) {
                            statusRemove = true;
                        }
                        log.error("{}", t);
                    }

                    if (statusRemove) {
                        enterprise.setStatus(-1);
                        enterpriseService.update(enterprise);
                        continue;
                    }

                    /** company_name: tên công ty */
                    try {
                        SelenideElement companyLabelElement = $x("//span[text()='Tên công ty: ']");
                        if (companyLabelElement.exists()) {
                            String companyName = companyLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setCompanyName(companyName);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** address: địa chỉ */
                    try {
                        SelenideElement h5AddressElement = $x("//h5[@class='legend___1p_wF']");
                        if (h5AddressElement.exists()) {
                            String address = h5AddressElement.parent().$x(".//div//div[@class='media-body media-middle']//span").text();
                            enterprise.setAddress(address);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** province: tỉnh thành */
                    try {
                        SelenideElement meta2Element = $x("//li//meta[@content='2']");
                        if (meta2Element.exists()) {
                            String province = meta2Element.parent().$x(".//a//span").text();
                            enterprise.setProvince(province);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** district: quận huyện */
                    try {
                        SelenideElement meta3Element = $x("//li//meta[@content='3']");
                        if (meta3Element.exists()) {
                            String district = meta3Element.parent().$x(".//a//span").text();
                            enterprise.setDistrict(district);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** job_type: Loại việc, ngành nghề */
                    try {
                        SelenideElement meta5Element = $x("//li//meta[@content='5']");
                        if (meta5Element.exists()) {
                            String jobType = meta5Element.parent().$x(".//a//span").text();
                            enterprise.setJobType(jobType);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** title_post: tiêu đề post */
                    try {
                        String titlePost = $x("//h1[@class='adTilte___3UqYW']").text();
                        enterprise.setTitlePost(titlePost);
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** salary: mức lương */
                    try {
                        String salary = $x("//span[@class='price___2UkjD']//span[@itemprop='price']").text();
                        enterprise.setSalary(salary);
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** salary_type: Hình thức trả lương */
                    try {
                        SelenideElement salaryTypeLabelElement = $x("//span[text()='Hình thức trả lương: ']");
                        if (salaryTypeLabelElement.exists()) {
                            String salaryType = salaryTypeLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setSalaryType(salaryType);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** work_time_type: thời gian làm việc */
                    try {
                        SelenideElement workTimeTypeLabelElement = $x("//span[text()='Loại công việc: ']");
                        if (workTimeTypeLabelElement.exists()) {
                            String workTimeType = workTimeTypeLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setWorkTimeType(workTimeType);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** experience: kinh nghiệm */
                    try {
                        SelenideElement experienceLabelElement = $x("//span[text()='Kinh nghiệm: ']");
                        if (experienceLabelElement.exists()) {
                            String experience = experienceLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setExperience(experience);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** need_gender: giới tính cần tuyển */
                    try {
                        SelenideElement needGenderLabelElement = $x("//span[text()='Giới tính: ']");
                        if (needGenderLabelElement.exists()) {
                            String needGender = needGenderLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setNeedGender(needGender);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** amount_need: số lượng cần tuyển */
                    try {
                        SelenideElement amountNeedLabelElement = $x("//span[text()='Số lượng tuyển dụng: ']");
                        if (amountNeedLabelElement.exists()) {
                            String amountNeed = amountNeedLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setAmountNeed(amountNeed);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** min_education: học vấn tối thiểu */
                    try {
                        SelenideElement minEducationLabelElement = $x("//span[text()='Học vấn tối thiểu: ']");
                        if (minEducationLabelElement.exists()) {
                            String minEducation = minEducationLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setMinEducation(minEducation);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** skill: kỹ năng, chứng chỉ */
                    try {
//                        SelenideElement minEducationLabelElement = $x("//span[text()='Học vấn tối thiểu: ']");
//                        String minEducation = minEducationLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** min_age: độ tuổi tối thiểu */
                    try {
                        SelenideElement minAgeLabelElement = $x("//span[text()='Tuổi tối thiểu: ']");
                        if (minAgeLabelElement.exists()) {
                            String minAge = minAgeLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setMinAge(minAge);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** max_age: độ tuổi tối đa */
                    try {
                        SelenideElement maxAgeLabelElement = $x("//span[text()='Tuổi tối đa: ']");
                        if (maxAgeLabelElement.exists()) {
                            String maxAge = maxAgeLabelElement.parent().$x(".//span[@class='adParamValue___2xfwb']").text();
                            enterprise.setMaxAge(maxAge);
                        }
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                    /** content_post */
                    try {
                        String contentPost = $x("//p[@class='adBody___ev-xe']").text();
                        enterprise.setContentPost(contentPost);
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                } catch (Throwable t) {
                    log.error("{}", t);
                }

                try {
                    log.info("scan enterprise: contactName: {}, companyName: {}, address: {}, province: {}, district: {}, jobType: {}", enterprise.getContactName(),
                            enterprise.getCompanyName(), enterprise.getAddress(), enterprise.getProvince(), enterprise.getDistrict(), enterprise.getJobType());
                    enterprise.setStatus(1);
                    enterpriseService.update(enterprise);
                } catch (Throwable t) {
                    log.error("{}", t);
                    enterprise = enterpriseService.findOne(enterprise.getId());
                    enterprise.setStatus(-2);
                    enterpriseService.update(enterprise);
                }
//                Thread.sleep(150000000);
//                        Thread.sleep(1000);
            }
            if ((new Date()).after(timeForceRestartDriver)) {
                WebDriverRunner.getWebDriver().quit();
                return false;
            }
        } while (enterprise != null);
        return true;
    }


    @RequestMapping(value = "/analysisTime")
    @ResponseBody
    public Map t() {
        Map<Integer, BigInteger> listResult = new HashMap<>();
        List<Object[]> listObject = fbCommentRepo.getForAnalysisTime();
        List<TestData> listData = new ArrayList<>();
        for (Object[] o : listObject) {
            Integer distanceMinutes = Integer.valueOf((String) o[0]);
//            if (distanceMinutes > 0) {
            if (true) {
                BigInteger amount =(BigInteger) o[1];
                TestData testData = new TestData();
                testData.distanceMinutes = distanceMinutes;
                testData.amount = amount;
                listData.add(testData);
            }
        }

        Collections.sort(listData, (s1, s2) -> {
            return s1.distanceMinutes - s2.distanceMinutes;
        });
        for (TestData t : listData) {
            listResult.put(t.distanceMinutes, t.amount);
        }
        return listResult;
    }

    @RequestMapping(value = "/testConvertDate")
    @ResponseBody
    public String testConvertDate() {
        Date date = null;
        do {
//            FbGroupPost fbGroupPost = fbGroupPostService.getOneForTestConvertDate();
            FbGroupPost fbGroupPost = fbGroupPostService.findOne(431343l);
            if (fbGroupPost != null) {
                date = DateTimeUtils.getDateFromTitle(fbGroupPost.getPageUrl(), fbGroupPost.getCreatedDate());
                if (date == null) {
                    return "fbGroupPost: id:" + fbGroupPost.getId() + ", title: " + fbGroupPost.getPageUrl();
                } else {
                    fbGroupPost.setFbPostCreatedDate(date);
                    fbGroupPostService.update(fbGroupPost);
                    return "fbGroupPost: id:" + fbGroupPost.getId() + ", createdDate: " + sdf.format(fbGroupPost.getCreatedDate())
                            + ", dateConvert: " + sdf.format(fbGroupPost.getFbPostCreatedDate()) + ", title: " + fbGroupPost.getPageUrl();
                }
            }
//        } while (date != null);
        } while (false);
        return "fbGroupPost == null";
    }

    public String testConvertDateForOnePost(FbGroupPost fbGroupPost) {
        Date date = null;
//            FbGroupPost fbGroupPost = fbGroupPostService.findOne(id);
        if (fbGroupPost != null) {
            date = DateTimeUtils.getDateFromTitle(fbGroupPost.getPageUrl(), fbGroupPost.getCreatedDate());
            if (date == null) {
                return "fbGroupPost: id:" + fbGroupPost.getId() + ", title: " + fbGroupPost.getPageUrl();
            } else {
                fbGroupPost.setFbPostCreatedDate(date);
                fbGroupPostService.update(fbGroupPost);
            }
        }
        return "ok";
    }

    @RequestMapping(value = "/testConvertDateForCmt")
    @ResponseBody
    public String testConvertDateForCmt() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        Date date = null;
        do {
//            FbComment fbComment = fbCommentService.getOneForTestConvertDate();
            FbComment fbComment = fbCommentService.findOne(5216105l);
            if (fbComment != null) {
                date = DateTimeUtils.getDateFromTitle(fbComment.getDescription(), fbComment.getCreatedDate());
                if (date == null) {
                    return "fbComment: id:" + fbComment.getId() + ", title: " + fbComment.getDescription();
                } else {
                    fbComment.setCommentDate(date);

                    FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(Long.valueOf(fbComment.getPostId()));
                    Date fbCreatePostAt = fbGroupPost.getFbPostCreatedDate();
                    if(fbCreatePostAt == null) {
                        try {
                            testConvertDateForOnePost(fbGroupPost);
                        } catch (Throwable t) {}
                        fbCreatePostAt = fbGroupPost.getFbPostCreatedDate();
                    }
                    if(fbCreatePostAt != null) {
                        Long millis = fbComment.getCommentDate().getTime() - fbCreatePostAt.getTime();
                        Integer distanceMinute = (int) (millis / 60000);
                        logger.debug("debug {}", sdf.format(fbGroupPost.getFbPostCreatedDate()) + " | " + distanceMinute + " | " + sdf.format(fbComment.getCommentDate()));
                        fbComment.setVersion(distanceMinute + "");
                    }

                    fbCommentService.update(fbComment);
                }
            }
//        } while (date != null);
        } while (false);
        return "fbGroupPost == null";
    }

    @RequestMapping(value = "/removeFigureCharacter")
    @ResponseBody
    public String removeFigureCharacter() {
        List<FbGroupPost> list = fbGroupPostService.getAllByIdFrame(431684l, 431686l);
        for (FbGroupPost fbGroupPost : list) {
            String originalContent = fbGroupPost.getOriginalPostContent();
            String content = removeFigureCharacters(originalContent);
            fbGroupPost.setPostContent(content);

            String contentCheck = getContentCheck(content);
            logger.debug("contentCheck {}", contentCheck);
//            fbGroupPostService.update(fbGroupPost);
        }
        return "done";
    }

    String getContentCheck(String content) {
        String strViewIndex = "";
        int idxIgnore = -1;
        for (int i=0; i<content.length(); i++) {
            if (!appParamsCms.charactersInvalid.contains(content.charAt(i)+"")) {
                strViewIndex += "(\uD83D\uDC1E" + i + ")" + content.charAt(i);
                if (i==idxIgnore) {
                    continue;
                }
                String strSpecial = "";
                if (i<content.length()-1 && !appParamsCms.charactersInvalid.contains(content.charAt(i+1)+"")) {
                    idxIgnore = i+1;
                    strSpecial = content.substring(i, i+2);
                } else {
                    strSpecial = content.substring(i, i+1);
                }
//                if (!appParamsCms.detectCharSpecialList.contains(strSpecial)) {
//                    CharacterSpecial newSpecial = new CharacterSpecial();
//                    newSpecial.setStrSpecial(strSpecial);
//                    newSpecial.setStrStandard("");
//                    newSpecial.setCreatedAt(new Date());
//                    newSpecial.setUpdatedAt(new Date());
//                    newSpecial.setPriority(0);
//                    newSpecial.setStatus(5);
//                    newSpecial.setType(CharacterSpecial.Type.FIGURE);
//                    newSpecial.setFoundFrom(CharacterSpecial.FoundFrom.POST);
//                }
            } else {
                strViewIndex += content.charAt(i);
            }
        }
        return strViewIndex;
    }

    String removeFigureCharacters(String content) {
        for (String fc : appParamsCms.figureCharacters) {
            try {
                String strSpecial = "";
                String strReplace = "";
                for (int i = 0; i < fc.length(); i++) {
                    strSpecial += fc.charAt(i);
                    strReplace += "*";
                }
                content = content.replaceAll(strSpecial, strReplace);
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }
        return content;
    }

    String standardizeContent (String content) {
        for (CharacterSpecial cs : appParamsCms.characterSpecialList) {
            content = content.replaceAll(cs.getStrSpecial(), cs.getStrStandard());
        }
        return content;
    }

    @RequestMapping(value = "/loadFigure")
    @ResponseBody
    public String updateStrSpecial() {
        loadFigureCharacters();
        return "success";
    }
    private void loadFigureCharacters() {
        List<String> list = new ArrayList<>();
        String strFigureCharacters = sysParamService.getAsString("_FIGURE_CHARACTERS_", "");
        String[] arrBySplit = strFigureCharacters.split("\\s");
        list.addAll(Arrays.asList(arrBySplit));
        appParamsCms.figureCharacters = list;
    }



    @SneakyThrows
    @RequestMapping(value = "testSplitCsPost")
    @ResponseBody
    public String testSplitCsPost(@RequestParam(value = "iFrom", defaultValue = "") Integer iFrom,
                               @RequestParam(value = "iTo", defaultValue = "") Integer iTo,
                               @RequestParam(value = "cStandard", defaultValue = "") String cStandard,
                               @RequestParam(value = "type", defaultValue = "0") Integer type,
                               @RequestParam(value = "strCharsBegin", defaultValue = "") String strCharsBegin,
                               @RequestParam(value = "idFbGroupPost", defaultValue = "") Long idFbGroupPost
    ) {
        /** fbComment content special
         * 5174127 , 5174843, 5174851, 5174853, 5176207, 5176415, 5174111
         *
         * 5178653, 5178639
         *5198267 5197543
         * mất dấu lặng: 5178397
         *
         * fbGroupPost id: 415931, 415941, 416009, 416011, 416029, 416031, 416203
         * */

        logger.debug("--------------------------------------");
//        FbComment fbComment = fbCommentService.findOne(5197947l);
//        String content = fbComment.getCommentContent();
        FbGroupPost fbGroupPost = fbGroupPostService.findOne(idFbGroupPost);
        String content = fbGroupPost.getOriginalPostContent();
        logger.debug("original content {}", content);
        logger.debug("--------------------------------------");
        content = convertStr(content);
        content = removeFigureCharacters(content);
        String str = content;
        logger.debug("content convert {}", str);
        logger.debug("--------------------------------------");
        boolean allowCreateOneToDb = true;
        if (iFrom == null || iTo == null || cStandard.equals("nodata")) {
            if (iFrom == null) iFrom = 1;
            if (iTo == null) iTo = 1;
            allowCreateOneToDb = false;
        }
        if (type == 0) {
            allowCreateOneToDb = false;
        }
        String strSp = "";
        for(int i=iFrom; i<=iTo;i++) {
            try {
                strSp += str.charAt(i);
            } catch (Throwable t) {
            }
        }
        logger.debug("{}-{} {}", iFrom, iTo,strSp);
        if(type == 2) {
            allowCreateOneToDb = false;
            createRows(strSp, strCharsBegin);
        }
        if (type == 3) {
            String strCharactersInvalid = sysParamService.getAsString("_CHARACTERS_INVALID_", "");
            strCharactersInvalid += " "+strSp;
            sysParamService.createOrUpdate("_CHARACTERS_INVALID_", strCharactersInvalid);
            allowCreateOneToDb = false;
        }

        List<CharacterSpecial> all = characterSpecialService.findAll();
        boolean existInDb = false;
        long idExisted = 0l;
        for (CharacterSpecial cs : all) {
            if (cs.getStrSpecial().equals(strSp)) {
                logger.debug("strSpecial {} exist inDb, {}, id:{}", strSp, cs.getStrSpecial(), cs.getId());
                idExisted = cs.getId();
                existInDb = true;
                break;
            }
        }
        CharacterSpecial characterSpecial = new CharacterSpecial();
        characterSpecial.setStrSpecial(strSp);
        characterSpecial.setStrStandard(cStandard);
        characterSpecial.setCreatedAt(new Date());
        characterSpecial.setUpdatedAt(new Date());
        characterSpecial.setPriority(getPriority(cStandard));
        characterSpecial.setStatus(0);
        characterSpecial.setFoundFrom(CharacterSpecial.FoundFrom.POST);
        characterSpecial.setType(CharacterSpecial.Type.WORD);
        if (allowCreateOneToDb) {
            characterSpecialService.create(characterSpecial);
        }
        String contentAfter = convertStr(fbGroupPost.getOriginalPostContent());
        contentAfter = removeFigureCharacters(contentAfter);
        logger.debug("contentAfter: {}", contentAfter);
        String strViewIndex = getContentCheck(contentAfter);
        logger.debug("content view index: {}", strViewIndex);

        logger.debug("--------------------------------------");
        return "\n\n-----------------Index check---------------------\n" +
                iFrom+"-"+iTo+" "+ strSp+" | exist in DB: " + existInDb+", id: "+idExisted+
                "\n\n-----------------Original Content---------------------\n" +
                fbGroupPost.getOriginalPostContent() +
               "\n\n-----------------content after---------------------\n" +
                contentAfter +
               "\n\n-----------------show index-----------------------\n"+
                strViewIndex;
    }

    @SneakyThrows
    @RequestMapping(value = "testSplitCsCmt")
    @ResponseBody
    public String testSplitCsCmt(@RequestParam(value = "iFrom", defaultValue = "") Integer iFrom,
                                  @RequestParam(value = "iTo", defaultValue = "") Integer iTo,
                                  @RequestParam(value = "cStandard", defaultValue = "") String cStandard,
                                  @RequestParam(value = "type", defaultValue = "0") Integer type,
                                  @RequestParam(value = "strCharsBegin", defaultValue = "") String strCharsBegin,
                                  @RequestParam(value = "idFbGroupPost", defaultValue = "") Long idFbGroupPost
    ) {
        /** fbComment content special
         * khoai: 5214271
         * */

        logger.debug("--------------------------------------");
        FbComment fbComment = fbCommentService.findOne(idFbGroupPost);
        String content = fbComment.getOriginalCommentContent();
//        FbGroupPost fbGroupPost = fbGroupPostService.findOne(idFbGroupPost);
//        String content = fbGroupPost.getOriginalPostContent();
        logger.debug("original content {}", content);
        logger.debug("--------------------------------------");
        content = convertStr(content);
        content = removeFigureCharacters(content);
        String str = content;
        logger.debug("content convert {}", str);
        logger.debug("--------------------------------------");
        boolean allowCreateOneToDb = true;
        if (iFrom == null || iTo == null || cStandard.equals("nodata")) {
            if (iFrom == null) iFrom = 1;
            if (iTo == null) iTo = 1;
            allowCreateOneToDb = false;
        }
        if (type == 0) {
            allowCreateOneToDb = false;
        }
        String strSp = "";
        for(int i=iFrom; i<=iTo;i++) {
            try {
                strSp += str.charAt(i);
            } catch (Throwable t) {
            }
        }
        logger.debug("{}-{} {}", iFrom, iTo,strSp);
        if(type == 2) {
            allowCreateOneToDb = false;
            createRows(strSp, strCharsBegin);
        }
        if (type == 3) {
            String strCharactersInvalid = sysParamService.getAsString("_CHARACTERS_INVALID_", "");
            strCharactersInvalid += " "+strSp;
            sysParamService.createOrUpdate("_CHARACTERS_INVALID_", strCharactersInvalid);
            allowCreateOneToDb = false;
        }

        List<CharacterSpecial> all = characterSpecialService.findAll();
        boolean existInDb = false;
        Long idExisted = 0l;
        for (CharacterSpecial cs : all) {
            if (cs.getStrSpecial().equals(strSp)) {
                logger.debug("strSpecial {} exist inDb, {}, id:{}", strSp, cs.getStrSpecial(), cs.getId());
                idExisted = cs.getId();
                existInDb = true;
                break;
            }
        }
        CharacterSpecial characterSpecial = new CharacterSpecial();
        characterSpecial.setStrSpecial(strSp);
        characterSpecial.setStrStandard(cStandard);
        characterSpecial.setCreatedAt(new Date());
        characterSpecial.setUpdatedAt(new Date());
        characterSpecial.setPriority(getPriority(cStandard));
        characterSpecial.setStatus(0);
        characterSpecial.setFoundFrom(CharacterSpecial.FoundFrom.POST);
        characterSpecial.setType(CharacterSpecial.Type.WORD);
        if (allowCreateOneToDb) {
            characterSpecialService.create(characterSpecial);
        }
        String contentAfter = convertStr(fbComment.getOriginalCommentContent());
        contentAfter = removeFigureCharacters(contentAfter);
        logger.debug("contentAfter: {}", contentAfter);
        String strViewIndex = getContentCheck(contentAfter);
        logger.debug("content view index: {}", strViewIndex);

        logger.debug("--------------------------------------");
        return "\n\n-----------------Index check---------------------\n" +
                iFrom+"-"+iTo+" "+ strSp+" | exist in DB: " + existInDb+", id: "+idExisted+
                "\n\n-----------------Original Content---------------------\n" +
                fbComment.getOriginalCommentContent() +
                "\n\n-----------------content after---------------------\n" +
                contentAfter +
                "\n\n-----------------show index-----------------------\n"+
                strViewIndex;
    }

    @RequestMapping(value = "/checkSpecialEqualsStandard")
    @ResponseBody
    public String checkSpecialEqualsStandard(@RequestParam(value = "characterSpecialId") String characterSpecialId) {
        CharacterSpecial characterSpecial = characterSpecialService.findOne(Long.valueOf(characterSpecialId));
        if (characterSpecial.getStrSpecial().equals(characterSpecial.getStrStandard())) {
            return "true";
        }
        return "false";
    }

    public String convertStr(String str) {
        String contentAfter = str;
        List<CharacterSpecial> listSpecial = characterSpecialService.getAllTypeWordByStatus(1);
//        List<CharacterSpecial> listSpecial2 = characterSpecialService.getAllTypeWordByStatus(2);
//        List<CharacterSpecial> listSpecial3 = characterSpecialService.getAllTypeWordByStatus(3);
        List<CharacterSpecial> listSpecial0 = characterSpecialService.getAllTypeWordByStatus(0);
//        logger.debug("listSpecial {}, listSpecial2 {}", listSpecial.size(), listSpecial2.size());
//        listSpecial.addAll(listSpecial2);
//        listSpecial.addAll(listSpecial3);
        listSpecial.addAll(listSpecial0);
        Collections.sort(listSpecial, (s1, s2) -> {
            return s2.getPriority() - s1.getPriority();
        });
//        logger.debug("listSpecial {}, listSpecial2 {}", listSpecial.size(), listSpecial2.size());
//        List<CharacterSpecial> listSpecial = characterSpecialService.findAll();
//        logger.debug("listSpecial.size {}", listSpecial.size());
        for (CharacterSpecial cs : listSpecial) {
            contentAfter = contentAfter.replaceAll(cs.getStrSpecial(), cs.getStrStandard());
        }
        return contentAfter;
    }
    public String getStrArrayCharStandard() {
        String cStandardListUpperCase = "QWẾỀỂỄỆÊÉÈẺẼẸERTÝỲỶỸỴYỨỪỬỮỰƯÚÙỦŨỤUÍÌỈĨỊIỐỒỔỖỘÔỚỜỞỠỢƠÓÒỎÕỌOPẤẦẨẪẬÂẮẰẲẴẶĂÁÀẢÃẠASDĐFGHJKLZXCVBNM";
        String cStandardListLowerCase = cStandardListUpperCase.toLowerCase();
        return cStandardListLowerCase+cStandardListUpperCase+" :()-{}[],;0123456789.?!@#$%^&*=+_~<>/";
    }

    String getContentCheck1(String content) {
        for (String fc : appParamsCms.figureCharacters) {
            String strSpecial = "";
            String strReplace = "";
            for (int i=0;i<fc.length();i++) {
                strSpecial += fc.charAt(i);
                strReplace+= "*";
            }
            content = content.replaceAll(strSpecial, strReplace);
        }
        logger.debug("content {}", content);
        String strViewIndex = "";
        for (int i=0; i<content.length(); i++) {
            if (!appParamsCms.charactersInvalid.contains(content.charAt(i)+"")) {
                strViewIndex += "(\uD83D\uDC1E" + i + ")" + content.charAt(i);
            } else {
                strViewIndex += content.charAt(i);
            }
        }
        return strViewIndex;
    }

    @RequestMapping(value = "/detectContent")
    @ResponseBody
    public String test() {
        List<FbComment> list = fbCommentService.getListByIdFrame(5197935l, 5198933l);
        List<CharacterSpecial> listSpecial = characterSpecialService.getAllTypeWordByStatus(1);
        String strArrayCharStandard = getStrArrayCharStandard();
        Collections.sort(listSpecial, (s1, s2) -> {
            return s2.getPriority() - s1.getPriority();
        });

        for(FbComment fbComment : list) {
            String content = fbComment.getOriginalCommentContent();
            String contentAfter = content;
            for (CharacterSpecial cs : listSpecial) {
                contentAfter = contentAfter.replaceAll(cs.getStrSpecial(), cs.getStrStandard());
            }
            String strViewIndex = "";
            for (int i=0; i<contentAfter.length(); i++) {
                if (!strArrayCharStandard.contains(contentAfter.charAt(i)+"")) {
                    strViewIndex += "(" + i + ")" + contentAfter.charAt(i);
                } else {
                    strViewIndex += contentAfter.charAt(i);
                }
            }
            fbComment.setAction(strViewIndex);
        }

        fbCommentService.getDAO().save(list);
        return "OK";
    }

    @Resource
    FbGroupPostService fbGroupPostService;

    void createRows(String cSpecial, String strCharsBegin) {
//        String strListStandardLoserCase = "âăaôơoêeiyưu";
//        String strListStandardLoserCase = "aoe";
//        String strListStandardLoserCase = "uo";
        String strListStandardLoserCase = strCharsBegin;
        String strListStandardUpperCase = strListStandardLoserCase.toUpperCase();
        for (int i=0;i<strListStandardUpperCase.length();i++) {
            createMap(strListStandardUpperCase.charAt(i)+cSpecial);
        }
        for (int i=0;i<strListStandardLoserCase.length();i++) {
            createMap(strListStandardLoserCase.charAt(i)+cSpecial);
        }
    }

    @RequestMapping(value = "/updatePriority7")
    @ResponseBody
    public String updatePriority7() {
        String strListStandardLoserCase = "âăàáảãạôơòóỏõọêèéẻẽẹùúủũụưiy";
        String strListStandardUpperCase = strListStandardLoserCase.toUpperCase();
        List<CharacterSpecial> all = characterSpecialService.findAll();
        List<CharacterSpecial> forceChangePriorityList = new ArrayList<>();
        for (int i=0; i<strListStandardLoserCase.length(); i++) {
            String charS = strListStandardLoserCase.charAt(i)+"";
            for (CharacterSpecial c : all) {
                if (c.getStrStandard().equals(charS) && c.getPriority() != 7){
                    c.setPriority(7);
                    forceChangePriorityList.add(c);
                }
            }
        }
        for (int i=0; i<strListStandardUpperCase.length(); i++) {
            String charS = strListStandardUpperCase.charAt(i)+"";
            for (CharacterSpecial c : all) {
                if (c.getStrStandard().equals(charS) && c.getPriority() != 7){
                    c.setPriority(7);
                    forceChangePriorityList.add(c);
                }
            }
        }
        characterSpecialService.getDAO().save(forceChangePriorityList);
        return "ok";
    }

    Integer getPriority(String cStandard) {
        String strListStandardLoserCaseP9 = "aoeu";
        String strListStandardUpperCaseP9 = strListStandardLoserCaseP9.toUpperCase();
        String strPriority9 = strListStandardLoserCaseP9 + strListStandardUpperCaseP9;
        for (int i=0; i<strPriority9.length(); i++) {
            String charS = strPriority9.charAt(i)+"";
            if (cStandard.equals(charS)){
                return 9;
            }
        }

        String strListStandardLoserCaseP7 = "âăàáảãạôơòóỏõọêèéẻẽẹùúủũụưiy";
        String strListStandardUpperCaseP7 = strListStandardLoserCaseP7.toUpperCase();
        String strPriority7 = strListStandardLoserCaseP7 + strListStandardUpperCaseP7;
        for (int i=0; i<strPriority7.length(); i++) {
            String charS = strPriority7.charAt(i)+"";
            if (cStandard.equals(charS)){
                return 7;
            }
        }
        return 5;
    }

    @RequestMapping(value = "/updatePriority9")
    @ResponseBody
    public String updatePriority9() {
        String strListStandardLoserCase = "aoeu";
        String strListStandardUpperCase = strListStandardLoserCase.toUpperCase();
        List<CharacterSpecial> all = characterSpecialService.findAll();
        List<CharacterSpecial> forceChangePriorityList = new ArrayList<>();
        for (int i=0; i<strListStandardLoserCase.length(); i++) {
            String charS = strListStandardLoserCase.charAt(i)+"";
            for (CharacterSpecial c : all) {
                if (c.getStrStandard().equals(charS) && c.getPriority() != 9){
                    c.setPriority(9);
                    forceChangePriorityList.add(c);
                }
            }
        }
        for (int i=0; i<strListStandardUpperCase.length(); i++) {
            String charS = strListStandardUpperCase.charAt(i)+"";
            for (CharacterSpecial c : all) {
                if (c.getStrStandard().equals(charS) && c.getPriority() != 9){
                    c.setPriority(9);
                    forceChangePriorityList.add(c);
                }
            }
        }
        characterSpecialService.getDAO().save(forceChangePriorityList);
        return "ok";
    }

    @RequestMapping(value = "/updateCharSpecialPending")
    @ResponseBody
    public String updateTypeWordPending() {
        DateTime dateTime = new DateTime();
        dateTime = dateTime.minusSeconds(3);
        List<CharacterSpecial> listPending = characterSpecialService.getAllPending();
        List<CharacterSpecial> listSave = new ArrayList<>();
        for (CharacterSpecial cs : listPending) {
            if (cs.getCreatedAt().before(dateTime.toDate())) {
                cs.setStatus(1);
                if (!Strings.isNullOrEmpty(cs.getStrStandard())) {
                    cs.setPriority(getPriority(cs.getStrStandard()));
                    cs.setType(CharacterSpecial.Type.WORD);
                }
                listSave.add(cs);
            }
        }
        characterSpecialService.getDAO().save(listSave);
        return "ok";
    }

    void createMaps(String cSpecial) {
        String strListStandardLoserCase = "âăaôơoêeiyưu";
//        String strListStandardLoserCase = "aoe"; // for â, ô, ê
//        String strListStandardLoserCase = "uo"; // for ư, ơ
        String strListStandardUpperCase = strListStandardLoserCase.toUpperCase();
        for (int i=0;i<strListStandardUpperCase.length();i++) {
            createMap(strListStandardUpperCase.charAt(i)+cSpecial);
        }
        for (int i=0;i<strListStandardLoserCase.length();i++) {
            createMap(strListStandardLoserCase.charAt(i)+cSpecial);
        }
    }
    void createMap(String strSpecial) {
        List<CharacterSpecial> all = characterSpecialService.findAll();
        for (CharacterSpecial cs : all) {
            if (cs.getStrSpecial().equals(strSpecial)) {
                logger.debug("strSpecial {} exist inDb, {}", strSpecial, cs.getStrSpecial());
                return;
            }
        }
        CharacterSpecial characterSpecial = new CharacterSpecial();
        characterSpecial.setStrSpecial(strSpecial);
        characterSpecial.setStrStandard("");
        characterSpecial.setCreatedAt(new Date());
        characterSpecial.setUpdatedAt(new Date());
        characterSpecial.setPriority(5);
        characterSpecial.setType(CharacterSpecial.Type.WORD);
        characterSpecial.setStatus(0);
        characterSpecialService.create(characterSpecial);
    }

    @RequestMapping("/createMultiCharSpecial")
    @ResponseBody
    public String createMultiCharSpecial(@RequestParam(value = "fromIdCharacterSpecial") Long fromIdCharacterSpecial) {
        String result = "";
        String strListStandardLoserCase = "âăaôơoêeiyưu";
        String strListStandardUpperCase = strListStandardLoserCase.toUpperCase();
        String strListStandard = strListStandardLoserCase+strListStandardUpperCase;
        CharacterSpecial characterSpecial = characterSpecialService.findOne(fromIdCharacterSpecial);
        if (characterSpecial!=null) {
            String strSpecial = characterSpecial.getStrSpecial();
            for (int i=0;i<strListStandard.length();i++) {
                createMap(strListStandard.charAt(i)+strSpecial);
            }
        }
        return "okie";
    }

    @RequestMapping(value = "/checkSame2CharacterSpecial")
    @ResponseBody
    public String checkSame2CharacterSpecial(@RequestParam(value = "id1") Long id1, @RequestParam(value = "id2") Long id2) {
        CharacterSpecial cs1 = characterSpecialService.findOne(id1);
        CharacterSpecial cs2 = characterSpecialService.findOne(id2);
        if (cs1.getStrSpecial().equals(cs2.getStrSpecial())) {
            return "cs1 is same cs2";
        } else {
            return "cs1 is not same cs2";
        }
    }

    @Resource
    Queue<OrderGetInfoModel> orderGetInfoQueue;
    @RequestMapping(value = "/testGetInfoDaily")
    @ResponseBody
    public String testGEtInfoDaily() {
        OrderGetInfoModel orderModel = new OrderGetInfoModel();
        orderModel.setType(Constants.TypeGetInfo.GET_INFO_GROUP_DAILY);
        orderModel.setObject("Scan info daily");
        orderGetInfoQueue.offer(orderModel);
        return "okie";
    }

    @Resource
    Cache<String, String> notifyTelegramHistoryCache;
    @RequestMapping(value = "/testAddCache")
    @ResponseBody
    public String testAddCache () {
        notifyTelegramHistoryCache.put("abc", "abc");
        return "notifyTelegramHistoryCache.size() = " + notifyTelegramHistoryCache.size();
    }

    @RequestMapping(value = "/testRemoveCache")
    @ResponseBody
    public String testRemoveCache () {
//        notifyTelegramHistoryCache.put("abc", "abc");
        notifyTelegramHistoryCache.cleanUp();
        return "notifyTelegramHistoryCache.size() = " + notifyTelegramHistoryCache.size();
//        return "notifyTelegramHistoryCache.size() = " + notifyTelegramHistoryCache.getIfPresent("abc");
    }

    @Resource
    SysParamService sysParamService;
    @RequestMapping(value = "/setKeywordRecruit")
    @ResponseBody
    public String setKeywordRecruit() {
        Gson gson = new Gson();
        List<String> listKeyword = Arrays.asList("tuyển dụng", "công ty");
        String jsonString = gson.toJson(listKeyword);
        sysParamService.createOrUpdate("_LIST_KEYWORD_RECRUIT_", jsonString);
//        SysParam paramListKeywordRecruit = sysParamService.findByKey("_LIST_KEYWORD_RECRUIT_");
//        if (paramListKeywordRecruit == null) {
//            paramListKeywordRecruit = new
//        }
        return "okie";
    }

}
