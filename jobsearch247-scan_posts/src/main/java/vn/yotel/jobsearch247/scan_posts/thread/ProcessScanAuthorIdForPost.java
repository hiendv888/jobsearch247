package vn.yotel.jobsearch247.scan_posts.thread;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.model.pages.GroupPage;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.service.FbGroupPostService;
import vn.yotel.jobsearch247.core.service.FbUiInteractionService;
import vn.yotel.jobsearch247.core.util.RemoveCacheUtils;
import vn.yotel.thread.ManageableThread;

import java.util.Queue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class ProcessScanAuthorIdForPost extends ManageableThread {
    FbGroupPostService fbGroupPostService;
    Queue<String> scanAuthorIdForPostQueue;
    Pattern pattern = Pattern.compile("owner_id=(.+)");

    FbUiInteractionService fb;
    Long fbAccountId = 0l;
    String fbUserName = "";
    String fbPassword = "";
    long lastTimeMillisRemoveCache = System.currentTimeMillis();

    @SuppressWarnings("unchecked")
    @Override
    protected void loadParameters() throws AppException {
        super.loadParameters();
        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");
        scanAuthorIdForPostQueue = (Queue<String>) AppContext.getBean("scanAuthorIdForPostQueue");

        fbAccountId = params.getLong("fbAccountId");
        fbUserName = params.getString("fbUserName");
        fbPassword = params.getString("fbPassword");

        LoginPage loginPage = new LoginPage();
        GroupPage groupPage = new GroupPage();
        fb = new FbUiInteractionService(loginPage, groupPage);
    }

    @Override
    protected boolean processSession() throws AppException {
        fb.login(fbUserName, fbPassword);
        while (!requireStop) {
            try {
                String fbPostId = scanAuthorIdForPostQueue.poll();
                if (!Strings.isNullOrEmpty(fbPostId)) {
                    scanFbAuthorIdForOnePost(fbPostId);
                    checkRemoveCache();
                } else {
                    Thread.sleep(1000);
                }
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }

        WebDriverRunner.getWebDriver().quit();
        return true;
    }

    private void scanFbAuthorIdForOnePost(String fbPostId) throws InterruptedException {
        log.info("call scanFbAuthorIdForOnePost()");
        FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(Long.valueOf(fbPostId));
        if (fbGroupPost == null) {
//            scanAuthorIdForPostQueue.offer(fbPostId);
            Thread.sleep(1000);
            return;
        }

//        log.debug("fbGroupPost.getPostAuthorUrl() " + fbGroupPost.getPostAuthorUrl());
        Selenide.open(fbGroupPost.getPostAuthorUrl());
//        SelenideElement spanLogin = Selenide.$x("//span[contains(text(),'Đăng nhập')]");
//        String href = spanLogin.parent().attr("href");
        SelenideElement btnMore = Selenide.$x("//a[contains(text(), 'More')]");
        String href = btnMore.attr("href");
        Matcher matcher = pattern.matcher(href);
        String fbAuthorId = "";
        if (matcher.find()) {
            fbAuthorId = matcher.group(1);
//            log.info("matcher.find() fbAuthorId = " + fbAuthorId);
        }

        if (!Strings.isNullOrEmpty(fbAuthorId)) {
            fbGroupPost.setPostAuthorId(fbAuthorId);
            fbGroupPostService.update(fbGroupPost);
        }
    }

    private void checkRemoveCache() {
        if ((System.currentTimeMillis() - lastTimeMillisRemoveCache) > 60000) {
            lastTimeMillisRemoveCache = System.currentTimeMillis();
            RemoveCacheUtils.removeCache();
        }
    }
}
