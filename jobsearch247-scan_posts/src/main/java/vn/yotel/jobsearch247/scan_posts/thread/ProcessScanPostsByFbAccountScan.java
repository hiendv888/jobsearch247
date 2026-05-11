package vn.yotel.jobsearch247.scan_posts.thread;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.google.common.base.Strings;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.commons.util.LogApmUtil;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.*;
import vn.yotel.jobsearch247.core.model.exceptions.CheckpointException;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.service.*;
import vn.yotel.jobsearch247.core.util.*;
import vn.yotel.jobsearch247.scan_posts.AppParamsScanPost;
import vn.yotel.thread.ManageableThread;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Selenide.*;

/** Mission:
 * - Scan post of group
 * - Call save history scan posts
 * - Call summary today posts for a group
 **/

@Slf4j
public class ProcessScanPostsByFbAccountScan extends ManageableThread {
    boolean loadParamsForProcessSuccess = false;

    /** Queue */
        Map<String /* fbAccountScanId */, Queue<String /* fbGroupId */>> mapQueueScanPost; // From ScanPostManagerService offer to this
        Queue<String /* fbGroupId */> scanPostByThisAccountQueue;
        Queue<String /* fbGroupId */> offerScanPostQueue;
        Queue<String /* fbGroupId */> offerScanPostQueuePriority;
        Queue<String /* fbPostId */> scanDetailsContentPostQueue; // This offer to ProcessScanContentForPost
        Queue<String /* fbPostId */> offerFilterRecruiterAndCandidateQueue; // This offer to ProcessFilterRecruiterAndCandidate
        Queue<String> scanAuthorIdForPostQueue;
        Queue<Long /* fbPostId */> offerScanCommentQueue;
        Queue<Long /* fbPostId */> offerScanCommentQueuePriority;
        IMap<String /* fbGroupId */, String /* list fb_acc_id|timeMillisPut */> listOfferScanPostPrivate;


    IMap<String /* fbPostId */, String /* nodeId|fbAccId|timeMillis */> listFbGroupIdScanningPost;
    Map<String , String> mapStrSpecial_strStandard;

    /** Service */
        FbGroupPostService fbGroupPostService;
        FbGroupService fbGroupService;
        FbAccountScanService fbAccountScanService;
        ScanPostHistoryService scanPostHistoryService;
        RptSummaryPostDailyService rptSummaryPostDailyService;
        SysParamService sysParamService;
        FbRecruiterService fbRecruiterService;
        FbCandidateService fbCandidateService;
        LogRequestFacebookService logRequestFacebookService;
        CharacterSpecialService characterSpecialService;

    /** info */
        String nodeId;
        Long fbAccountId = 0l;
        String fbUserName = "", fbPassword = "";
        String groupCfgScanForThisAcc = "0";
        List<FbGroup> fbGroupList;
        Date timeNextCycle = new Date();
        String urlPage = "";
        Integer indexPostCurrent = 0;
        Integer indexEnd = 0;
        Integer allPostSize = 0;

    /** sp */
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        SimpleDateFormat sdf2 = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        Pattern patternForLinkPost = Pattern.compile("/groups/(.+)\\?view=permalink&id=([0-9]{1,})&");
        Pattern patternForLinkAuthorCase1 = Pattern.compile("/profile.php\\?id=(.+)&refid");
        Pattern patternForLinkAuthorCase2 = Pattern.compile("Acontent_owner_id_new.([0-9]{1,})%3");
        Matcher matcher = null;
        LoginPage loginPage;
        JavascriptExecutor javascriptExecutor = null;
        HazelcastInstance hazelcastClient = HazelcastUtil.hazelcastClient();
        IMap<Long, Long> requestFbLimitCacheThisAcc;
        IMap<String /* fbPostId */, String /* textAmountCmt */> amountCmtOfPostHzCache;
        AppParamsScanPost appParamsScanPost;
        boolean detectCharSpecialInCurrentPost = false;
        List<CharacterSpecial> detectCharSpecialList = new ArrayList<>();
        boolean disabledCacheFirefox = false;
        IMap<String, String> listAccRunningThisNode;
        List<String> listLoggedByCookies;

        Date timeFeedNext = new Date();


    /** For remove cache browser */
        long lastTimeMillisRemoveCache = System.currentTimeMillis();

    /** Config */
        int pageMax = 70, // giới hạn số page tối đa được quét bởi 1 group
            amountPageNotFountNewPostMax = 50; // giới hạn số lượng liên tiếp page không có new post được quét
        JSONObject configScan;
        Map<String, Object> mapGroup_ConfigScan;
        Map<String, Object> mapAcc_GroupCfgScan;

    /** For check restart browser */
        boolean forceRestartBrowser = false;
        long lastTimeStartedBrowser = System.currentTimeMillis();
        int minuteCfgForForceRestartBrowser = 2*60;

        int minuteCfgSwitchToNewWindow = 5;
        long lastTimeForceSwitchToNewWindow = System.currentTimeMillis();

    /** For save history scan post */
        List<String> listFindPostOfGroup = new ArrayList<>();
        int page = 0, amountNewPost = 0;
        int countSuggestDuplicatePost = 0, amountPostExist = 0;
        ScanPostHistory scanPostHistoryCurrent = null;
        String fbGroupIdCurrent = "";

    /** For dev */
        private static boolean isDev = true;
        public static boolean forceScan = false;

    List<SelenideElement> allPostContainerElement = $$x(Constants.ElementsForScanPost.CONTAINER_POST_ELEMENTS);

    @SuppressWarnings("unchecked")
    @Override
    protected void loadParameters() throws AppException {
        super.loadParameters();
        try {
            loadParams();

            boolean loadParamsHz = loadParametersHazelcast();
            if (!loadParamsHz) {
                reloadParameterHazelcast();
            }

            loadParamsForProcessSuccess = true;
        } catch (Throwable t) {
            log.error("{}", t);
            loadParamsForProcessSuccess = false;
        }
    }

    public void loadParams() {
        fbAccountId = params.getLong("fbAccountId");

        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");
        fbGroupService = (FbGroupService) AppContext.getBean("fbGroupService");
        fbAccountScanService = (FbAccountScanService) AppContext.getBean("fbAccountScanService");
        scanPostHistoryService = (ScanPostHistoryService) AppContext.getBean("scanPostHistoryService");
        rptSummaryPostDailyService = (RptSummaryPostDailyService) AppContext.getBean("rptSummaryPostDailyService");
        sysParamService = (SysParamService) AppContext.getBean("sysParamService");
        fbRecruiterService = (FbRecruiterService) AppContext.getBean("fbRecruiterService");
        fbCandidateService = (FbCandidateService) AppContext.getBean("fbCandidateService");
        logRequestFacebookService = (LogRequestFacebookService) AppContext.getBean("logRequestFacebookService");
        characterSpecialService = (CharacterSpecialService) AppContext.getBean("characterSpecialService");
        listLoggedByCookies = (List<String>) AppContext.getBean("listLoggedByCookies");

        nodeId = (String) AppContext.getBean("nodeId");
        mapGroup_ConfigScan = (Map<String, Object>) AppContext.getBean("mapGroup_ConfigScan");
        mapAcc_GroupCfgScan = (Map<String, Object>) AppContext.getBean("mapAcc_GroupCfgScan");

        scanDetailsContentPostQueue = (Queue<String>) AppContext.getBean("scanDetailsContentPostQueue");
        scanAuthorIdForPostQueue = (Queue<String>) AppContext.getBean("scanAuthorIdForPostQueue");
        offerFilterRecruiterAndCandidateQueue = (Queue<String>) AppContext.getBean("offerFilterRecruiterAndCandidateQueue");
        mapQueueScanPost = (Map<String /* fbAccountScanId */, Queue<String /* fbGroupId */>>) AppContext.getBean("mapQueueScanPost");

        appParamsScanPost = (AppParamsScanPost) AppContext.getBean("appParamsScanPost");

        scanPostByThisAccountQueue = (Queue<String>) mapQueueScanPost.get(String.valueOf(fbAccountId));
        if (scanPostByThisAccountQueue == null) {
            scanPostByThisAccountQueue = new ConcurrentLinkedQueue<>();
            mapQueueScanPost.put(String.valueOf(fbAccountId), scanPostByThisAccountQueue);
        }

        loginPage = new LoginPage();
        FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
        fbUserName = fbAccountScan.getFbUserName();
        fbPassword = fbAccountScan.getFbPassword();
        groupCfgScanForThisAcc = fbAccountScan.getGroup();
        mapAcc_GroupCfgScan.put(String.valueOf(fbAccountId), groupCfgScanForThisAcc);
        configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");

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
                offerScanPostQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanPostQueue");
                offerScanPostQueue.size();
                offerScanPostQueuePriority = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanPostQueuePriority");
                listFbGroupIdScanningPost = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listFbGroupIdScanningPost");
                requestFbLimitCacheThisAcc = hazelcastClient.getMap(Constants.HzKey.PREFIX + fbAccountId);
                amountCmtOfPostHzCache = hazelcastClient.getMap(Constants.HzKey.PREFIX + "amountCmtOfPostHzCache");
                offerScanCommentQueue = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanCommentQueue");
                offerScanCommentQueuePriority = hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanCommentQueuePriority");
                listOfferScanPostPrivate = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listOfferScanPostPrivate");
                listAccRunningThisNode = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listAccRunningNode" + nodeId);
                return true;
            }
        } catch (Throwable t) {
            log.error("{}", t);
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
                log.error("reload params Hz fail!");
                Thread.sleep(5000);
            }
        }
    }

    @Override
    protected boolean processSession() throws AppException {
        if (loadParamsForProcessSuccess) {
            scanPosts();
        }
        return true;
    }

    private void scanPosts() {
        try {
            while (!requireStop) {
                try {
                    forceRestartBrowser = false;
                    lastTimeStartedBrowser = System.currentTimeMillis();

                    try {
                        boolean logged = loginPage.doLogIn(String.valueOf(fbAccountId), fbPassword);
                        if (!logged) {
                            requireStop = true;
                        } else {
                            loginPage = null; // giải phóng bộ nhớ ram
                            RemoveCacheUtils.removeCache();
                        }
                    } catch (CheckpointException c) {
                        throw c;
                    } catch (Throwable t) {
                        log.error("ERROR!!! Login fail !!!, fbUsername: {}, fbPassword: {}" , fbUserName, fbPassword);
                        log.error("{}", t);
                    }

                    disabledCacheFirefox = checkDisabledCacheFirefox();

                    while (!requireStop && !forceRestartBrowser) {
                        try {
                            pushToListAccRunningThisNode();

                            javascriptExecutor = (JavascriptExecutor) WebDriverRunner.getWebDriver();
                            String fbGroupId = null;
                            try {
                                for (String fbGroupIdKey : listOfferScanPostPrivate.keySet()) {
                                    if (listOfferScanPostPrivate.get(fbGroupIdKey).contains(fbAccountId+"")) {
                                        fbGroupId = fbGroupIdKey;
                                        listOfferScanPostPrivate.remove(fbGroupIdKey);
                                        break;
                                    }
                                }
                            } catch (HazelcastClientNotActiveException | HazelcastException e) {
                                reloadParameterHazelcast();
                                for (String fbGroupIdKey : listOfferScanPostPrivate.keySet()) {
                                    if (listOfferScanPostPrivate.get(fbGroupIdKey).contains(fbAccountId+"")) {
                                        fbGroupId = fbGroupIdKey;
                                        break;
                                    }
                                }
                            }
                            try {
                                fbGroupId = offerScanPostQueuePriority.poll();
                            } catch (HazelcastClientNotActiveException | HazelcastException e) {
                                reloadParameterHazelcast();
                                fbGroupId = offerScanPostQueuePriority.poll();
                            } catch (Throwable t) {
                                Thread.sleep(1000);
                                continue;
                            }
                            if (Strings.isNullOrEmpty(fbGroupId)) {
                                try {
                                    fbGroupId = offerScanPostQueue.poll();
                                } catch (HazelcastClientNotActiveException | HazelcastException e) {
                                    reloadParameterHazelcast();
                                    fbGroupId = offerScanPostQueue.poll();
                                } catch (Throwable t) {
                                    Thread.sleep(1000);
                                    continue;
                                }
                            }
                            if (!Strings.isNullOrEmpty(fbGroupId)) {
                                FbGroup fbGroup = fbGroupService.findOneByFbGroupId(fbGroupId);
                                if (fbGroup == null && fbGroup.getStatus()!= 1) {
                                    continue;
                                } else {
                                    put_To_HzList_fbGroupId_Scanning_Post(fbGroup.getFbGroupId());
                                }

                                try {
                                    /** Check account scan is active */
                                        FbAccountScan thisAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
                                        if (thisAccountScan.getStatus() == 0) {
                                            log.info("ThisAccountScan: " + fbAccountId + " not active !");
                                            requireStop = true;
                                            break;
                                        }

                                    /** Check group allow scan post */
                                        fbGroup = fbGroupService.findOneByFbGroupId(fbGroup.getFbGroupId());
                                        if (fbGroup == null || fbGroup.getStatus() != 1) {
                                            log.info("Skip group " + fbGroup.getFbGroupId());
                                            continue;
                                        }

                                    /** Scan new posts */
                                        scanNewPostsOneGroup(fbGroup);

                                } catch (CheckpointException |WebDriverException c) {
                                    throw c;
                                }catch (Throwable t) {
                                    log.error("{}", t);
                                } finally {
                                    remove_In_HzList_fbGroupId_Scanning_Post(fbGroup.getFbGroupId());
                                }
                            } else {
                                Thread.sleep(2000);
                            }
                        } catch (CheckpointException | WebDriverException c) {
                            throw c;
                        } catch (Throwable t) {
                            log.error("{}", t);
                        }

                        checkRestartBrowser();
//                        checkSwitchToNewWindow();
                        checkRemoveCache();
                    }
                } catch (CheckpointException | WebDriverException c) {
                    throw c;
                } catch (Throwable t) {
                    log.error("{}", t);
                } finally {
                }
            }
        } catch (CheckpointException c) {
            requireStop = true;
            fbAccountScanService.updateStatusCheckpoint(fbAccountId);
            log.info("Detect checkpoint, process scan post by fbAccountId = {} will stop", fbAccountId);
        } catch (Throwable e) {
            log.error("ERROR!!! Process scan posts by account " + fbAccountId + " - " + fbUserName + " had stopped!!!");
            log.error("{}", e);
        } finally {
            try {
                WebDriverRunner.getWebDriver().quit();
            } catch (Throwable t) {
                log.error("{}",t);
            }

            if (listLoggedByCookies.contains(fbAccountId+"")) {
                listLoggedByCookies.remove(fbAccountId+"");
            }
        }
    }

    public void scanNewPostsOneGroup(FbGroup fbGroup) throws CheckpointException {
        try {
            log.info("Call scanNewPostsOneGroup() fbGroupId = " + fbGroup.getFbGroupId());
            fbGroup.setLastTimeScanPosts(new Date());
            fbGroupService.update(fbGroup);

            listFindPostOfGroup = new ArrayList<>();
            countSuggestDuplicatePost = 0;
            amountPostExist = 0;
            page = 0;
            amountNewPost = 0;
            fbGroupIdCurrent = fbGroup.getFbGroupId();
            scanPostHistoryCurrent = new ScanPostHistory(fbGroupIdCurrent, fbGroup.getFbGroupName(), fbAccountId.toString(), new Date(), null,
                    0, 0, 0, 0, 0);
            scanPostHistoryService.create(scanPostHistoryCurrent);
            indexPostCurrent = 0;
            indexEnd = 0;
            allPostSize = 0;

            String groupId = fbGroup.getFbGroupId();
            try {
                log.info("go to group " + fbGroup.getFbGroupId());
//                String groupUrl = "https://m.facebook.com/groups/" + groupId + "/";
                String groupUrl = "https://m.facebook.com/" + groupId;
                openLink(groupUrl);
//                joinGroup();

                // For check limit scan continuous page not new post-> next group
                int amountPageNotFountNewPost = 0;

                // For check limit scan 10 continuous error -> stop thread scan of this account
                int amountContinuousError = 0;

                pageMax = sysParamService.getAsLong("_AMOUNT_PAGE_SCAN_POST_", 50l).intValue();

                while (!requireStop && page < pageMax) {
                    try {
                        /** Điểm danh acc đang running */
                            pushToListAccRunningThisNode();

                        /** Đánh dấu fbGroupId này đang quét, không cho vào queue chờ quét nữa */
                            put_To_HzList_fbGroupId_Scanning_Post(fbGroup.getFbGroupId());

                        orderNextRequestFb();

                        /** Scan new posts */
                            boolean isExistNewPost = scanNewPostOnePage();

                        /** Kiểm tra trong x bài post gần nhất có new post thì click "See More Posts", không thì next group */
                            if (isExistNewPost) {
                                amountPageNotFountNewPost = 0;
                            } else {
                                amountPageNotFountNewPost++;
//                                todo: xử lý sau, số lần không tìm thấy post mới
//                                if (amountPageNotFountNewPost > amountPageNotFountNewPostMax) {
//                                    break;
//                                }
                            }

                        /** scroll to end page for show more post */
                            try {
                                if (allPostContainerElement.size() == 0) {
//                                    orderNextRequestFb();
                                    javascriptExecutor.executeScript("window.scrollTo(0, document.body.scrollHeight)");
                                    log.debug("scroll for show more posts");
                                    logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_POST,
                                            getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"));
                                }
                                Thread.sleep(5000);

                            } catch (Throwable t) {
                                log.error("{}", t);
                            }

                            if (DetectCheckpointUtils.detectCheckpointLv1()) {
                                throw new CheckpointException();
                            }

                        amountContinuousError = 0;
                    } catch (CheckpointException | WebDriverException c) {
                        throw c;
                    } catch (Throwable t) {
                        amountContinuousError++;
                        log.error("{}", t);
                    }

                    /** Nếu lỗi nhiều lần, thì nhận định là bị checkpoint, dừng tiến trình quét */
                        if (amountContinuousError > 10) {
                            return;
                        }
                }
            } catch (CheckpointException c) {
                throw c;
            } catch (WebDriverException e) {
                log.error("ERROR scan group " + groupId);
                throw e;
            } catch (Throwable t) {
                log.error("ERROR scan group " + groupId);
                log.error("{}", t);
            } finally {
                rptSummaryPostDailyService.doSummaryPostsTodayForGroup(fbGroup.getFbGroupId());
                saveInfoScanPostHistory();
                log.info("listFindPostOfGroup.size() = " + listFindPostOfGroup.size());
                log.info("countSuggestDuplicatePost = " + countSuggestDuplicatePost);
                log.info("amountPostExist = " + amountPostExist);
            }
        } catch (CheckpointException | WebDriverException c) {
            throw c;
        } catch (Throwable t) {
            log.error("Error while scan one group " + fbGroup.getFbGroupId());
            log.error("{}", t);
        }
    }

    /**
     * return boolean isExistNewPost
     * */
    public boolean scanNewPostOnePage() {
        pushToListAccRunningThisNode();
        log.info("scanNewPostOnePage(), page = {}, fbGroupId = {}", page, fbGroupIdCurrent);
        page++;
        boolean existNewPost = false;
        Map<String, String> fbPostIdNewPostMap = new HashMap<>();

        log.debug("indexPostCurrent {}", indexPostCurrent);
        log.debug("allPostContainerElement.size {}", allPostContainerElement.size());
        indexEnd = allPostContainerElement.size()-1;
        if (indexPostCurrent == (allPostContainerElement.size()-1)) {
            log.error("new suggest post by scroll not found");
            return false;
        }

        Integer amountPostBeforeScan = allPostContainerElement.size();
        log.debug("amountPostBeforeScan {}", amountPostBeforeScan);
        for (int i=0; i<amountPostBeforeScan; i++) {
            try {
                detectCharSpecialInCurrentPost = false;
                detectCharSpecialList = new ArrayList<>();
                boolean detectErrorConvertTime = false;
                SelenideElement eachPostContainerElement = allPostContainerElement.get(i);
                Integer status = 0;

                /** click show more content of this post */
                    SelenideElement btnMoreElement = eachPostContainerElement.$x(".//span[@data-sigil= 'expose' and not(contains(@class, 'text_exposed'))]//span[@data-sigil= 'more']//a[contains(text(),'More') or contains(text(),'Khác')]");
                    if (btnMoreElement.exists()) {
                        if (i != amountPostBeforeScan-1) {
                            btnMoreElement.click();
                        } else { // post dưới cùng nếu click show details content thì thường kèm theo request show thêm post mới, cần order request trc khi thực hiện
//                            orderNextRequestFb();
                            btnMoreElement.click();
//                            Integer amountPostAfterScan = allPostContainerElement.size();
//                            if (amountPostAfterScan > amountPostBeforeScan) {
//                                allPostSize = amountPostAfterScan;
//                                log.debug("show more posts after click more content of end post");
//                                logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_POST,
//                                        getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"));
//                            }
                        }
                    }

                /** Scan fbPostId , fbGroupId, post link */
                    String fbGroupId = "", fbPostId = "", postLink = "";
                    SelenideElement actionContainerElement = null;
                    SelenideElement postTimeElement = eachPostContainerElement.$x(".//div[@data-sigil='m-feed-voice-subtitle']//a");
                    try {
                        if (postTimeElement.exists()) {
                            postLink = postTimeElement.attr("href");
                            log.debug("postLink: " + postLink);
                            patternForLinkPost = Pattern.compile("/groups/(.+)/permalink/([0-9]{1,})");
                            matcher = patternForLinkPost.matcher(postLink);
                            if (matcher.find()) {
                                fbGroupId = matcher.group(1);
                                //log.debug("fbGroupId: " + fbGroupId);
                                fbPostId = matcher.group(2);
                                log.debug("fbPostId: " + fbPostId);

                                if (listFindPostOfGroup.contains(fbPostId)) {
                                    countSuggestDuplicatePost++;
                                } else {
                                    listFindPostOfGroup.add(fbPostId);
                                }
                            }
                        }
                    } catch (Throwable t) {
                        boolean isError = true;
                        try {
                            String htmlCode = eachPostContainerElement.innerHtml();
                            if (htmlCode.contains("Suggested Groups")) {
                                log.debug("Suggested Groups");
                                isError = false;
                            }
                        } catch (Throwable t1) {
                        }
                        if (isError) {
                            log.error("ERROR Scan fbPostId , fbGroupId, post link");
                            log.error("{}", t);
                            log.debug(eachPostContainerElement.innerHtml());
                        }
                    }

                /** Scan amount cmt */
                    String amountCmt = "";
                    try {
                        SelenideElement amountCmtElement = eachPostContainerElement.$x(".//footer//div[@data-sigil='mufi-inline']//div[@data-sigil='reactions-bling-bar']//div[@class='_1fnt']//span");
                        if (amountCmtElement.exists()) {
                            amountCmt = amountCmtElement.getText();
                        }
                    } catch (WebDriverException e) {
                        throw e;
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                /** Check if fbPostId is exist => next element post */
                    if (!Strings.isNullOrEmpty(fbPostId)) {
                        FbGroupPost findFromDb = fbGroupPostService.findByFbPostId(Long.valueOf(fbPostId));
                        if (findFromDb != null) {
                            log.debug("find post from Db");
                            amountPostExist++;
                            /** check detect amount cmt of post changed => able scan cmt & offer queue priority & clear in queue not priority */
                                if (findFromDb.getStatus() == 1) {
                                    if (!Strings.isNullOrEmpty(findFromDb.getAmountCmt())) {
                                        if (!findFromDb.getAmountCmt().equals(amountCmt)) {
                                            log.debug("detect amount cmt of post changed");
                                            try {
                                                if (!offerScanCommentQueuePriority.contains(fbPostId)) {
                                                    offerScanCommentQueuePriority.offer(Long.valueOf(fbPostId));
                                                }
                                            } catch (HazelcastClientNotActiveException | HazelcastException e) {
                                                reloadParameterHazelcast();
                                                if (!offerScanCommentQueuePriority.contains(fbPostId)) {
                                                    offerScanCommentQueuePriority.offer(Long.valueOf(fbPostId));
                                                }
                                            }
                                            findFromDb.setAmountCmt(amountCmt);
                                        }
                                        try {
                                            if (offerScanCommentQueue.contains(fbPostId)) {
                                                offerScanCommentQueue.remove(Long.valueOf(fbPostId));
                                                findFromDb.setLastTimeScanCmt(new Date());
                                            }
                                        } catch (HazelcastClientNotActiveException | HazelcastException e) {
                                            reloadParameterHazelcast();
                                            if (offerScanCommentQueue.contains(fbPostId)) {
                                                offerScanCommentQueue.remove(Long.valueOf(fbPostId));
                                                findFromDb.setLastTimeScanCmt(new Date());
                                            }
                                        }
                                        fbGroupPostService.update(findFromDb);
                                    } else if (findFromDb.getAmountCmt() == null){
                                        findFromDb.setAmountCmt(amountCmt);
                                        fbGroupPostService.update(findFromDb);
                                    }
                                }

                            continue;
                        } else if (fbPostIdNewPostMap.get(fbPostId) != null) {
                            continue;
                        } else {
                            existNewPost = true;
                            amountNewPost++;
                            fbPostIdNewPostMap.put(fbPostId, fbPostId);
                        }
                    } else {
                        log.debug("fbPostId is null or empty");
                        continue;
                    }

                /** Scan author info of post */
                    String linkAuthor = "";
                    String fbAuthor = "";
                    String fbAuthorId = "";
                    SelenideElement headerElement = null;
                    try {
                        headerElement = eachPostContainerElement.$x(Constants.ElementsForScanPost.HEADER_ELEMENT);
                        SelenideElement authorContainerElement = headerElement.$x(Constants.ElementsForScanPost.AUTHOR_CONTAINER_ELEMENT);
                        SelenideElement authorLinkElement = authorContainerElement.$(By.tagName("a"), 0);
                        fbAuthor = authorLinkElement.text();
                        linkAuthor = authorLinkElement.attr("href");
//                        log.debug("linkAuthor: "+ linkAuthor);
                        matcher = patternForLinkAuthorCase1.matcher(linkAuthor);
                        if (matcher.find()) {
                            fbAuthorId = matcher.group(1);
                        } else {
                            matcher = patternForLinkAuthorCase2.matcher(linkAuthor);
                            if (matcher.find()) {
                                fbAuthorId = matcher.group(1);
                            }
                        }
//                        log.debug("fbAuthorId: " + fbAuthorId);
                    } catch (WebDriverException e) {
                        throw e;
                    } catch (Throwable t) {
                        log.error("ERROR scan author link");
                        log.error("{}", t);
                    }

                /** Scan post date */
                    Date postTime = null;
                    String titleDate = "";
                    try {
                        if (postTimeElement.exists()) {
                            titleDate = postTimeElement.text();
                            if (!Strings.isNullOrEmpty(titleDate)) {
                                postTime = DateTimeUtils.getDateFromTitle(titleDate, new Date());
                                if (postTime == null) {
                                    detectErrorConvertTime = true;
                                }
                            }
                        }
//                        log.debug("titleDate: " + titleDate);
//                        log.debug("postTime: "+ sdf.format(postTime));
                    } catch (WebDriverException e) {
                        throw e;
                    } catch (Throwable t) {
                        log.error("ERROR scan post time");
                        log.error("{}", t);
                    }

                /** Scan content of post */
                    String content = "";
                    String originalContent = "";
                    String contentDetectCharSpecial = "";
                    try {
                        String postContainerHtml = "<div>" + eachPostContainerElement.innerHtml() + "</div>";
                        Document document = Jsoup.parse(postContainerHtml);

                        List<Element> footers = document.getElementsByTag("footer");
                        if (footers.size() > 0) {
                            Element footer = footers.get(0);
                            footer.remove();
                        }
                        List<Element> headers = document.getElementsByTag("header");
                        if (headers.size() > 0) {
                            Element header = headers.get(0);
                            header.remove();
                        }
                        originalContent = document.text();
                        content = standardizeContent(originalContent);
                        content = removeFigureCharacters(content);
                        contentDetectCharSpecial = getContentCheck(content);

                        log.debug("content: " + content);
                        if (Strings.isNullOrEmpty(content)) {
                            log.debug("Content empty! ");
                            try {
                                log.debug(actionContainerElement.parent().innerHtml());
                            } catch (Throwable t) {}
                        }
                    } catch (WebDriverException e) {
                        throw e;
                    } catch (Throwable t) {
                        log.error("{}", t);
                        content = "HAVE ERROR";
                        log.debug("scan content have error");
                    }

                /** Scan link details content of post */
                    if (!Strings.isNullOrEmpty(postLink) && postLink.contains("&refid")) {
                        postLink = postLink.split("&refid")[0];
                    }

                /** Create new post and save to Db */
                    FbGroupPost newPost = createNewPost(fbGroupIdCurrent, fbPostId, postLink, fbAuthorId, fbAuthor, linkAuthor,
                            originalContent, content, contentDetectCharSpecial, postTime, titleDate, amountCmt, status);
                    fbGroupPostService.create(newPost);

                /** Notify telegram detect new error convert time */
                    if (detectErrorConvertTime && TelegramNotifierUtils.msgSentMap.get(titleDate) == null) {
                        TelegramNotifierUtils.msgSentMap.put(titleDate, sdf.format(new Date()));
                        TelegramNotifierUtils.Bot01.sendMessageText("Error convert time fbGroupPost, id: "+ newPost.getId() +", title time: "+ titleDate);
                    }

                /** Notify detect new character special */
                    if (detectCharSpecialInCurrentPost) {
                        for (CharacterSpecial cs : detectCharSpecialList) {
                            if (!appParamsScanPost.charsPendingList.contains(cs.getStrSpecial())) {
                                cs.setIdContent(newPost.getId());
                                characterSpecialService.create(cs);
                                appParamsScanPost.charsPendingList.add(cs.getStrSpecial());
                            }
                        }
                        TelegramNotifierUtils.Bot01.sendMessageText("Detect char special in id FbGroupPost: " + newPost.getId());
                    }

            } catch (WebDriverException e) {
                throw e;
            } catch (Throwable t) {
                log.error("{}", t);
            } finally {

            }
        }

        Integer amountPostAfterScan = allPostContainerElement.size();
        if (amountPostAfterScan > amountPostBeforeScan) {
            allPostSize = amountPostAfterScan;
            log.debug("show more posts after click more content of end post");
            logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_POST,
                    getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"));
        }

//        checkAndFeedAcc();

        /** remove all element cmt lv1 scanned */
            for (int i=0; i<amountPostBeforeScan; i++) {
                SelenideElement eachPostContainerElementScanned = allPostContainerElement.get(i);
                if (eachPostContainerElementScanned.exists()) {
                    removeElement(eachPostContainerElementScanned);
                }
            }

        return existNewPost;
    }

    void removeElement(SelenideElement element) {
        javascriptExecutor.executeScript("arguments[0].parentNode.removeChild(arguments[0])", element.toWebElement());
    }

    void checkAndFeedAcc() {
        try {
            if (new Date().after(timeFeedNext)) {
                List<SelenideElement> listLikeElement = $$x("//a[@role='button' and text()='Thích']");
                if (listLikeElement.size() > 0) {
                    Random random = new Random();
                    Integer numberAction = random.nextInt(4);
                    boolean actionCmtSuccess = false;
                    if (numberAction == 0) {
                        // action cmt
                        WebDriver driver = WebDriverRunner.getWebDriver();
                        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;

                        jsExecutor.executeScript("window.open('about:blank','_blank');");
                        List<String> tabs = new ArrayList<String>(driver.getWindowHandles());
                        driver.switchTo().window(tabs.get(1));
                        try {
                            FbGroupPost fbGroupPost = fbGroupPostService.getOneRecruitPostByFbGroupId(fbGroupIdCurrent);
                            if (fbGroupPost == null) {
                                fbGroupPost = fbGroupPostService.getOneRecruitPost();
                            }
                            if (fbGroupPost != null) {
                                open(fbGroupPost.getPostLink());
                                fbGroupPost = fbGroupPostService.getOneRecruitPostByFbGroupId(fbGroupIdCurrent);
                                if (fbGroupPost == null) {
                                    fbGroupPost = fbGroupPostService.getOneRecruitPost();
                                }
                                SelenideElement inputCmtElement = $x("//textarea[@id='composerInput']");
                                if (inputCmtElement.exists()) {
                                    inputCmtElement.setValue(fbGroupPost.getOriginalPostContent());
                                    Thread.sleep(5000);

                                    SelenideElement btnSubmitCmtElement = $x("//button[@name='submit']");
                                    if (btnSubmitCmtElement.exists()) {
                                        btnSubmitCmtElement.click();
                                    }
                                    actionCmtSuccess = true;
                                    log.info("cmt action success!");
                                } else {
                                    log.error("input cmt element not exist!");
                                    open("https://m.facebook.com/"+ fbGroupPost.getFbGroupId());
//                                    joinGroup();
                                }
                            }
                        } catch (Throwable t) {
                            log.error("{}", t);
                        } finally {
                            driver.close();
                            tabs = new ArrayList<String>(driver.getWindowHandles());
                            driver.switchTo().window(tabs.get(0));
                        }
                    }
                    if (!actionCmtSuccess){
                        // action like
                        Integer positionLike = random.nextInt(listLikeElement.size() - 1);
                        listLikeElement.get(positionLike).click();
                        log.info("action like success!");
                    }

                    Integer plusMinute = random.nextInt(10);
                    timeFeedNext = new DateTime().plusMinutes(20+plusMinute).toDate();
                    FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
                    fbAccountScan.setTimeFeedNext(timeFeedNext);
                    fbAccountScanService.update(fbAccountScan);
                }
            }
        } catch (Throwable t) {
            log.error("action like fail,  {}", t);
        }
    }

    void joinGroup() {
        try {
            SelenideElement btnJoinGroupElement = $x("//button[@use='special']");
            if (btnJoinGroupElement.exists()) {
                String url1 = WebDriverRunner.getWebDriver().getCurrentUrl();
                log.debug("url1 {}", url1);
                btnJoinGroupElement.click();
                Thread.sleep(10000);
                String url2 = WebDriverRunner.getWebDriver().getCurrentUrl();
                log.debug("url2 {}", url2);

                log.debug("url1.equals(url2) {}", url1.equals(url2));
                if (!url1.equals(url2)) {
                    List<SelenideElement> textareaElements = $$x("//textarea");
                    log.debug("textareaElements.size() {}", textareaElements.size());
                    for (SelenideElement eachTextareaElement : textareaElements) {
                        eachTextareaElement.setValue("ok");
                    }
                    Thread.sleep(5000);
                    SelenideElement btnSendElement = $x("//button[@use='primary']");
                    log.debug("btnSendElement.exists() {}", btnSendElement.exists());
                    if (btnSendElement.exists()) {
                        btnSendElement.click();
                        Thread.sleep(5000);
                        String url3 = WebDriverRunner.getWebDriver().getCurrentUrl();
                        if (!url3.equals(url1)) {
                            open(url1);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            log.error("{}", t);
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
                                log.debug("{} limit request {}/{}", fbAccountId, requestFbLimitCacheThisAcc.size(), limitRequestOneHour);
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
                log.debug("{} limit request {}/{}", fbAccountId, requestFbLimitCacheThisAcc.size(), limitRequestOneHour);
            }
        } catch (WebDriverException e) {
            throw e;
        } catch (Throwable t) {
            log.error("{}", t);
        }

        return false;
    }

    void clickMoreForShowContentPostDetails() {
        List<SelenideElement> allBtnMoreElement = $$x("//span[@data-sigil= 'expose' and not(contains(@class, 'text_exposed'))]//span[@data-sigil= 'more']//a[contains(text(),'More') or contains(text(),'Khác')]");
        for (SelenideElement eachBtn : allBtnMoreElement) {
            eachBtn.click();
            log.debug("click show content");
        }
    }

    String standardizeContent (String content) {
        for (CharacterSpecial cs : appParamsScanPost.characterSpecialList) {
            content = content.replaceAll(cs.getStrSpecial(), cs.getStrStandard());
        }
        return content;
    }

    String removeFigureCharacters(String content) {
        for (String fc : appParamsScanPost.figureCharacters) {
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

    String getContentCheck(String content) {
        String strViewIndex = "";
        int idxIgnore = -1;
        for (int i=0; i<content.length(); i++) {
            if (!appParamsScanPost.charactersInvalid.contains(content.substring(i, i+1))
                    && !appParamsScanPost.charsPendingList.contains(content.substring(i, i+1))
            ) {
                strViewIndex += "(\uD83D\uDC1E" + i + ")" + content.charAt(i);
                if (i==idxIgnore) {
                    continue;
                }
                String strSpecial = "";
                if (i<content.length()-1
                        && !appParamsScanPost.charactersInvalid.contains(content.substring(i+1, i+2))
                        && !appParamsScanPost.charsPendingList.contains(content.substring(i+1, i+2))
                ) {
                    idxIgnore = i+1;
                    strSpecial = content.substring(i, i+2);
                } else {
                    strSpecial = content.substring(i, i+1);
                }
                if (!appParamsScanPost.charsPendingList.contains(strSpecial)
                        && !appParamsScanPost.charsPendingList.contains(strSpecial)
                ) {
                    detectCharSpecialInCurrentPost = true;
                    CharacterSpecial newSpecial = new CharacterSpecial();
                    newSpecial.setStrSpecial(strSpecial);
                    newSpecial.setStrStandard("");
                    newSpecial.setCreatedAt(new Date());
                    newSpecial.setUpdatedAt(new Date());
                    newSpecial.setPriority(0);
                    newSpecial.setStatus(5);
                    newSpecial.setType(CharacterSpecial.Type.FIGURE);
                    newSpecial.setFoundFrom(CharacterSpecial.FoundFrom.POST);
                    detectCharSpecialList.add(newSpecial);
                }
            } else {
                strViewIndex += content.charAt(i);
            }
        }
        return strViewIndex;
    }

    private void checkRestartBrowser() {
//        if (!disabledCacheFirefox) {
            try {
                int minuteCfgToMiniSecond = 120 * 60 * 1000;
                if (listLoggedByCookies.contains(fbAccountId+"")) {
                    minuteCfgToMiniSecond = 25 * 60 * 1000;
                }
//                int minuteCfgToMiniSecond = minuteCfgForForceRestartBrowser * 60 * 1000;
                if ((System.currentTimeMillis() - lastTimeStartedBrowser) > minuteCfgToMiniSecond) {
                    lastTimeStartedBrowser = System.currentTimeMillis();
                    forceRestartBrowser = true;
                }
            } catch (Throwable t) {
                log.error("{}", t);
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

    private void checkRemoveCache() {
        if (!disabledCacheFirefox && (System.currentTimeMillis() - lastTimeMillisRemoveCache) > 60000 && !Strings.isNullOrEmpty(urlPage)) {
            lastTimeMillisRemoveCache = System.currentTimeMillis();
            RemoveCacheUtils.removeCache();
            open(urlPage);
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
                log.error("//button[@id='warningButton'] not exist");
                return false;
            }
            btnWaringElement.click();

            SelenideElement aboutCfgSearchElement = Selenide.$x("//input[@id='about-config-search']");
            if (!aboutCfgSearchElement.exists()) {
                log.error("//input[@id='about-config-search'] not exist");
                return false;
            }
            aboutCfgSearchElement.setValue("browser.cache.disk.enable");
            Thread.sleep(3000);

            if (getValueEnableCacheFirefox() == true) {
                return false;
            } else {
                return true;
            }
        } catch (WebDriverException e) {
            throw e;
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return false;
    }

    private void sleep(Integer miniSecond) {
        try {
            Thread.sleep(miniSecond);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void saveInfoScanPostHistory() {
        scanPostHistoryCurrent.setFinishedScanDate(new Date());
        scanPostHistoryCurrent.setAmountPageScanned(page);
        scanPostHistoryCurrent.setAmountPostFound(listFindPostOfGroup.size());
        scanPostHistoryCurrent.setAmountPostSuggestDuplicate(countSuggestDuplicatePost);
        scanPostHistoryCurrent.setAmountNewPost(amountNewPost);
        scanPostHistoryCurrent.setStatus(1);

        scanPostHistoryService.update(scanPostHistoryCurrent);
    }

    private void sleepScan() {
        while((new Date()).before(timeNextCycle) && !requireStop && !forceScan) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void setTimeNextCycle() {
        Random rand = new Random();
        int rand_int1 = rand.nextInt(5);
        int minPlusMinute = 240;
        Integer minuteSleepScan = (sysParamService.getAsLong("_MINUTE_SLEEP_SCAN_", 120l)).intValue();
        timeNextCycle = (new DateTime().plusMinutes(minuteSleepScan + rand_int1)).toDate();
        log.info("Next cycle fetch group posts by account "+ fbAccountId + " - " + fbUserName +" start by time: " + sdf.format(timeNextCycle) + " + 0->29s");
    }

    private void sleepForDevTest() {
        forceScan = false;
        while (!forceScan) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private FbGroupPost createNewPost(String fbGroupId, String fbPostId, String postLink, String fbAuthorId, String fbAuthor, String fbAuthorUrl, String originalContent,
                                      String content, String contentDetectCharSpecial, Date postTime, String pageUrl, String amountCmt, Integer status)
    {
        FbGroupPost newPost = new FbGroupPost();
        newPost.setFbGroupId(fbGroupId);
        newPost.setFbPostId(Long.valueOf(fbPostId));
        newPost.setPostLink(postLink);
        newPost.setPostAuthor(fbAuthor);
        newPost.setPostAuthorId(fbAuthorId);
        newPost.setPostAuthorUrl(fbAuthorUrl);
        newPost.setOriginalPostContent(originalContent);
        newPost.setPostContent(content);
        newPost.setContentCheck(contentDetectCharSpecial);
        newPost.setCreatedDate(new Date());
        newPost.setFbAccountScanId(fbAccountId);
        newPost.setFbPostCreatedDate(postTime);
        newPost.setStatusScanCmt(0);
        newPost.setPageUrl(pageUrl);
        newPost.setAmountCmt(amountCmt);
        newPost.setStatus(status);
        newPost.setStatusFilterRecruiterCandidate(0);
        return newPost;
    }

    @SneakyThrows
    void orderNextRequestFb() {
        log.debug("orderNextRequestFb");
        groupCfgScanForThisAcc = (String) mapAcc_GroupCfgScan.get(String.valueOf(fbAccountId));
        configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
        while (!tryOfferRequestFbThisAccount(configScan.getInt("limit_request_one_hour"),
                                             configScan.getLong("min_seconds_between_requests"),
                                             configScan.getLong("millis_interval_sleeps_to_next_request"))
        ) {
            Thread.sleep(10000);
            groupCfgScanForThisAcc = (String) mapAcc_GroupCfgScan.get(String.valueOf(fbAccountId));
            configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
        }
    }

    @SneakyThrows
    void openLink(String link) throws CheckpointException {
        orderNextRequestFb();
        Selenide.open(link);
        logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_POST,
                getCurrentCacheSizeThisAcc(), configScan.getInt("limit_request_one_hour"));

        if (DetectCheckpointUtils.detectCheckpointLv1()) {
            throw new CheckpointException();
        }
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

    void put_To_HzList_fbGroupId_Scanning_Post(String fbGroupId) {
        try {
            listFbGroupIdScanningPost.put(fbGroupId, nodeId+"|"+fbAccountId+"|"+System.currentTimeMillis(), 1, TimeUnit.MINUTES);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadParameterHazelcast();
            listFbGroupIdScanningPost.put(fbGroupId, nodeId+"|"+fbAccountId+"|"+System.currentTimeMillis(), 1, TimeUnit.MINUTES);
        }
    }

    void remove_In_HzList_fbGroupId_Scanning_Post(String fbGroupId) {
        try {
            listFbGroupIdScanningPost.remove(fbGroupId);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadParameterHazelcast();
            listFbGroupIdScanningPost.remove(fbGroupId);
        }
    }

    void pushToListAccRunningThisNode() {
        try {
            listAccRunningThisNode.put(fbAccountId+"", fbAccountId+"", 1, TimeUnit.MINUTES);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadParameterHazelcast();
            listAccRunningThisNode.put(fbAccountId+"", fbAccountId+"", 1, TimeUnit.MINUTES);
        } catch (Throwable t) {
            log.error("{}", t);
        }
    }
}