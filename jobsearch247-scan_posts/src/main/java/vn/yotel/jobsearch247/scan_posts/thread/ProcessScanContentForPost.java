package vn.yotel.jobsearch247.scan_posts.thread;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.google.common.base.Strings;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.model.pages.GroupPage;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.service.FbUiInteractionService;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.util.RemoveCacheUtils;
import vn.yotel.thread.ManageableThread;

import java.util.Queue;

@Slf4j
public class ProcessScanContentForPost extends ManageableThread {
    FbGroupPostService fbGroupPostService;
    Queue<String> scanContentPostQueue;
    Queue<String /* fbPostId */> offerFilterRecruiterAndCandidateQueue;

    LoginPage loginPage;
    FbUiInteractionService fb;
    Long fbAccountId = 0l;
    String fbUserName = "";
    String fbPassword = "";
    long lastTimeMillisRemoveCache = System.currentTimeMillis();

    boolean forceRestartBrowser = false;
    long lastTimeStartedBrowser = System.currentTimeMillis();
    int minuteCfgForForceRestartBrowser = 240;

    @SuppressWarnings("unchecked")
    @Override
    protected void loadParameters() throws AppException {
        super.loadParameters();
        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");
        scanContentPostQueue = (Queue<String>) AppContext.getBean("scanContentPostQueue");
        offerFilterRecruiterAndCandidateQueue = (Queue<String>) AppContext.getBean("offerFilterRecruiterAndCandidateQueue");

        fbAccountId = params.getLong("fbAccountId");
        fbUserName = params.getString("fbUserName");
        fbPassword = params.getString("fbPassword");

        loginPage = new LoginPage();
        GroupPage groupPage = new GroupPage();
        fb = new FbUiInteractionService(loginPage, groupPage);
    }

    @SneakyThrows
    @Override
    protected boolean processSession() throws AppException {
        lastTimeStartedBrowser = System.currentTimeMillis(); forceRestartBrowser = false;
//        fb.login(fbUserName, fbPassword);
        try {
            Thread.sleep(5000);
            fb.login(fbUserName, fbPassword);
        } catch (Throwable e) {
            log.error("ERROR!!! Login fail !!!");
            throw e;
        }

        while (!requireStop && !forceRestartBrowser) {
            try {
                String fbPostId = scanContentPostQueue.poll();
                if (!Strings.isNullOrEmpty(fbPostId)) {
                    scanContentForOnePost(fbPostId);
                    offerFilterRecruiterAndCandidateQueue.offer(fbPostId);
                    checkRemoveCache();
                }

                checkRestartBrowser();
                Thread.sleep(1000);
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }

        loginPage.doLogOut();
        WebDriverRunner.getWebDriver().quit();
        return true;
    }

    private void scanContentForOnePost(String fbPostId) throws InterruptedException {
        log.info("call scanContentForOnePost("+ fbPostId +")");
        try {
            FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(Long.valueOf(fbPostId));
            if (fbGroupPost == null) {
//            scanContentPostQueue.offer(fbPostId);
                Thread.sleep(1000);
                return;
            }

            Selenide.open(fbGroupPost.getPostLink());
            SelenideElement footerElement = Selenide.$x("//footer");
            SelenideElement divParent = footerElement.parent();
            SelenideElement headerElement = divParent.$x(".//header");
            SelenideElement contentElement = headerElement.$(By.xpath("following-sibling::*"));
            String content = contentElement.getText();
            log.debug("content Details: " + content);
            if (Strings.isNullOrEmpty(content)) {
                log.debug(contentElement.innerHtml());
            }

            fbGroupPost.setPostContent(content);
            fbGroupPostService.update(fbGroupPost);
        } catch (Throwable t) {
            log.error("Error scan content post " + fbPostId);
            log.error("{}" , t);
        }
    }

    private void checkRemoveCache() {
        if ((System.currentTimeMillis() - lastTimeMillisRemoveCache) > 60000) {
            lastTimeMillisRemoveCache = System.currentTimeMillis();
            RemoveCacheUtils.removeCache();
        }
    }

    private void checkRestartBrowser() {
        int minuteCfgToMiniSecond = minuteCfgForForceRestartBrowser * 60 * 1000;
        if ((System.currentTimeMillis() - lastTimeStartedBrowser) > minuteCfgToMiniSecond) {
            lastTimeStartedBrowser = System.currentTimeMillis();
            forceRestartBrowser = true;
        }
    }
}
