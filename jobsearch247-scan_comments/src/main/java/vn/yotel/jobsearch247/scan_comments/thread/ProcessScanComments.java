package vn.yotel.jobsearch247.scan_comments.thread;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.google.common.base.Strings;
import com.google.common.cache.Cache;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import org.joda.time.DateTime;
import org.json.JSONObject;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.*;
import vn.yotel.jobsearch247.core.model.exceptions.CheckpointException;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.service.*;
import vn.yotel.jobsearch247.core.util.*;
import vn.yotel.jobsearch247.scan_comments.AppParamsScanCmt;
import vn.yotel.thread.ManageableThread;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Selenide.open;

public class ProcessScanComments extends ManageableThread {
    Logger logger = LoggerFactory.getLogger(ProcessScanComments.class);

    public static boolean forceRetry = false;

    Long fbAccountId = 0l;
    String fbUserName = "";
    String fbPassword = "";
    String groupCfgScanForThisAcc = "0";
    JavascriptExecutor javascriptExecutor = null;
    HazelcastInstance hazelcastClient = HazelcastUtil.hazelcastClient();

    /** Config */
        Integer limitRequestFbOneHour = 0;
        JSONObject configScan;

    LoginPage loginPage;

    /** Service */
        SysParamService sysParamService;
        FbGroupPostService fbGroupPostService;
        FbCommentService fbCommentService;
        HistoryScanErrorService historyScanErrorService;
        FilterService filterService;
        LogRequestFacebookService logRequestFacebookService;
        FbAccountScanService fbAccountScanService;
        FbCandidateService fbCandidateService;
        CharacterSpecialService characterSpecialService;

        String nodeId;

    /** Cache */
        Cache<String, String> limitContentAlertTelegramCache;
        IMap<String /* cmtLv1Id|userId */, String /* textOfLink */> linkCommentReplyExistCache;
        IMap<Long /* fbPostId */, String /* nodeId|fbAccId|timeMillisPut */> listFbPostIdScanningCmt;
        IMap<Long, Long> requestFbLimitCacheThisAcc;
        AppParamsScanCmt appParamsScanCmt;

        List<String> detectCharSpecialList = new ArrayList<>();
        boolean disabledCacheFirefox = false;
        IMap<String, String> listAccRunningThisNode;
        List<String> listLoggedByCookies;

    /** Queue */
        Queue<Long /* id of FbComment */> offerFilterRecruiterCandidateForCmtQueue;
        Queue<Long /* fbPostId */> offerScanCommentQueue;
        Queue<Long /* fbPostId */> offerScanCommentQueuePriority;
        IMap<Long /* fbPostId */, String /* list fbAccId |timeMillisPut */> listOfferScanCmtPrivate;

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    SimpleDateFormat sdf2 = new SimpleDateFormat("E, MMMM dd, yyyy 'at' h:mm a");
    Pattern patternForScanFbAuthorCmtCase1 = Pattern.compile("profile.php\\?id=([0-9]{1,})&");
    Pattern patternForScanFbAuthorCmtCase2 = Pattern.compile("facebook.com\\/(.+)\\?");
    Pattern patternForScanAmountReplyCmt_Eng = Pattern.compile(". ([0-9]{1,3}) reply");
    Pattern patternForScanAmountReplyCmt_Vie = Pattern.compile(". ([0-9]{1,3}) câu trả lời");

    FbGroupPost fbGroupPostCurrent = null;

    int numCountForAlertCheckPoint = 0, maxCountToAlertCheckPoint = 30;
    public boolean stopScanByAlertCheckPoint = false;
    long lastRequestFb = 0l;
    boolean detectKeywordBlacklistCmtLv1 = false;

    Date timeFeedNext = new Date();

    /** For check restart browser */
    boolean forceRestartBrowser = false;
    long lastTimeStartedBrowser = System.currentTimeMillis();
    int minuteCfgForForceRestartBrowser = 2*60;


    int minuteCfgSwitchToNewWindow = 3;
    long lastTimeForceSwitchToNewWindow = System.currentTimeMillis();

    long lastTimeMillisRemoveCache = System.currentTimeMillis();


    /** For dev */
        public static boolean isDev = true;
        public static boolean sleepForDevDebug = false;


    @Override
    protected void loadParameters() throws AppException {
        super.loadParameters();
        loadParams();
    }

    protected void loadParams() throws AppException {
        fbAccountId = params.getLong("fbAccountId");

        sysParamService = (SysParamService) AppContext.getBean("sysParamService");
        fbCommentService = (FbCommentService) AppContext.getBean("fbCommentService");
        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");
        historyScanErrorService = (HistoryScanErrorService) AppContext.getBean("historyScanErrorService");
        filterService = (FilterService) AppContext.getBean("filterService");
        logRequestFacebookService = (LogRequestFacebookService) AppContext.getBean("logRequestFacebookService");
        fbCandidateService = (FbCandidateService) AppContext.getBean("fbCandidateService");
        characterSpecialService = (CharacterSpecialService) AppContext.getBean("characterSpecialService");
        listLoggedByCookies = (List<String>) AppContext.getBean("listLoggedByCookies");
//        offerScanCommentQueue = (Queue<Long /* fbPostId */>) AppContext.getBean("offerScanCommentQueue");
//        offerScanCommentQueuePriority = (Queue<Long /* fbPostId */>) AppContext.getBean("offerScanCommentQueuePriority");

        nodeId = (String) AppContext.getBean("nodeId");

        try {
            loadParametersHazelcast();
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadParameterHazelcast();
        }

        limitContentAlertTelegramCache = (Cache<String, String>) AppContext.getBean("limitContentAlertTelegramCache");

//        offerFilterRecruiterCandidateForCmtQueue = (Queue<Long /* fbCommentId */>) AppContext.getBean("offerFilterRecruiterCandidateForCmtQueue");
        fbAccountScanService = (FbAccountScanService) AppContext.getBean("fbAccountScanService");

        appParamsScanCmt = (AppParamsScanCmt) AppContext.getBean("appParamsScanCmt");

        loginPage = new LoginPage();
        FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
        fbUserName = fbAccountScan.getFbUserName();
        fbPassword = fbAccountScan.getFbPassword();
        groupCfgScanForThisAcc = fbAccountScan.getGroup();
        configScan = (JSONObject) appParamsScanCmt.mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");

        if (fbAccountScan.getTimeFeedNext() == null) {
            timeFeedNext = new Date();
            fbAccountScan.setTimeFeedNext(timeFeedNext);
            fbAccountScanService.update(fbAccountScan);
        } else {
            timeFeedNext = fbAccountScan.getTimeFeedNext();
        }
    }

    boolean loadParametersHazelcast() {
        try {
            if (hazelcastClient == null) {
                hazelcastClient = HazelcastUtil.hazelcastClient();
            }
            if (hazelcastClient != null && hazelcastClient.getLifecycleService().isRunning()) {
                offerScanCommentQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanCommentQueue");
                offerScanCommentQueue.size();
                offerScanCommentQueuePriority = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanCommentQueuePriority");
                offerFilterRecruiterCandidateForCmtQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerFilterRecruiterCandidateForCmtQueue");
                listFbPostIdScanningCmt = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listFbPostIdScanningCmt");
                linkCommentReplyExistCache = hazelcastClient.getMap(Constants.HzKey.PREFIX + "linkCommentReplyExistCache");
                requestFbLimitCacheThisAcc = hazelcastClient.getMap(Constants.HzKey.PREFIX + fbAccountId);
                listOfferScanCmtPrivate = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listOfferScanCmtPrivate");
                listAccRunningThisNode = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listAccRunningNode" + nodeId);
                return true;
            } else if (!hazelcastClient.getLifecycleService().isRunning()) {
                if (!hazelcastClient.getLifecycleService().isRunning()) {
                    logger.error("hazelcastClient.getLifecycleService().isRunning() = false");
                }
            }
        } catch (Throwable t) {
            logger.error("{}", t);
        }
        return false;
    }

    @SneakyThrows
    void reloadParameterHazelcast() {
        boolean loadSuccess = false;
        while (!loadSuccess) {
            if (hazelcastClient != null) {
                hazelcastClient = null;
            }
            loadSuccess = loadParametersHazelcast();
            if (!loadSuccess) {
                logger.error("reload param Hz fail!");
                Thread.sleep(3000);
            }
        }

    }

    @Override
    protected boolean processSession() throws AppException {
        try {
            lastTimeStartedBrowser = System.currentTimeMillis();
            forceRestartBrowser = false;

            /** login */
                boolean logged = loginPage.doLogIn(fbAccountId.toString(), fbPassword);
                if (!logged) {
                    requireStop = true;
                } else {
                    loginPage = null; // giải phóng bộ nhớ ram
                    RemoveCacheUtils.removeCache();
                }

            lastRequestFb = System.currentTimeMillis();
            disabledCacheFirefox = checkDisabledCacheFirefox();

            /** scan */
                scanComment();

        } catch (CheckpointException c) {
            requireStop = true;
            logger.info("Detect checkpoint, process scan cmt by fbAccountId = {} will stop", fbAccountId);
            fbAccountScanService.updateStatusCheckpoint(fbAccountId);
        }  catch (WebDriverException e) {
            logger.error("{}", e);
            TelegramNotifierUtils.Bot02.sendMessageText("node "+ nodeId + ", acc " + fbAccountId + " lỗi webdriver");
        } catch (Throwable t) {
            logger.error("{}", t);
        } finally {
            try {
                WebDriverRunner.getWebDriver().quit();
            } catch (Throwable t) {
                logger.error("{}",t);
            }
            if (listLoggedByCookies.contains(fbAccountId+"")) {
                listLoggedByCookies.remove(fbAccountId+"");
            }
            return true;
        }
    }

    public void scanComment() throws CheckpointException {
        logger.info("call scanComment()");
        javascriptExecutor = (JavascriptExecutor) WebDriverRunner.getWebDriver();
        while (!requireStop && !forceRestartBrowser) {
            try {
                pushToListAccRunningThisNode();
                sleepToNextRequest();
                
                Long fbPostId = null;
                try {
                    for (Long fbPostIdKey : listOfferScanCmtPrivate.keySet()) {
                        if (listOfferScanCmtPrivate.get(fbPostIdKey).contains(fbAccountId+"")) {
                            fbPostId = fbPostIdKey;
                            listOfferScanCmtPrivate.remove(fbPostIdKey);
                            break;
                        }
                    }
                } catch (HazelcastClientNotActiveException | HazelcastException e) {
                    reloadParameterHazelcast();
                    for (Long fbPostIdKey : listOfferScanCmtPrivate.keySet()) {
                        if (listOfferScanCmtPrivate.get(fbPostIdKey).contains(fbAccountId+"")) {
                            fbPostId = fbPostIdKey;
                            break;
                        }
                    }
                }
                try {
                    fbPostId = offerScanCommentQueuePriority.poll();
                } catch (HazelcastClientNotActiveException | HazelcastException e) {
                    reloadParameterHazelcast();
                    fbPostId = offerScanCommentQueuePriority.poll();
                }
                if (fbPostId == null) {
                    try {
                        fbPostId = offerScanCommentQueue.poll();
                    } catch (HazelcastClientNotActiveException | HazelcastException e) {
                        reloadParameterHazelcast();
                        fbPostId = offerScanCommentQueue.poll();
                    }
                }
                if (fbPostId != null) {
                    try {
                        logger.info("scanComment() fbPostId: {}", fbPostId);
                        logger.info("------------------- Next post ! -------------------");
                        FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(fbPostId);
                        if (fbGroupPost == null || fbGroupPost.getStatus() != 1) {
                            continue;
                        } else {
                            putToListPostIdScanningCmtCache(fbGroupPost.getFbPostId());
                        }

                        fbGroupPost.setLastTimeScanCmt(new Date());
                        fbGroupPostService.update(fbGroupPost);
                        fbGroupPostCurrent = fbGroupPost;

                        /** Check & filter Recruiter, Candidate for post if fbGroupPost.getStatusFilterRecruiterCandidate() == 0 */
                            if (fbGroupPost.getStatusFilterRecruiterCandidate() != null
                                && fbGroupPost.getStatusFilterRecruiterCandidate() == 0) {
                                filterRecruiterAndCandidateForPost(fbGroupPost.getFbPostId());
                            }

                        /** Scan cmt */
                            if (!Strings.isNullOrEmpty(fbGroupPost.getPostLink())) {
                                try {
                                    String postLink = fbGroupPost.getPostLink();
                                    if (postLink.contains("https://www.facebook.com")) {
                                        postLink = postLink.replace("https://www.facebook.com", "https://m.facebook.com");
                                    }
                                    logger.info("link post: " + fbGroupPost.getPostLink());
                                    String authorPostId = fbGroupPost.getPostAuthorId();
                                    postLink = postLink.replaceAll(authorPostId, fbAccountId+"");
                                    openLink(postLink);
                                    Thread.sleep(300);

//                                    checkAndFeedAcc();

                                    boolean ableNextPageCmt = false, ablePrevPageCmt = false, scanningNextCmt = false, scanningPrevCmt = false;
                                    SelenideElement btnSeeNextCmt = $x("//div[contains(@id,'see_next')]//a[@data-sigil='ajaxify']");
                                    if (btnSeeNextCmt.exists()) {
                                        ableNextPageCmt = true;
                                    }
                                    SelenideElement btnSeePrevCmt = $x("//div[contains(@id,'see_prev')]//a[@data-sigil='ajaxify']");
                                    if (btnSeePrevCmt.exists()) {
                                        ablePrevPageCmt = true;
                                    }

                                    do {
                                        scanCmtOnePage();

                                        if (ableNextPageCmt) {
                                            scanningNextCmt = true;
                                            ableNextPageCmt = tryNextPageCmt();
                                        }
                                        if (ablePrevPageCmt && !ableNextPageCmt) {
                                            if (scanningNextCmt) {
                                                orderNextRequestFb();
                                                openLink(postLink);
                                                scanningNextCmt = false;
                                            }
                                            ablePrevPageCmt = tryPrevPageCmt();
                                        }
                                    } while (ableNextPageCmt||ablePrevPageCmt);

                                } catch (CheckpointException | WebDriverException c) {
                                    throw c;
                                } catch (Throwable e) {
                                    logger.error("{}", e);
                                } finally {
                                }
                            } else {
                                logger.error("fbGroupPost.getPostLink() is null or empty, fbPostId = {}", fbGroupPost.getFbPostId());
                            }

                        /** Remove cache */
                            checkRemoveCache();

                    } catch (CheckpointException | WebDriverException c) {
                        throw c;
                    } catch (Throwable t) {
                        logger.error("{}", t);
                    } finally {
                        removeInListPostIdScanningCmtCache(fbPostId);
                    }
                } else {
                    Thread.sleep(5000);
                }
            } catch (CheckpointException | WebDriverException c) {
                throw c;
            } catch (Throwable t) {
                logger.error("{}", t);
            } finally {
                checkRestartBrowser();
//                checkSwitchToNewWindow();
            }
        }
    }

    public void scanCmtOnePage() {
        pushToListAccRunningThisNode();
                
        /** scan cmt lv1 */
        List<SelenideElement> listCmtLv1Container = $$x("//div[@data-sigil='comment']");
        logger.debug("listCmtLv1Container.size {}", listCmtLv1Container.size());
        for (SelenideElement cmtLv1Container : listCmtLv1Container) {
            try {
                String commentId = "", replyCmtId = "", fbUid = "", fbAuthorName = "", originalContent = "",
                       content = "", avatarInfo = "", strTimeCmt = "", strViewIndex = "", distanceMinutesVsPost = null;
                Date fbCmtTime = null;
                boolean scanned = false, allowScanReplies = true, detectErrorConvertTime = false;
                detectCharSpecialList = new ArrayList<>();
                detectKeywordBlacklistCmtLv1 = false;

                /** scan cmtLv1Id */
                    FbComment fbCommentFromDb = null;
                    try {
                        commentId = cmtLv1Container.attr("id");
                        fbCommentFromDb = fbCommentService.findOneCmtLv1ByCommentId(commentId);
                        if (fbCommentFromDb != null) {
                            logger.debug("Found commentId {} in DB", commentId);
                            scanned = true;
                        }
                    } catch (Throwable t) {
                        logger.error("{}", t);
                    }

                FbCandidate fbCandidate = null;
                /** scan fbUid of cmtLv1 */
                    try {
                        SelenideElement authorImgContainer = cmtLv1Container.$x(".//div[contains(@data-sigil,'feed_story_ring')]");
                        if (authorImgContainer.exists()) {
                            String data_sigil = authorImgContainer.attr("data-sigil");
                            fbUid = data_sigil.split("story_ring")[1];

                            if (!Strings.isNullOrEmpty(fbUid)) {
                                fbCandidate = fbCandidateService.findOneByFbUId(fbUid);
                            }
                        }
                    } catch (Throwable t) {
                        logger.error("{}", t);
                    }

                /** scan avatar info of cmtLv1 */
                    if (!scanned || (scanned && fbCandidate != null)
                    ) {
                        SelenideElement avatarElement = cmtLv1Container.$x(".//div[contains(@data-sigil,'feed_story_ring')]//i[@role='img' and contains(@aria-label,'profile picture')]");
                        if (avatarElement.exists()) {
                            avatarInfo = avatarElement.attr("style");

                            if (scanned && fbCandidate != null
                                    && !Strings.isNullOrEmpty("avatarInfo")
                                    && (Strings.isNullOrEmpty(fbCandidate.getAvatarInfo()) || !fbCandidate.getAvatarInfo().equals(avatarInfo))
                            ) {
                                fbCandidate.setAvatarInfo(avatarInfo);
                                fbCandidateService.update(fbCandidate);
                            }
                        }
                    }

                if (scanned) {
                    continue;
                } else {
                    boolean detectImgLv1 = false, detectLink = false;
                    /** scan fbAuthorName, content of cmtLv1 */
                        try {
                            SelenideElement divCmtBodyElement = cmtLv1Container.$x(".//div[@data-sigil='comment-body']");
                            if (divCmtBodyElement.exists()) {
                                /** scan content cmtLv1 */
                                    try {
                                        originalContent = divCmtBodyElement.text();
                                        logger.info("cmt lv1 content: {}", originalContent);
                                        if (!Strings.isNullOrEmpty(originalContent)) {
                                            content = standardizeContent(originalContent);
                                            content = removeFigureCharacters(content);

                                            strViewIndex = getContentCheck(content);

                                            if (checkContainsKeywordBlacklist(content)) {
                                                detectKeywordBlacklistCmtLv1 = true;
                                            }
                                        }
                                    } catch (WebDriverException e) {
                                        throw e;
                                    } catch (Throwable t) {
                                        logger.error("{}", t);
                                    }

                                /** scan author name of cmtLv1 */
                                    try {
                                        SelenideElement authorNameElement = divCmtBodyElement.parent().$x(".//div//a");
                                        if (authorNameElement.exists()) {
                                            fbAuthorName = authorNameElement.getText();
                                        }
                                    } catch (WebDriverException e) {
                                        throw e;
                                    } catch (Throwable t) {
                                        logger.error("{}", t);
                                    }

                                /** detect link in cmtLv1 */
                                    try {
                                        if (content.contains("http://") || content.contains("https://")) {
                                            detectLink = true;
                                        }
                                    } catch (Throwable t) {
                                        logger.error("{}", t);
                                    }

                                /** detect img of cmtLv1 */
                                    try {
                                        SelenideElement imgElement = cmtLv1Container.$x(".//a[contains(@href,'"+ fbUid +"')]//i[@role='img']");
                                        if (imgElement.exists()) {
                                            detectImgLv1 = true;
                                        }
                                    } catch (WebDriverException e) {
                                        throw e;
                                    } catch (Throwable t) {
                                        logger.error("{}", t);
                                    }
                            }
                        } catch (WebDriverException e) {
                            throw e;
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }

                    /** Scan cmt time of cmt lv1 */
                        try {
                            SelenideElement siblingOfTimeCmtElement = cmtLv1Container.$x(".//div[@data-sigil='ufi-inline-comment-actions']//a[contains(@data-store,'"+ commentId +"')]");
                            if (siblingOfTimeCmtElement.exists()) {
                                SelenideElement timeCmtElement = siblingOfTimeCmtElement.parent().$x(".//abbr");
                                strTimeCmt = timeCmtElement.getText();
                                if (!Strings.isNullOrEmpty(strTimeCmt)) {
                                    fbCmtTime = DateTimeUtils.getDateFromTitle(strTimeCmt, new Date());
                                    if (fbCmtTime == null) {
                                        logger.error("Error convert time for cmt, fbCmtId: {}, title: {}", commentId, strTimeCmt);
                                        detectErrorConvertTime = true;
                                    } else {
                                        distanceMinutesVsPost = getDistanceMinutesVsPost(fbCmtTime);
                                    }
                                }
                            }
                        } catch (WebDriverException e) {
                            throw e;
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }

                    FbComment fbComment = createNewComment(commentId, replyCmtId, fbUid, fbAuthorName, avatarInfo,
                            originalContent, content, strViewIndex, fbCmtTime, strTimeCmt, 0, distanceMinutesVsPost);
                    fbCommentService.create(fbComment);

                    /** Notify telegram error convert time */
                        if (detectErrorConvertTime
                            && TelegramNotifierUtils.msgSentMap.get(strTimeCmt) == null)
                        {
                            TelegramNotifierUtils.msgSentMap.put(strTimeCmt, sdf.format(new Date()));
                            TelegramNotifierUtils.Bot01.sendMessageText("Error convert time cmt, id: "+ fbComment.getId() + ", title time: "+ strTimeCmt);
                        }

                    /** Notify detect character special */
                        if (detectCharSpecialList.size() > 0) {
                            List<CharacterSpecial>  listSave = new ArrayList<>();
                            for (String strSpecial : detectCharSpecialList) {
                                if (!appParamsScanCmt.charsPendingList.contains(strSpecial)) {
                                    CharacterSpecial newSpecial = new CharacterSpecial();
                                    newSpecial.setStrSpecial(strSpecial);
                                    newSpecial.setStrStandard("");
                                    newSpecial.setCreatedAt(new Date());
                                    newSpecial.setUpdatedAt(new Date());
                                    newSpecial.setPriority(0);
                                    newSpecial.setStatus(5);
                                    newSpecial.setType(CharacterSpecial.Type.FIGURE);
                                    newSpecial.setIdContent(fbComment.getId());
                                    newSpecial.setFoundFrom(CharacterSpecial.FoundFrom.CMT_LV1);
                                    listSave.add(newSpecial);
                                    appParamsScanCmt.charsPendingList.add(strSpecial);
                                }
                            }
                            characterSpecialService.getDAO().save(listSave);
                            TelegramNotifierUtils.Bot01.sendMessageText("Detect char special in cmt lv1, id: " + fbComment.getId());
                        }

                    /** filter recruiter, candidate for cmtLv1 */
                        try {
                            boolean allowFilterCandidate = true;
                            if (fbComment.getUid().equals(fbGroupPostCurrent.getPostAuthorId())
                                    || detectKeywordBlacklistCmtLv1
                            ) {
                                fbComment.setNote("");
                                if (fbComment.getUid().equals(fbGroupPostCurrent.getPostAuthorId())) {
                                    fbComment.setNote("auth cmtLv1 is auth post, ");
                                    fbCommentService.update(fbComment);
                                    allowFilterCandidate = false;
                                }
                                if (detectKeywordBlacklistCmtLv1) {
                                    fbComment.setNote(fbComment.getNote() +"cmtLv1 contains keyword blacklist: " + getKeywordBlacklist(fbComment.getCommentContent()));
                                    fbComment.setStatus(-1);
                                    fbCommentService.update(fbComment);
                                    continue;
                                }
                            }
                            if (allowFilterCandidate && (detectImgLv1 || detectLink)) {
                                String note = "";
                                if (detectImgLv1) {
                                    note += "contains img lv1, ";
                                }
                                if (detectLink) {
                                    note += "contains link";
                                }
                                fbComment.setNote(note);
                                fbCommentService.update(fbComment);
                                allowFilterCandidate = false;
                            }
                            if (filterService.checkCmtIsRecruit(fbComment)) {
                                allowScanReplies = false;
                            }
                            if (allowFilterCandidate) {
                                offerFilterRecruiterCandidateForCmtQueue.offer(fbComment.getId());
                            }
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }
                }

                /** scan replies of cmt lv1 */
                    if (allowScanReplies) {
                        scanRepliesCmtOneCmtLv1(cmtLv1Container);
                    }

            } catch (WebDriverException e) {
                throw e;
            } catch (Throwable t) {
                logger.error("{}", t);
            } finally {
                /** remove element cmt lv1 */
                    removeElement(cmtLv1Container);
            }
        }
    }

    void checkAndFeedAcc() {
        try {
            if (new Date().after(timeFeedNext)) {
                Random random = new Random();
                Integer numberAction = random.nextInt(4);

                boolean feedSuccess = false;
                if (numberAction == 0) {
                    // action cmt

                    SelenideElement inputCmtElement = $x("//textarea[@id='composerInput']");
                    if (inputCmtElement.exists()) {
                        FbGroupPost fbGroupPost = fbGroupPostService.getOneRecruitPostByFbGroupId(fbGroupPostCurrent.getFbGroupId());
                        if (fbGroupPost == null) {
                            fbGroupPost = fbGroupPostService.getOneRecruitPost();
                        }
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
                            open("https://m.facebook.com/"+ fbGroupPostCurrent.getFbGroupId());
//                            joinGroup();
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

                if (feedSuccess) {
                    Integer plusMinute = random.nextInt(10);
                    timeFeedNext = new DateTime().plusMinutes(20 + plusMinute).toDate();
                    FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
                    fbAccountScan.setTimeFeedNext(timeFeedNext);
                    fbAccountScanService.update(fbAccountScan);
                }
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
                    }
                }
            }
        } catch (Throwable t) {
            logger.error("{}", t);
        }
    }

    public void scanRepliesCmtOneCmtLv1(SelenideElement cmtLv1Container) {
        String textLinkRepliesSeeMore = "", cmtLv1Id = "|";
        boolean btnViewPreviousRepliesExist = false, btnViewNextRepliesExist = false, btnRepliesSeeMoreExist = false;

        /** click replies-see-more */
            SelenideElement btnRepliesSeeMore = cmtLv1Container.$x(".//div[contains(@data-sigil,'replies-see-more')]//a[@data-sigil='ajaxify']");
            if (btnRepliesSeeMore.exists()) {
                btnRepliesSeeMoreExist = true;
                textLinkRepliesSeeMore = btnRepliesSeeMore.getText();
                cmtLv1Id = cmtLv1Container.attr("id");
                String textLinkFromCache = "";
                if (!Strings.isNullOrEmpty(cmtLv1Id)) {
                    textLinkFromCache = linkCommentReplyExistCache.get(cmtLv1Id);
                }

                if (!Strings.isNullOrEmpty(textLinkFromCache) && textLinkRepliesSeeMore.equals(textLinkFromCache)) {
                    logger.debug("Found btn replies-see-more same in cache");
                    return;
                }
                orderNextRequestFb();
                btnRepliesSeeMore.click();
                logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
                        getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"),
                        getDistanceRequestReal(), configScan.getLong("min_seconds_between_requests"), "click for see more replies");

            }

        /** click View previous replies */
            SelenideElement btnViewPreviousReplies = cmtLv1Container.$x(".//div[contains(@data-sigil,'replies-see-prev')]//a[@data-sigil='ajaxify']");
            if (btnViewPreviousReplies.exists()) {
                btnViewPreviousRepliesExist = true;
                click_RepliesSeePrev_OfCmtLv1(cmtLv1Container);
            }

        /** click View next replies */
            SelenideElement btnViewNextReplies = cmtLv1Container.$x(".//div[contains(@data-sigil,'replies-see-next')]//a[@data-sigil='ajaxify']");
            if (btnViewNextReplies.exists()) {
                btnViewNextRepliesExist = true;
                click_RepliesSeeNext_OfCmtLv1(cmtLv1Container);
            }

        if (!btnRepliesSeeMoreExist && !btnViewNextRepliesExist && !btnViewPreviousRepliesExist) {
            return;
        }

        /** scan reply cmt */
            List<SelenideElement> listCmtReplyContainer = cmtLv1Container.$$x(".//div[@data-sigil='comment inline-reply']");
            logger.debug("in cmt lv1 {}, listCmtReplyContainer.size {}", cmtLv1Id, listCmtReplyContainer.size());
            for (SelenideElement eachCmtReplyContainer : listCmtReplyContainer) {
                try {
                    String cmtId = "", cmtReplyId = "", originalContent = "", cmtReplyContent = "", fbUid = "", fbAuthorName = "",
                            avatarInfo = "", strTimeCmt = "", strViewIndex ="", distanceMinutesVsPost = null;
                    Date fbReplyTime = null;
                    boolean detectErrorConvertTime = false;

                    detectCharSpecialList = new ArrayList<>();

                    /** scan cmtReplyId */
                        cmtReplyId = eachCmtReplyContainer.attr("id");
                        boolean cmtReplyExistInDb = false;
                        FbComment fbCommentFromDb = fbCommentService.findByReplyCommentId(cmtReplyId);
                        if (fbCommentFromDb != null) {
                            cmtReplyExistInDb = true;
                            logger.debug("Found reply cmt existed in DB");
                        }

                    /** scan author id of reply */
                        FbCandidate fbCandidate = null;
                        try {
                            SelenideElement authorImgContainer = eachCmtReplyContainer.$x(".//div[contains(@data-sigil,'feed_story_ring')]");
                            if (authorImgContainer.exists()) {
                                String data_sigil = authorImgContainer.attr("data-sigil");
                                fbUid = data_sigil.split("story_ring")[1];
                                if (!Strings.isNullOrEmpty(fbUid)) {
                                    fbCandidate = fbCandidateService.findOneByFbUId(fbUid);
                                }
                            }
                        } catch (WebDriverException e) {
                            throw e;
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }

                    /** scan avatar info of author reply */
                        try {
                            if (!cmtReplyExistInDb
                                    || (cmtReplyExistInDb && fbCandidate != null)
                            ) {
                                SelenideElement avatarElement = eachCmtReplyContainer.$x(".//div[contains(@data-sigil,'feed_story_ring')]//i[@role='img' and contains(@aria-label,'profile picture')]");
                                if (avatarElement.exists()) {
                                    avatarInfo = avatarElement.attr("style");
                                    if (cmtReplyExistInDb
                                            && fbCandidate != null && !Strings.isNullOrEmpty("avatarInfo")
                                            && (Strings.isNullOrEmpty(fbCandidate.getAvatarInfo()) || !fbCandidate.getAvatarInfo().equals(avatarInfo))
                                    ) {
                                        fbCandidate.setAvatarInfo(avatarInfo);
                                        fbCandidateService.update(fbCandidate);
                                    }
                                }
                            }
                        } catch (WebDriverException e) {
                            throw e;
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }

                    if (cmtReplyExistInDb) {
                        continue;
                    }

                    /** scan cmtLv1Id of reply*/
                        try {
                            SelenideElement btnLikeElement = eachCmtReplyContainer.$x(".//a[@data-sigil='touchable like-reaction-flyout']");
                            if (btnLikeElement.exists()) {
                                String attrDataUri = btnLikeElement.attr("data-uri");
                                Pattern pattern = Pattern.compile("_([0-9]{1,})&");
                                Matcher matcher = pattern.matcher(attrDataUri);
                                if (matcher.find()) {
                                    cmtId = matcher.group(1);
                                }
                            }
                        } catch (WebDriverException e) {
                            throw e;
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }

                    /** scan content Reply */
                        try {
                            SelenideElement cmtReplyBodyElement = eachCmtReplyContainer.$x(".//div[@data-sigil='comment-body']");
                            if (cmtReplyBodyElement.exists()) {
                                originalContent = cmtReplyBodyElement.getText();
                                if (!Strings.isNullOrEmpty(originalContent)) {
                                    cmtReplyContent = standardizeContent(originalContent);
                                    cmtReplyContent = removeFigureCharacters(cmtReplyContent);

                                    strViewIndex = getContentCheck(cmtReplyContent);
                                }
                                logger.info("cmt reply content: {}", cmtReplyContent);
                            }
                            SelenideElement authorNameElement = cmtReplyBodyElement.parent().$x(".//div//a");
                            if (authorNameElement.exists()) {
                                fbAuthorName = authorNameElement.getText();
                            }
                        } catch (WebDriverException e) {
                            throw e;
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }

                    /** Scan cmt time of reply */
                        try {
                            SelenideElement siblingOfTimeCmtElement = eachCmtReplyContainer.$x(".//div[@data-sigil='ufi-inline-comment-actions']//a[contains(@data-store,'"+ cmtReplyId +"')]");
                            if (siblingOfTimeCmtElement.exists()) {
                                SelenideElement timeCmtElement = siblingOfTimeCmtElement.parent().$x(".//abbr");
                                strTimeCmt = timeCmtElement.getText();
                                if (!Strings.isNullOrEmpty(strTimeCmt)) {
                                    fbReplyTime = DateTimeUtils.getDateFromTitle(strTimeCmt, new Date());
                                    if (fbReplyTime == null) {
                                        logger.error("Error convert time for cmt, fbCmtId: {}, title: {}", cmtReplyId, strTimeCmt);
                                        detectErrorConvertTime = true;
                                    } else {
                                        distanceMinutesVsPost = getDistanceMinutesVsPost(fbReplyTime);
                                    }
                                }
                            }
                        } catch (WebDriverException e) {
                            throw e;
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }

                    FbComment fbComment = createNewComment(cmtId, cmtReplyId, fbUid, fbAuthorName, avatarInfo, originalContent, cmtReplyContent,
                            strViewIndex, fbReplyTime, strTimeCmt, 0, distanceMinutesVsPost);
                    fbCommentService.create(fbComment);

                    /** Notify telegram error convert time */
                        if (detectErrorConvertTime
                                && TelegramNotifierUtils.msgSentMap.get(strTimeCmt) == null)
                        {
                            TelegramNotifierUtils.msgSentMap.put(strTimeCmt, sdf.format(new Date()));
                            TelegramNotifierUtils.Bot01.sendMessageText("Error convert time cmt, id: "+ fbComment.getId() + ", title time: "+ strTimeCmt);
                        }

                    /** Save and notify detect character special */
                        if (detectCharSpecialList.size() > 0) {
                            List<CharacterSpecial>  listSave = new ArrayList<>();
                            for (String strSpecial : detectCharSpecialList) {
                                if (!appParamsScanCmt.charsPendingList.contains(strSpecial)) {
                                    CharacterSpecial newSpecial = new CharacterSpecial();
                                    newSpecial.setStrSpecial(strSpecial);
                                    newSpecial.setStrStandard("");
                                    newSpecial.setCreatedAt(new Date());
                                    newSpecial.setUpdatedAt(new Date());
                                    newSpecial.setPriority(0);
                                    newSpecial.setStatus(5);
                                    newSpecial.setType(CharacterSpecial.Type.FIGURE);
                                    newSpecial.setIdContent(fbComment.getId());
                                    newSpecial.setFoundFrom(CharacterSpecial.FoundFrom.CMT_REPLY);
                                    listSave.add(newSpecial);
                                    appParamsScanCmt.charsPendingList.add(strSpecial);
                                }
                            }
                            characterSpecialService.getDAO().save(listSave);
                            TelegramNotifierUtils.Bot01.sendMessageText("Detect char special in cmt lv1, id: " + fbComment.getId());
                        }

                    /** filter recruiter, candidate for reply */
                        try {
                            if (detectKeywordBlacklistCmtLv1 || fbComment.getUid().equals(fbGroupPostCurrent.getPostAuthorId())) {
                                if (detectKeywordBlacklistCmtLv1) {
                                    fbComment.setNote("cmt lv1 of this reply contains keyword blacklist");
                                    fbCommentService.update(fbComment);
                                } else if (fbComment.getUid().equals(fbGroupPostCurrent.getPostAuthorId())) {
                                    fbComment.setNote("auth reply is auth post");
                                    fbCommentService.update(fbComment);
                                }
                                continue;
                            }

                            /** detect contains link if reply */
                                try {
                                    if (fbComment.getCommentContent().contains("http://") || fbComment.getCommentContent().contains("https://")) {
                                        fbComment.setNote("reply cmt contains link");
                                        fbCommentService.update(fbComment);
                                        continue;
                                    }
                                } catch (Throwable t) {
                                    logger.error("{}", t);
                                }

                            /** detect keyword blacklist in reply */
                                if (checkContainsKeywordBlacklist(fbComment.getCommentContent())) {
                                    fbComment.setStatus(-1);
                                    fbComment.setNote("reply cmt contains keyword blacklist: "+ getKeywordBlacklist(fbComment.getCommentContent()));
                                    fbCommentService.update(fbComment);
                                    continue;
                                }

                            /** detect contains img in reply */
                                try {
                                    SelenideElement imgElement = eachCmtReplyContainer.parent().$x(".//i[@role='img']");
                                    if (imgElement.exists()) {
                                        fbComment.setNote("reply cmt contains img");
                                        fbCommentService.update(fbComment);
                                        continue;
                                    }
                                } catch (Throwable t) {
                                    logger.error("{}", t);
                                }

                            FbComment cmtLv1OfReply = fbCommentService.findOneCmtLv1ByCommentId(cmtId);
                            if (cmtLv1OfReply.getUid().equals(fbComment.getUid())) {
                                fbComment.setNote("auth reply is auth cmt lv1");
                                fbCommentService.update(fbComment);
                                continue;
                            }

                            offerFilterRecruiterCandidateForCmtQueue.offer(fbComment.getId());
                        } catch (WebDriverException e) {
                            throw e;
                        } catch (Throwable t) {
                            logger.error("{}", t);
                        }

                } catch (WebDriverException e) {
                    throw e;
                } catch (Throwable t) {
                    logger.error("{}", t);
                }
            }

        if (btnRepliesSeeMoreExist) {
            linkCommentReplyExistCache.put(cmtLv1Id, textLinkRepliesSeeMore, 14l, TimeUnit.DAYS);
            logger.debug("putted link btn replies-see-more to linkCommentReplyExistCache");
        }
    }

    @SneakyThrows
    public boolean tryNextPageCmt() {
        try {
            SelenideElement aLinkNextOtherCmt = $x("//div[contains(@id,'see_next')]//a[@data-sigil='ajaxify']");
            if (aLinkNextOtherCmt.exists()) {
                List<SelenideElement> listCmtLv1Container = $$x("//div[@data-sigil='comment']");

                Integer sizeCmtLv1Before = listCmtLv1Container.size();
                orderNextRequestFb();
                aLinkNextOtherCmt.click();
                logRequestFacebookService.createLog(String.valueOf(fbAccountId), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
                        getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"),
                        getDistanceRequestReal(), configScan.getLong("min_seconds_between_requests"), "View more comments… (lv1)");

                /** check Fb suggest limit cmt */
                SelenideElement warningSpamElement = $x("//div[@id='root']//div[@data-sigil='marea']//a[contains(@href,'/help/')]");
                if (warningSpamElement.exists()) {
                    System.out.println(sdf.format(new Date()) + " Warning Fb limit content, Fb think spam, group config: " + groupCfgScanForThisAcc + ", acc: " + fbAccountId);
                    logger.debug(sdf.format(new Date()) + " Warning Fb limit content, Fb think spam, group config: " + groupCfgScanForThisAcc + ", acc: " + fbAccountId);
                    return false;
                }

                Integer sizeCmtLv1After = listCmtLv1Container.size();
                if (sizeCmtLv1Before < sizeCmtLv1After) {
                    return true;
                } else {
                    for (int i = 0; i < 25; i++) {
                        try {
                            if (aLinkNextOtherCmt.exists()) {
                                String classOffDivSeeNext = aLinkNextOtherCmt.parent().attr("class");
                                if (!Strings.isNullOrEmpty(classOffDivSeeNext)
                                        && classOffDivSeeNext.equals("async_elem_preprocess async_elem_saving")
                                ) {
                                    Thread.sleep(500);
                                } else {
                                    break;
                                }
                            } else {
                                break;
                            }
                        } catch (Throwable t) {
                            logger.error("error in 'for' of tryNextPageCmt(), {}", t);
                            break;
                        }
                    }

                    sizeCmtLv1After = listCmtLv1Container.size();
                    if (sizeCmtLv1Before < sizeCmtLv1After) {
                        return true;
                    }

                }
            }
        } catch (WebDriverException e) {
            throw e;
        } catch (Throwable t) {
            logger.error("{}", t);
        }
        return false;
    }

    @SneakyThrows
    public boolean tryPrevPageCmt() {
        try {
            SelenideElement aLinkNextOtherCmt = $x("//div[contains(@id,'see_prev')]//a[@data-sigil='ajaxify']");
            if (aLinkNextOtherCmt.exists()) {
                List<SelenideElement> listCmtLv1Container = $$x("//div[@data-sigil='comment']");

                Integer sizeCmtLv1Before = listCmtLv1Container.size();
                orderNextRequestFb();
                aLinkNextOtherCmt.click();
                logRequestFacebookService.createLog(String.valueOf(fbAccountId), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
                        getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"),
                        getDistanceRequestReal(), configScan.getLong("min_seconds_between_requests"), "View previous comments… (lv1)");

                /** check Fb suggest limit cmt */
                SelenideElement warningSpamElement = $x("//div[@id='root']//div[@data-sigil='marea']//a[contains(@href,'/help/')]");
                if (warningSpamElement.exists()) {
                    System.out.println(sdf.format(new Date()) + " Warning Fb limit content, Fb think spam, group config: " + groupCfgScanForThisAcc + ", acc: " + fbAccountId);
                    logger.debug(sdf.format(new Date()) + " Warning Fb limit content, Fb think spam, group config: " + groupCfgScanForThisAcc + ", acc: " + fbAccountId);
                    return false;
                }

                Integer sizeCmtLv1After = listCmtLv1Container.size();
                if (sizeCmtLv1Before < sizeCmtLv1After) {
                    return true;
                } else {
                    for (int i = 0; i < 25; i++) {
                        try {
                            if (aLinkNextOtherCmt.exists()) {
                                String classOffDivSeeNext = aLinkNextOtherCmt.parent().attr("class");
                                if (!Strings.isNullOrEmpty(classOffDivSeeNext)
                                        && classOffDivSeeNext.equals("async_elem_preprocess async_elem_saving")
                                ) {
                                    Thread.sleep(500);
                                } else {
                                    break;
                                }
                            } else {
                                break;
                            }
                        } catch (Throwable t) {
                            logger.error("error in 'for' of tryNextPageCmt(), {}", t);
                            break;
                        }
                    }

                    sizeCmtLv1After = listCmtLv1Container.size();
                    if (sizeCmtLv1Before < sizeCmtLv1After) {
                        return true;
                    }

                }
            }
        } catch (WebDriverException e) {
            throw e;
        } catch (Throwable t) {
            logger.error("{}", t);
        }
        return false;
    }

    void click_RepliesSeePrev_OfCmtLv1 (SelenideElement cmtLv1Container) {
        try {
            List<SelenideElement> listCmtReplyContainer = cmtLv1Container.$$x(".//div[@data-sigil='comment inline-reply']");

            SelenideElement btnViewPreviousReplies = cmtLv1Container.$x(".//div[contains(@data-sigil,'replies-see-prev')]//a[@data-sigil='ajaxify']");
            while (btnViewPreviousReplies.exists()) {
                try {
                    Integer amountReplyBefore = listCmtReplyContainer.size();
                    orderNextRequestFb();
                    btnViewPreviousReplies.click();
                    logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
                            getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"),
                            getDistanceRequestReal(), configScan.getLong("min_seconds_between_requests"), "click View previous replies");

                    Integer amountReplyAfter = listCmtReplyContainer.size();
                    if (amountReplyBefore < amountReplyAfter) {
                        continue;
                    }

                    boolean isLoading = false;
                    for (int i = 0; i < 25; i++) {
                        try {
                            if (btnViewPreviousReplies.exists()) {
                                String classOfBtn = btnViewPreviousReplies.attr("class");
                                if (!Strings.isNullOrEmpty(classOfBtn)
                                        && classOfBtn.equals("async_elem_preprocess async_elem_saving")
                                ) {
                                    isLoading = true;
                                    Thread.sleep(500);
                                } else {
                                    isLoading = false;
                                    break;
                                }
                            } else {
                                break;
                            }
                        } catch (Throwable t) {
                            logger.error("error in 'for' of click_RepliesSeePrev_OfCmtLv1(), {}", t);
                            isLoading = false;
                            break;
                        }
                    }
                    if (isLoading) {
                        break;
                    } else {
                        amountReplyAfter = listCmtReplyContainer.size();
                        if (amountReplyBefore < amountReplyAfter) {
                            continue;
                        }
                    }
                } catch (WebDriverException e) {
                    throw e;
                } catch (Throwable t) {
                    logger.error("{}", t);
                    break;
                }
            }
        } catch (WebDriverException e) {
            throw e;
        } catch (Throwable t) {
            logger.error("{}", t);
        }
    }

    void click_RepliesSeeNext_OfCmtLv1 (SelenideElement cmtLv1Container) {
        try {
            List<SelenideElement> listCmtReplyContainer = cmtLv1Container.$$x(".//div[@data-sigil='comment inline-reply']");

            SelenideElement btnViewNextReplies = cmtLv1Container.$x(".//div[contains(@data-sigil,'replies-see-next')]//a[@data-sigil='ajaxify']");
            while (btnViewNextReplies.exists()) {
                try {
                    Integer amountReplyBefore = listCmtReplyContainer.size();
                    orderNextRequestFb();
                    btnViewNextReplies.click();
                    logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
                            getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"),
                            getDistanceRequestReal(), configScan.getLong("min_seconds_between_requests"), "click View next replies");

                    Integer amountReplyAfter = listCmtReplyContainer.size();
                    if (amountReplyBefore < amountReplyAfter) {
                        continue;
                    }

                    boolean isLoading = false;
                    for (int i = 0; i < 25; i++) {
                        try {
                            if (btnViewNextReplies.exists()) {
                                String classOfBtn = btnViewNextReplies.attr("class");
                                if (!Strings.isNullOrEmpty(classOfBtn)
                                        && classOfBtn.equals("async_elem_preprocess async_elem_saving")
                                ) {
                                    isLoading = true;
                                    Thread.sleep(500);
                                } else {
                                    isLoading = false;
                                    break;
                                }
                            } else {
                                break;
                            }
                        } catch (Throwable t) {
                            logger.error("error in 'for' of click_RepliesSeeNext_OfCmtLv1(), {}", t);
                            isLoading = false;
                            break;
                        }
                    }
                    if (isLoading) {
                        break;
                    } else {
                        amountReplyAfter = listCmtReplyContainer.size();
                        if (amountReplyBefore < amountReplyAfter) {
                            continue;
                        }
                    }
                } catch (WebDriverException e) {
                    throw e;
                } catch (Throwable t) {
                    logger.error("{}", t);
                    break;
                }
            }
        } catch (WebDriverException e) {
            throw e;
        } catch (Throwable t) {
            logger.error("{}", t);
        }
    }

    public boolean checkContainsKeywordBlacklist(String content) {
        String contentLowerCase = content.toLowerCase();

        for (String keyword : appParamsScanCmt.listKeywordBlacklist) {
            if (contentLowerCase.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public String getKeywordBlacklist(String content) {
        String contentLowerCase = content.toLowerCase();

        for (String keyword : appParamsScanCmt.listKeywordBlacklist) {
            if (contentLowerCase.contains(keyword)) {
                return keyword;
            }
        }
        return "";
    }

    FbComment createNewComment(String commentId, String replyCmtId, String uid, String authorName, String avatarInfo, String originalCmtContent,
                               String cmtContent, String strViewIndex, Date cmtDate, String strTimeCmt, Integer status, String distanceMinutesVsPost)
    {
        FbComment fbComment = new FbComment();
        fbComment.setUid(uid);
        fbComment.setDisplayName(authorName);
        fbComment.setPostId(String.valueOf(fbGroupPostCurrent.getFbPostId()));
        fbComment.setOriginalCommentContent(originalCmtContent);
        fbComment.setCommentContent(cmtContent);
        fbComment.setAction(strViewIndex);
        fbComment.setCommentDate(cmtDate);
        fbComment.setDescription(strTimeCmt);
        fbComment.setAvatarInfo(avatarInfo);
        fbComment.setStatus(status);
        fbComment.setVersion(distanceMinutesVsPost);
        fbComment.setCreatedDate(new Date());
        fbComment.setCommentId(commentId);
        fbComment.setReplyCommentId(replyCmtId);
        return fbComment;
    }

    String standardizeContent (String content) {
        for (CharacterSpecial cs : appParamsScanCmt.characterSpecialList) {
            content = content.replaceAll(cs.getStrSpecial(), cs.getStrStandard());
        }
        return content;
    }

    String removeFigureCharacters(String content) {
        for (String fc : appParamsScanCmt.figureCharacters) {
            try {
                String strSpecial = "";
                String strReplace = "";
                for (int i = 0; i < fc.length(); i++) {
                    strSpecial += fc.charAt(i);
                    strReplace += "*";
                }
                content = content.replaceAll(strSpecial, strReplace);
            } catch (Throwable t) {
                logger.error("{}", t);
            }
        }
        return content;
    }

    String getContentCheck(String content) {
        String strViewIndex = "";
        int idxIgnore = -1;
        for (int i=0; i<content.length(); i++) {
            if (!appParamsScanCmt.charactersInvalid.contains(content.substring(i, i+1))
                    && !appParamsScanCmt.charsPendingList.contains(content.substring(i, i+1))
            ) {
                strViewIndex += "(\uD83D\uDC1E" + i + ")" + content.charAt(i);
                if (i==idxIgnore) {
                    continue;
                }
                String strSpecial = "";
                if (i<content.length()-1
                        && !appParamsScanCmt.charactersInvalid.contains(content.substring(i+1, i+2))
                        && !appParamsScanCmt.charsPendingList.contains(content.substring(i+1, i+2))
                ) {
                    idxIgnore = i+1;
                    strSpecial = content.substring(i, i+2);
                } else {
                    strSpecial = content.substring(i, i+1);
                }
                if (!appParamsScanCmt.charsPendingList.contains(strSpecial)
                        && !appParamsScanCmt.charsPendingList.contains(strSpecial)
                        && !detectCharSpecialList.contains(strSpecial)
                ) {
                    detectCharSpecialList.add(strSpecial);
                }
            } else {
                strViewIndex += content.charAt(i);
            }
        }
        return strViewIndex;
    }

    void removeElement(SelenideElement element) {
        javascriptExecutor.executeScript("arguments[0].parentNode.removeChild(arguments[0])", element.toWebElement());
    }

    public Integer getCurrentCacheSizeThisAcc() {
        try {
            return requestFbLimitCacheThisAcc.size();
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadParameterHazelcast();
            return requestFbLimitCacheThisAcc.size();
        } catch (Throwable t) {
            return null;
        }
    }

    Long getDistanceRequestReal() {
        long currentMillis = System.currentTimeMillis();
        long distanceMillis = currentMillis - lastRequestFb;
        long distanceSeconds = (long) ((int)distanceMillis/100)/10;
        lastRequestFb = currentMillis;
        return distanceSeconds;
    }

    String getDistanceMinutesVsPost(Date cmtTime) {
        if (fbGroupPostCurrent.getFbPostCreatedDate() == null) {
            convertDateForOnePost(fbGroupPostCurrent);
        }
        if (fbGroupPostCurrent.getFbPostCreatedDate() != null) {
            try {
                Long millis = cmtTime.getTime() - fbGroupPostCurrent.getFbPostCreatedDate().getTime();
                Integer distanceMinuteVsPost = (int) (millis / 60000);
                return distanceMinuteVsPost.toString();
            } catch (Throwable t) {
                logger.error("{}", t);
            }
        }
        return null;
    }

    public void convertDateForOnePost(FbGroupPost fbGroupPost) {
        try {
            Date date = null;
            if (fbGroupPost != null) {
                date = DateTimeUtils.getDateFromTitle(fbGroupPost.getPageUrl(), fbGroupPost.getCreatedDate());
                if (date != null) {
                    fbGroupPost.setFbPostCreatedDate(date);
                    fbGroupPostService.update(fbGroupPost);
                } else {
                    logger.error("Error convert date for fbGroupPost, id: {}, title: {}", fbGroupPost.getId(), fbGroupPost.getPageUrl());
                    if (fbGroupPost.getPageUrl()!=null
                            && TelegramNotifierUtils.msgSentMap.get(fbGroupPost.getPageUrl())!=null)
                    {
                        TelegramNotifierUtils.msgSentMap.put(fbGroupPost.getPageUrl(), sdf.format(new Date()));
                        TelegramNotifierUtils.Bot01.sendMessageText("Error convert time fbGroupPost, id: "+ fbGroupPost.getId()+", title time: "+ fbGroupPost.getPageUrl());
                    }
                }
            }
        } catch (Throwable t) {
            logger.error("{}", t);
        }
    }

    private void filterRecruiterAndCandidateForPost(Long fbPostId) {
        try {
            if (fbPostId != null) {
                FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(fbPostId);

                if (fbGroupPost != null) {
                    fbGroupPost.setStatusFilterRecruiterCandidate(1);
                    fbGroupPostService.update(fbGroupPost);

                    String content = fbGroupPost.getPostContent();
                    String fbAuthorId = fbGroupPost.getPostAuthorId();
                    String fbAuthorName = fbGroupPost.getPostAuthor();
                    Long jobId = fbGroupPost.getJobId();
                    Integer locationId = fbGroupPost.getLocationId();

                    filterService.filterRecruiterAndCandidate(fbAuthorId, fbAuthorName, content, jobId, locationId,
                                                                CandidateJob.FoundFrom.FOUND_FROM_POST, fbPostId);
                } else {
                    logger.error("ERROR fbGroupPost " + fbPostId + " from Db is null");
                }
            } else {
            }
        } catch (Throwable t) {
            logger.error("{}", t);
        }
    }

    void sleepToNextRequest() {
        try {
            while (true) {
                configScan = (JSONObject) appParamsScanCmt.mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
                Integer limitRequestOneHour = configScan.getInt("limit_request_one_hour");
                Long minSecondBetweenRequests = configScan.getLong("min_seconds_between_requests");
                Long millisIntervalSleepsToNextRequest = configScan.getLong("millis_interval_sleeps_to_next_request");

                try {
                    requestFbLimitCacheThisAcc.size();
                } catch (HazelcastClientNotActiveException | HazelcastException e) {
                    reloadParameterHazelcast();
                }
                if (requestFbLimitCacheThisAcc.size() < limitRequestOneHour) {
                    Long currentTimeMillis = System.currentTimeMillis();
                    if (requestFbLimitCacheThisAcc.size() > 0) {
                        Long lastTimeMillis = Collections.max(requestFbLimitCacheThisAcc.values());
                        while (requestFbLimitCacheThisAcc.get(currentTimeMillis) != null
                                || (currentTimeMillis - lastTimeMillis < minSecondBetweenRequests * 1000)
                        ) {
                            try {
                                Thread.sleep(millisIntervalSleepsToNextRequest);
                                if (requestFbLimitCacheThisAcc.size() >= limitRequestOneHour) {
                                    logger.debug("{} limit request {}/{}", fbAccountId, requestFbLimitCacheThisAcc.size(), limitRequestOneHour);
                                    Thread.sleep(10000);
                                    continue;
                                }
                                if (requestFbLimitCacheThisAcc.size() == 0) {
                                    return;
                                }
                                currentTimeMillis = System.currentTimeMillis();
                                lastTimeMillis = Collections.max(requestFbLimitCacheThisAcc.values());
                            } catch (HazelcastClientNotActiveException | HazelcastException e) {
                                reloadParameterHazelcast();
                                if (requestFbLimitCacheThisAcc.size() >= limitRequestOneHour) {
                                    logger.debug("{} limit request {}/{}", fbAccountId, requestFbLimitCacheThisAcc.size(), limitRequestOneHour);
                                    Thread.sleep(10000);
                                    continue;
                                }
                                if (requestFbLimitCacheThisAcc.size() == 0) {
                                    return;
                                }
                                currentTimeMillis = System.currentTimeMillis();
                                lastTimeMillis = Collections.max(requestFbLimitCacheThisAcc.values());
                            } catch (Throwable t) {
                                logger.error("{}", t);
                            }
                        }
                    }
                    return;
                } else {
                    logger.debug("{} limit request {}/{}", fbAccountId, requestFbLimitCacheThisAcc.size(), limitRequestOneHour);
                    Thread.sleep(10000);
                }
            }
        } catch (Throwable t) {
            logger.error("{}", t);
        }
    }

    @SneakyThrows
    void orderNextRequestFb() {
        groupCfgScanForThisAcc = (String) appParamsScanCmt.mapAcc_GroupCfgScan.get(String.valueOf(fbAccountId));
        configScan = (JSONObject) appParamsScanCmt.mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
        while (!tryOfferRequestFbThisAccount(configScan.getInt("limit_request_one_hour"),
                                                                    configScan.getLong("min_seconds_between_requests"), configScan.getLong("millis_interval_sleeps_to_next_request"))
        ) {
            Thread.sleep(10000); // todo bỏ dòng này, xử lý chuyển quét sang acc khác
            groupCfgScanForThisAcc = (String) appParamsScanCmt.mapAcc_GroupCfgScan.get(String.valueOf(fbAccountId));
            configScan = (JSONObject) appParamsScanCmt.mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
        }
    }

    @SneakyThrows
    void openLink(String link) throws CheckpointException {
        orderNextRequestFb();
        Selenide.open(link);
        logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
                                            getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"));

        if (DetectCheckpointUtils.detectCheckpointLv1()) {
            throw new CheckpointException();
        }
    }

    void putToListPostIdScanningCmtCache(Long fbPostId) {
        try {
            listFbPostIdScanningCmt.put(fbPostId, nodeId+"|"+fbAccountId+"|"+ System.currentTimeMillis(), 1, TimeUnit.MINUTES);
        } catch (HazelcastClientNotActiveException e) {
            reloadParameterHazelcast();
            listFbPostIdScanningCmt.put(fbPostId, nodeId+"|"+fbAccountId+"|"+ System.currentTimeMillis(), 1, TimeUnit.MINUTES);
        }
    }

    void removeInListPostIdScanningCmtCache(Long fbPostId) {
        try {
            listFbPostIdScanningCmt.remove(fbPostId);
        } catch (HazelcastClientNotActiveException e) {
            reloadParameterHazelcast();
            listFbPostIdScanningCmt.remove(fbPostId);
        }
    }

    boolean tryOfferRequestFbThisAccount(Integer limitRequestOneHour, Long minSecondBetweenRequests, Long millisIntervalSleepsToNextRequest) {
        try {
            try {
                requestFbLimitCacheThisAcc.size();
            } catch (HazelcastClientNotActiveException | HazelcastException e) {
                reloadParameterHazelcast();
            }
            if (requestFbLimitCacheThisAcc.size() < limitRequestOneHour) {
                Long currentTimeMillis = System.currentTimeMillis();
                if (requestFbLimitCacheThisAcc.size() > 0) {
                    Long lastTimeMillis = Collections.max(requestFbLimitCacheThisAcc.values());
                    while (requestFbLimitCacheThisAcc.get(currentTimeMillis) != null
                            || (currentTimeMillis - lastTimeMillis < minSecondBetweenRequests * 1000)
                    ) {
                        try {
                            Thread.sleep(millisIntervalSleepsToNextRequest);
                            if (requestFbLimitCacheThisAcc.size() >= limitRequestOneHour) {
                                logger.debug("{} limit request {}/{}", fbAccountId, requestFbLimitCacheThisAcc.size(), limitRequestOneHour);
                                return false;
                            }
                            if (requestFbLimitCacheThisAcc.size() == 0) {
                                break;
                            }
                            currentTimeMillis = System.currentTimeMillis();
                            lastTimeMillis = Collections.max(requestFbLimitCacheThisAcc.values());
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }
                requestFbLimitCacheThisAcc.putIfAbsent(currentTimeMillis, currentTimeMillis, 1, TimeUnit.HOURS);
                Long valueInCache = requestFbLimitCacheThisAcc.get(currentTimeMillis);
                if (valueInCache != null) {
                    return true;
                }
            } else {
                logger.debug("{} limit request {}/{}", fbAccountId, requestFbLimitCacheThisAcc.size(), limitRequestOneHour);
            }
        } catch (Throwable t) {
            logger.error("{}", t);
        }

        return false;
    }

/** For process */

    void alertError(String content, Integer type){
        logger.error(content);
        HistoryScanError historyScanError = new HistoryScanError();
        historyScanError.setType(type);

        WebDriver webDriver = WebDriverRunner.getWebDriver();
        historyScanError.setLinkPage(webDriver.getCurrentUrl());
        historyScanError.setDescription(content);
        historyScanError.setStatus(0);

        historyScanErrorService.create(historyScanError);

//        /** Check limit content alert telegram */
//        limitContentAlertTelegramCache.cleanUp();
//        String key =  limitContentAlertTelegramCache.getIfPresent(content);
//        if (Strings.isNullOrEmpty(key)) {
//            TelegramNotifierUtils.Bot01.sendMessageText(content);
//        }

        /** Sleep for check */
//        sleepForCheck();
    }

    void sleepForCheck() {
        if(isDev) {
            sleepForDevDebug = true;
            while (sleepForDevDebug) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void sleep(int miniSecond) {
        try {
            Date timeNextCycle = (new DateTime()).plusMillis(miniSecond).toDate();
            while (!forceRetry && (new Date()).before(timeNextCycle)) {
                Thread.sleep(1000);
            }
            forceRetry = false;
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
        }
    }

    private void checkRemoveCache() {
        if (!disabledCacheFirefox && (System.currentTimeMillis() - lastTimeMillisRemoveCache) > 60000) {
            lastTimeMillisRemoveCache = System.currentTimeMillis();
            RemoveCacheUtils.removeCache();
        }
    }

    private void checkRestartBrowser() {
//        if (!disabledCacheFirefox) {
//            int minuteCfgToMiniSecond = minuteCfgForForceRestartBrowser * 60 * 1000;
            int minuteCfgToMiniSecond = 120 * 60 * 1000;
            if (listLoggedByCookies.contains(fbAccountId+"")) {
                minuteCfgToMiniSecond = 15 * 60 * 1000;
            }
            if ((System.currentTimeMillis() - lastTimeStartedBrowser) > minuteCfgToMiniSecond) {
                lastTimeStartedBrowser = System.currentTimeMillis();
                forceRestartBrowser = true;
            }
//        }
    }

    private void checkSwitchToNewWindow() {
        if (disabledCacheFirefox) {
            int minuteCfgToMiniSecond = minuteCfgSwitchToNewWindow * 60 * 1000;
            if ((System.currentTimeMillis() - lastTimeForceSwitchToNewWindow) > minuteCfgToMiniSecond) {
                lastTimeForceSwitchToNewWindow = System.currentTimeMillis();

                WebDriver driver = WebDriverRunner.getWebDriver();
                JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
                jsExecutor.executeScript("window.open('about:blank','_blank');");
                List<String> tabs = new ArrayList<String>(driver.getWindowHandles());
                driver.switchTo().window(tabs.get(0));
                driver.close();

                tabs = new ArrayList<String>(driver.getWindowHandles());
                driver.switchTo().window(tabs.get(0));

                disableCacheFirefox();
                disabledCacheFirefox =  checkDisabledCacheFirefox();
            }
        }
    }

    @SneakyThrows
    public void disableCacheFirefox() {
        WebDriver driver = WebDriverRunner.getWebDriver();
        driver.navigate().to("about:config");
        SelenideElement btnWaringElement = Selenide.$x("//button[@id='warningButton']");
        if (!btnWaringElement.exists()) {
            logger.debug("//button[@id='warningButton'] not exist");
            return;
        }
        btnWaringElement.click();

        SelenideElement aboutCfgSearchElement = Selenide.$x("//input[@id='about-config-search']");
        if (!aboutCfgSearchElement.exists()) {
            logger.error("//input[@id='about-config-search'] not exist");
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

    @SneakyThrows
    boolean checkDisabledCacheFirefox() {
        try {
            WebDriver driver = WebDriverRunner.getWebDriver();
            driver.navigate().to("about:config");
            SelenideElement btnWaringElement = Selenide.$x("//button[@id='warningButton']");
            if (!btnWaringElement.exists()) {
                logger.error("//button[@id='warningButton'] not exist");
                return false;
            }
            btnWaringElement.click();

            SelenideElement aboutCfgSearchElement = Selenide.$x("//input[@id='about-config-search']");
            if (!aboutCfgSearchElement.exists()) {
                logger.error("//input[@id='about-config-search'] not exist");
                return false;
            }
            aboutCfgSearchElement.setValue("browser.cache.disk.enable");
            Thread.sleep(3000);

            if (getValueEnableCacheFirefox() == true) {
                return false;
            } else {
                return true;
            }
        } catch (Throwable t) {
            logger.error("{}", t);
        }
        return false;
    }

    void pushToListAccRunningThisNode() {
        try {
            listAccRunningThisNode.put(fbAccountId+"", fbAccountId+"", 2, TimeUnit.MINUTES);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadParameterHazelcast();
            listAccRunningThisNode.put(fbAccountId+"", fbAccountId+"", 2, TimeUnit.MINUTES);
        } catch (Throwable t) {
            logger.error("{}", t);
        }
    }

}
