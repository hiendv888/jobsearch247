//package vn.yotel.jobsearch247.scan_posts.thread;
//
//import com.codeborne.selenide.Selenide;
//import com.codeborne.selenide.SelenideElement;
//import com.codeborne.selenide.WebDriverRunner;
//import com.google.common.base.Strings;
//import com.hazelcast.client.HazelcastClientNotActiveException;
//import com.hazelcast.core.HazelcastException;
//import lombok.SneakyThrows;
//import lombok.extern.slf4j.Slf4j;
//import org.joda.time.DateTime;
//import org.json.JSONObject;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.jsoup.nodes.Element;
//import org.openqa.selenium.By;
//import org.openqa.selenium.JavascriptExecutor;
//import vn.yotel.admin.service.SysParamService;
//import vn.yotel.commons.context.AppContext;
//import vn.yotel.commons.exception.AppException;
//import vn.yotel.commons.util.LogApmUtil;
//import vn.yotel.jobsearch247.core.Constants;
//import vn.yotel.jobsearch247.core.jpa.*;
//import vn.yotel.jobsearch247.core.model.exceptions.CheckpointException;
//import vn.yotel.jobsearch247.core.model.pages.LoginPage;
//import vn.yotel.jobsearch247.core.service.*;
//import vn.yotel.jobsearch247.core.util.*;
//import vn.yotel.thread.ManageableThread;
//
//import java.text.SimpleDateFormat;
//import java.util.*;
//import java.util.concurrent.ConcurrentLinkedQueue;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//import static com.codeborne.selenide.Selenide.$$x;
//import static com.codeborne.selenide.Selenide.open;
//
///** Mission:
// * - Scan post of group
// * - Call save history scan posts
// * - Call summary today posts for a group
// **/
//
//@Slf4j
//public class ProcessScanPostsByFbAccountScanOld extends ManageableThread {
//
//    /** Queue */
//        Map<String /* fbAccountScanId */, Queue<String /* fbGroupId */>> mapQueueScanPost; // From ScanPostManagerService offer to this
//        Queue<String /* fbGroupId */> scanPostByThisAccountQueue;
//        Queue<String /* fbGroupId */> offerScanPostQueue;
//        Queue<String /* fbGroupId */> offerScanPostQueuePriority;
//        Queue<String /* fbPostId */> scanDetailsContentPostQueue; // This offer to ProcessScanContentForPost
//        Queue<String /* fbPostId */> offerFilterRecruiterAndCandidateQueue; // This offer to ProcessFilterRecruiterAndCandidate
//        Queue<String> scanAuthorIdForPostQueue;
//
//    Map<String /* fbPostId */, String /* nodeId|fbAccId|timeMillis */> listFbGroupIdScanningPost;
//    Map<String , String> mapStrSpecial_strStandard;
//
//    /** Service */
//        FbGroupPostService fbGroupPostService;
//        FbGroupService fbGroupService;
//        FbAccountScanService fbAccountScanService;
//        ScanPostHistoryService scanPostHistoryService;
//        RptSummaryPostDailyService rptSummaryPostDailyService;
//        SysParamService sysParamService;
//        FbRecruiterService fbRecruiterService;
//        FbCandidateService fbCandidateService;
//        LogRequestFacebookService logRequestFacebookService;
//
//    /** info */
//        String nodeId;
//        Long fbAccountId = 0l;
//        String fbUserName = "", fbPassword = "";
//        String groupCfgScanForThisAcc = "0";
//        List<FbGroup> fbGroupList;
//        Date timeNextCycle = new Date();
//        String urlPage = "";
//        Integer indexPostCurrent = 0;
//        Integer indexEnd = 0;
//        Integer allPostSize = 0;
//
//    /** sp */
//        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
//        Pattern patternForLinkPost = Pattern.compile("/groups/(.+)\\?view=permalink&id=([0-9]{1,})&");
//        Pattern patternForLinkAuthorCase1 = Pattern.compile("/profile.php\\?id=(.+)&refid");
//        Pattern patternForLinkAuthorCase2 = Pattern.compile("Acontent_owner_id_new.([0-9]{1,})%3");
//        Matcher matcher = null;
//        LoginPage loginPage;
//        JavascriptExecutor javascriptExecutor = null;
//
//
//    /** For remove cache browser */
//        long lastTimeMillisRemoveCache = System.currentTimeMillis();
//
//    /** Config */
//        int pageMax = 70, // giới hạn số page tối đa được quét bởi 1 group
//            amountPageNotFountNewPostMax = 12; // giới hạn số lượng liên tiếp page không có new post được quét
//        JSONObject configScan;
//        Map<String, Object> mapGroup_ConfigScan;
//        Map<String, Object> mapAcc_GroupCfgScan;
//
//    /** For check restart browser */
//        boolean forceRestartBrowser = false;
//        long lastTimeStartedBrowser = System.currentTimeMillis();
//        int minuteCfgForForceRestartBrowser = 120;
//
//    /** For save history scan post */
//        List<String> listFindPostOfGroup = new ArrayList<>();
//        int page = 0, amountNewPost = 0;
//        int countSuggestDuplicatePost = 0, amountPostExist = 0;
//        ScanPostHistory scanPostHistoryCurrent = null;
//        String fbGroupIdCurrent = "";
//
//    /** For dev */
//        private static boolean isDev = true;
//        public static boolean forceScan = false;
//
//    @SuppressWarnings("unchecked")
//    @Override
//    protected void loadParameters() throws AppException {
//        super.loadParameters();
//        loadParams();
//    }
//
//    public void loadParams() {
//        fbAccountId = params.getLong("fbAccountId");
//
//        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");
//        fbGroupService = (FbGroupService) AppContext.getBean("fbGroupService");
//        fbAccountScanService = (FbAccountScanService) AppContext.getBean("fbAccountScanService");
//        scanPostHistoryService = (ScanPostHistoryService) AppContext.getBean("scanPostHistoryService");
//        rptSummaryPostDailyService = (RptSummaryPostDailyService) AppContext.getBean("rptSummaryPostDailyService");
//        sysParamService = (SysParamService) AppContext.getBean("sysParamService");
//        fbRecruiterService = (FbRecruiterService) AppContext.getBean("fbRecruiterService");
//        fbCandidateService = (FbCandidateService) AppContext.getBean("fbCandidateService");
//        logRequestFacebookService = (LogRequestFacebookService) AppContext.getBean("logRequestFacebookService");
//
//        nodeId = (String) AppContext.getBean("nodeId");
//        mapGroup_ConfigScan = (Map<String, Object>) AppContext.getBean("mapGroup_ConfigScan");
//        mapAcc_GroupCfgScan = (Map<String, Object>) AppContext.getBean("mapAcc_GroupCfgScan");
//
//        scanDetailsContentPostQueue = (Queue<String>) AppContext.getBean("scanDetailsContentPostQueue");
//        scanAuthorIdForPostQueue = (Queue<String>) AppContext.getBean("scanAuthorIdForPostQueue");
//        offerFilterRecruiterAndCandidateQueue = (Queue<String>) AppContext.getBean("offerFilterRecruiterAndCandidateQueue");
//        mapQueueScanPost = (Map<String /* fbAccountScanId */, Queue<String /* fbGroupId */>>) AppContext.getBean("mapQueueScanPost");
//
//        mapStrSpecial_strStandard = (Map<String , String>) AppContext.getBean("mapStrSpecial_strStandard");
//
//        offerScanPostQueue = HazelcastUtil.getQueue("offerScanPostQueue");
//        offerScanPostQueuePriority = HazelcastUtil.getQueue("offerScanPostQueuePriority");
//        listFbGroupIdScanningPost = HazelcastUtil.getMap("listFbGroupIdScanningPost");
//
//        scanPostByThisAccountQueue = (Queue<String>) mapQueueScanPost.get(String.valueOf(fbAccountId));
//        if (scanPostByThisAccountQueue == null) {
//            scanPostByThisAccountQueue = new ConcurrentLinkedQueue<>();
//            mapQueueScanPost.put(String.valueOf(fbAccountId), scanPostByThisAccountQueue);
//        }
//
//        loginPage = new LoginPage();
//        FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
//        fbUserName = fbAccountScan.getFbUserName();
//        fbPassword = fbAccountScan.getFbPassword();
//        groupCfgScanForThisAcc = fbAccountScan.getGroup();
//        mapAcc_GroupCfgScan.put(String.valueOf(fbAccountId), groupCfgScanForThisAcc);
//        configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
//    }
//
//
//    @Override
//    protected boolean processSession() throws AppException {
//        scanPosts();
//        WebDriverRunner.getWebDriver().quit();
//        return true;
//    }
//
//    private void scanPosts() {
//        try {
//            javascriptExecutor = (JavascriptExecutor) WebDriverRunner.getWebDriver();
//            while (!requireStop) {
//                try {
//                    forceRestartBrowser = false;
//                    lastTimeStartedBrowser = System.currentTimeMillis();
//
//                    try {
//                        boolean logged = loginPage.doLogIn(String.valueOf(fbAccountId), fbPassword);
//                        if (!logged) {
//                            requireStop = true;
//                        }
//                    } catch (CheckpointException c) {
//                        throw c;
//                    } catch (Throwable t) {
//                        log.error("ERROR!!! Login fail !!!, fbUsername: {}, fbPassword: {}" , fbUserName, fbPassword);
//                        log.error("{}", t.getStackTrace());
//                    }
//
//                    while (!requireStop && !forceRestartBrowser) {
//                        try {
//                            String fbGroupId = null;
//                            try {
//                                fbGroupId = offerScanPostQueuePriority.poll();
//                            } catch (HazelcastClientNotActiveException | HazelcastException e) {
//                                offerScanPostQueuePriority = HazelcastUtil.getQueue("offerScanPostQueuePriority");
//                                fbGroupId = offerScanPostQueuePriority.poll();
//                            }
//                            if (Strings.isNullOrEmpty(fbGroupId)) {
//                                try {
//                                    fbGroupId = offerScanPostQueue.poll();
//                                } catch (HazelcastClientNotActiveException | HazelcastException e) {
//                                    offerScanPostQueue = HazelcastUtil.getQueue("offerScanPostQueue");
//                                    fbGroupId = offerScanPostQueue.poll();
//                                }
//                            }
//                            if (!Strings.isNullOrEmpty(fbGroupId)) {
//                                FbGroup fbGroup = fbGroupService.findOneByFbGroupId(fbGroupId);
//                                if (fbGroup == null && fbGroup.getStatus()!= 1) {
//                                    continue;
//                                } else {
//                                    put_To_HzList_fbGroupId_Scanning_Post(fbGroup.getFbGroupId());
//                                }
//
//                                try {
//                                    /** Check account scan is active */
//                                        FbAccountScan thisAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
//                                        if (thisAccountScan.getStatus() == 0) {
//                                            log.info("ThisAccountScan: " + fbAccountId + " not active !");
//                                            requireStop = true;
//                                            break;
//                                        }
//
//                                    /** Check group allow scan post */
//                                        fbGroup = fbGroupService.findOneByFbGroupId(fbGroup.getFbGroupId());
//                                        if (fbGroup == null || fbGroup.getStatus() != 1) {
//                                            log.info("Skip group " + fbGroup.getFbGroupId());
//                                            continue;
//                                        }
//
//                                    /** Scan new posts */
//                                        scanNewPostsOneGroup(fbGroup);
//
//                                } catch (CheckpointException c) {
//                                    throw c;
//                                }catch (Throwable t) {
//                                    log.error("{}", t);
//                                } finally {
//                                    remove_In_HzList_fbGroupId_Scanning_Post(fbGroup.getFbGroupId());
//                                }
//                            } else {
//                                Thread.sleep(2000);
//                            }
//                        } catch (CheckpointException c) {
//                            throw c;
//                        } catch (Throwable t) {
//                            log.error("{}", t);
//                        }
//
//                        checkRestartBrowser();
//                        checkRemoveCache();
//                    }
//                } catch (CheckpointException c) {
//                    throw c;
//                } catch (Throwable t) {
//                    log.error("{}", t);
//                } finally {
//                    System.out.println("Call WebDriverRunner.getWebDriver().quit()");
//                    WebDriverRunner.getWebDriver().quit();
//                }
//            }
//        } catch (CheckpointException c) {
//            requireStop = true;
//            fbAccountScanService.updateStatusCheckpoint(fbAccountId);
//            log.info("Detect checkpoint, process scan post by fbAccountId = {} will stop", fbAccountId);
//        } catch (Throwable e) {
//            log.error("ERROR!!! Process scan posts by account " + fbAccountId + " - " + fbUserName + " had stopped!!!");
//            log.error("{}", e);
////            sleepScan();
//        }
//    }
//
//    public void setupParamForBeginScanPostOfGroup() {
//
//    }
//
//
//    public void scanNewPostsOneGroup(FbGroup fbGroup) throws CheckpointException {
//        try {
//            log.info("Call scanNewPostsOneGroup() fbGroupId = " + fbGroup.getFbGroupId());
//            fbGroup.setLastTimeScanPosts(new Date());
//            fbGroupService.update(fbGroup);
//
//            listFindPostOfGroup = new ArrayList<>();
//            countSuggestDuplicatePost = 0;
//            amountPostExist = 0;
//            page = 0;
//            amountNewPost = 0;
//            fbGroupIdCurrent = fbGroup.getFbGroupId();
//            scanPostHistoryCurrent = new ScanPostHistory(fbGroupIdCurrent, fbGroup.getFbGroupName(), fbAccountId.toString(), new Date(), null,
//                    0, 0, 0, 0, 0);
//            scanPostHistoryService.create(scanPostHistoryCurrent);
//            indexPostCurrent = 0;
//            indexEnd = 0;
//            allPostSize = 0;
//
//            String groupId = fbGroup.getFbGroupId();
//            try {
//                log.info("go to group " + fbGroup.getFbGroupId());
//                String groupUrl = "https://m.facebook.com/groups/" + groupId + "/";
////                String groupUrl = "file:///home/hoatran/Downloads/scan_post/TUY%E1%BB%82N%20D%E1%BB%A4NG%20T%C3%8CM%20VI%E1%BB%86C%20L%C3%80M%20T%E1%BA%A0I%20H%C3%80%20N%E1%BB%98I.html";
//
//                openLink(groupUrl);
//
//                // For check limit scan continuous page not new post-> next group
//                int amountPageNotFountNewPost = 0;
//
//                // For check limit scan 10 continuous error -> stop thread scan of this account
//                int amountContinuousError = 0;
//
//                while (!requireStop && page < pageMax) {
//                    try {
//                        /** click more content */
////                            clickMoreForShowContentPostDetails();
//
//                        /** Scan new posts */
//                            boolean isExistNewPost = scanNewPostOnePage();
//
//                        /** Kiểm tra trong x bài post gần nhất có new post thì click "See More Posts", không thì next group */
//                            if (isExistNewPost) {
//                                amountPageNotFountNewPost = 0;
//                            } else {
//                                amountPageNotFountNewPost++;
//                                if (amountPageNotFountNewPost > amountPageNotFountNewPostMax) {
//                                    break;
//                                }
//                            }
//
//                        /** click "See More Posts" to new page */
////                            try {
////                                SelenideElement m_group_stories_container = $x("//div[@id='m_group_stories_container']");
//////                                SelenideElement btnSeeMorePosts = $$x(Constants.ElementsForScanPost.SEE_MORE_POSTS_ELEMENT).get(0);
////                                SelenideElement btnSeeMorePosts = m_group_stories_container.$x(".//a[contains(@href,'/groups/') and contains(@href,'?bacr=')]");
////                                if (btnSeeMorePosts.exists()) {
////                                    if (!btnSeeMorePosts.text().contains("Xem thêm bài viết")
////                                            && !btnSeeMorePosts.text().contains("See More Posts")
////                                    ) {
////                                        log.debug("btnSeeMorePosts not constains 'Xem thêm bài viết' , 'See More Posts' ");
////                                        System.out.println("btnSeeMorePosts not constains 'Xem thêm bài viết' , 'See More Posts' ");
////                                        TelegramNotifierUtils.Bot01.sendMessageText("btnSeeMorePosts exists but not contains 'Xem thêm bài viết' , 'See More Posts'");
////                                    } else {
////                                        log.debug("btnSeeMorePosts.text() {}", btnSeeMorePosts.text());
////                                    }
////                                } else {
////                                    log.debug("btnSeeMorePosts case 1 not exist");
////                                    SelenideElement spanSeeMorePosts = $x(Constants.ElementsForScanPost.SEE_MORE_POSTS_ELEMENT);
////                                    if (spanSeeMorePosts.exists()) {
////                                        btnSeeMorePosts = spanSeeMorePosts.parent();
////                                        log.debug("btnSeeMorePosts: found btn {}", btnSeeMorePosts.text());
////                                        System.out.println("btnSeeMorePosts: found btn " + btnSeeMorePosts.text());
////                                    } else {
////                                        log.debug("btnSeeMorePosts: not found btn");
////                                        System.out.println("btnSeeMorePosts: not found btn");
////                                    }
////                                }
////                                urlPage = btnSeeMorePosts.attr("href");
////                                String nextPagePostsUrl = btnSeeMorePosts.attr("href");
////                                log.debug("nextPagePostsUrl {}", nextPagePostsUrl);
////
////                                /** Scan content post details */
////                                    scanContentPostDetails();
////
////                                openLink(nextPagePostsUrl);
//////                                btnSeeMorePosts.click();
////                            } catch (CheckpointException c) {
////                                throw c;
////                            } catch (Throwable t) {
////                                log.error("{}", t);
////                                Thread.sleep(60000);
////                                openLink(groupUrl);
////                            }
//
//                        /** scroll to end page for show more post */
//                            try {
//                                if (indexPostCurrent != 0 && (indexEnd+1 < allPostSize)) {
////                                    indexEnd = allPostSize-1;
//                                } else {
//                                    Thread.sleep(10000);
//                                    orderNextRequestFb();
//                                    javascriptExecutor.executeScript("window.scrollTo(0, document.body.scrollHeight)");
//                                    log.debug("scroll for show more posts");
//                                    logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_POST,
//                                            HazelcastUtil.getCurrentCacheSizeByAcc(fbAccountId.toString()), configScan.getInt("limit_request_one_hour"));
//                                }
//
//                            } catch (Throwable t) {
//                                log.error("{}", t);
//                            }
//
//                            if (DetectCheckpointUtils.detectCheckpointLv1()) {
//                                throw new CheckpointException();
//                            }
//
//                        amountContinuousError = 0;
//                    } catch (CheckpointException c) {
//                        throw c;
//                    } catch (Throwable t) {
//                        amountContinuousError++;
//                        log.error("{}", t);
//                    }
//
//                    /** Nếu lỗi nhiều lần, thì nhận định là bị checkpoint, dừng tiến trình quét */
//                        if (amountContinuousError > 10) {
//                            return;
//                        }
//                }
//            } catch (CheckpointException c) {
//                throw c;
//            } catch (Exception e) {
//                log.error("ERROR scan group " + groupId);
//                log.error("{}", e);
//                LogApmUtil.sendLogToApmServer(e);
//            }
//
//            rptSummaryPostDailyService.doSummaryPostsTodayForGroup(fbGroup.getFbGroupId());
//            saveInfoScanPostHistory();
//            log.info("listFindPostOfGroup.size() = " + listFindPostOfGroup.size());
//            log.info("countSuggestDuplicatePost = " + countSuggestDuplicatePost);
//            log.info("amountPostExist = " + amountPostExist);
//        } catch (CheckpointException c) {
//            throw c;
//        } catch (Throwable t) {
//            log.error("Error while scan one group " + fbGroup.getFbGroupId());
//            log.error("{}", t);
//        }
//    }
//
//    /**
//     * return isExistNewPost
//     * */
//    public boolean scanNewPostOnePage() {
//        log.info("scanNewPostOnePage(), page = {}, fbGroupId = {}", page, fbGroupIdCurrent);
//        page++;
//        boolean existNewPost = false;
//        List<FbGroupPost> listNewPost = new ArrayList<>();
//        Map<String, String> fbPostIdNewPostMap = new HashMap<>();
//        List<String> listOfferToQueueScanContent = new ArrayList<>();
////        List<String> listOfferToQueueFilterRecruiterAndCandidate = new ArrayList<>();
//
//        List<SelenideElement> allPostContainerElement = $$x(Constants.ElementsForScanPost.CONTAINER_POST_ELEMENTS);
//        log.debug("indexPostCurrent {}", indexPostCurrent);
//        log.debug("allPostContainerElement.size {}", allPostContainerElement.size());
//        indexEnd = allPostContainerElement.size()-1;
//        if (indexPostCurrent == (allPostContainerElement.size()-1)) {
//            log.error("new suggest post by scroll not found");
//            return false;
//        }
//
//        for (int i=indexPostCurrent+1; i<=indexEnd; i++) {
//            try {
//                indexPostCurrent = i;
//                SelenideElement eachPostContainerElement = allPostContainerElement.get(i);
//                Integer status = 0;
//
//                SelenideElement btnMoreElement = eachPostContainerElement.$x(".//span[@data-sigil= 'expose' and not(contains(@class, 'text_exposed'))]//span[@data-sigil= 'more']//a[contains(text(),'More') or contains(text(),'Khác')]");
//                if (btnMoreElement.exists()) {
//                    if (i!=indexEnd) {
//                        btnMoreElement.click();
//                    } else {
//                        Thread.sleep(10000);
//                        orderNextRequestFb();
//                        btnMoreElement.click();
//                        if (allPostContainerElement.size() > indexEnd+1) {
//                            allPostSize = allPostContainerElement.size();
//                            log.debug("scroll for show more posts by click more");
//                            logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_POST,
//                                    HazelcastUtil.getCurrentCacheSizeByAcc(fbAccountId.toString()), configScan.getInt("limit_request_one_hour"));
//                        }
//                    }
//                }
//                /** Check is element contains a post */
////                    if (!eachPostContainerElement.parent().getTagName().equals("section")) {
////                        continue;
////                    }
//
//                /** Scan fbPostId , fbGroupId, post link */
//                    String fbGroupId = "", fbPostId = "", postLink = "";
//                    SelenideElement actionContainerElement = null;
//                    try {
//                        actionContainerElement = eachPostContainerElement.$(By.xpath(Constants.ElementsForScanPost.ACTION_CONTAINER_ELEMENT));
//                        SelenideElement fullStoryElement = actionContainerElement.$x(Constants.ElementsForScanPost.FULL_STORY_ELEMENT);
//                        if (fullStoryElement.exists()) {
//                            postLink = fullStoryElement.attr("href");
////                            log.debug("postLink: " + postLink);
//                            matcher = patternForLinkPost.matcher(postLink);
//                            if (matcher.find()) {
//                                fbGroupId = matcher.group(1);
//                                //log.debug("fbGroupId: " + fbGroupId);
//                                fbPostId = matcher.group(2);
////                                log.debug("fbPostId: " + fbPostId);
//
//                                if (listFindPostOfGroup.contains(fbPostId)) {
//                                    countSuggestDuplicatePost++;
//                                } else {
//                                    listFindPostOfGroup.add(fbPostId);
//                                }
//                            }
//                        }
//                    } catch (Throwable t) {
//                        boolean isError = true;
//                        String htmlCode = eachPostContainerElement.innerHtml();
//                        if (htmlCode.contains("Suggested Groups")) {
//                            log.debug("Suggested Groups");
//                            isError = false;
//                        }
//                        if (isError) {
//                            log.error("ERROR Scan fbPostId , fbGroupId, post link");
//                            log.error("{}", t);
//                            log.debug(eachPostContainerElement.innerHtml());
//
//                            //sleepTest();
//                        }
//                    }
//
//                /** Check if fbPostId is exist => next element post */
//                    if (!Strings.isNullOrEmpty(fbPostId)) {
//                        FbGroupPost findFromDb = fbGroupPostService.findByFbPostId(Long.valueOf(fbPostId));
//                        if (findFromDb != null) {
//                            amountPostExist++;
//                            continue;
//                        } else if (fbPostIdNewPostMap.get(fbPostId) != null) {
//                            //amountPostExist++;
//                            continue;
//                        } else {
//                            existNewPost = true;
//                            amountNewPost++;
//                            fbPostIdNewPostMap.put(fbPostId, fbPostId);
//                        }
//                    } else {
//                        continue;
//                    }
//
//                /** Scan link author */
//                    String linkAuthor = "";
//                    String fbAuthor = "";
//                    String fbAuthorId = "";
//                    SelenideElement headerElement = null;
//                    try {
//                        headerElement = eachPostContainerElement.$x(Constants.ElementsForScanPost.HEADER_ELEMENT);
//                        SelenideElement authorContainerElement = headerElement.$x(Constants.ElementsForScanPost.AUTHOR_CONTAINER_ELEMENT);
//                        SelenideElement authorLinkElement = authorContainerElement.$(By.tagName("a"), 0);
//                        fbAuthor = authorLinkElement.text();
//                        linkAuthor = authorLinkElement.attr("href");
////                        log.debug("linkAuthor: "+ linkAuthor);
//                        matcher = patternForLinkAuthorCase1.matcher(linkAuthor);
//                        if (matcher.find()) {
//                            fbAuthorId = matcher.group(1);
//                        } else {
//                            matcher = patternForLinkAuthorCase2.matcher(linkAuthor);
//                            if (matcher.find()) {
//                                fbAuthorId = matcher.group(1);
//                            }
//                        }
////                        log.debug("fbAuthorId: " + fbAuthorId);
//                    } catch (Throwable t) {
//                        log.error("ERROR scan author link");
//                        log.error("{}", t);
//    //                    forceRetry = false;
//    //                    sleepTest();
//                    }
//
//                /** Scan post date */
//                    Date postTime = null;
//                    String titleDate = "";
//                    try {
//                        SelenideElement timeTitleElement = headerElement.$x(Constants.ElementsForScanPost.POST_TIME_TITLE_ELEMENT);
//                        titleDate = timeTitleElement.text();
//                        postTime = DateTimeUtils.getDateFromTitle(titleDate);
////                        log.debug("titleDate: " + titleDate);
//
////                        log.debug("postTime: "+ sdf.format(postTime));
//                    } catch (Throwable t) {
//                        log.error("ERROR scan post time");
//                        log.error("{}", t);
//                    }
//
//                /** Scan content */
//                    String content = "";
//                    String originalContent = "";
//                    try {
////                        List<SelenideElement> listMore = headerElement.parent().findAll(By.xpath(Constants.ElementsForScanPost.BTN_MORE_CONTENT_ELEMENT));
////                        if (listMore.size() > 0) {
////                            listOfferToQueueScanContent.add(fbPostId);
////                            content = "Scanning!";
////                            status = -1;
////                        } else {
//                            String postContainerHtml = "<div>" + eachPostContainerElement.innerHtml() + "</div>";
//                            Document document = Jsoup.parse(postContainerHtml);
//
//                            List<Element> footers = document.getElementsByTag("footer");
//                            if (footers.size() > 0) {
//                                Element footer = footers.get(0);
//                                footer.remove();
//                            }
//                            List<Element> headers = document.getElementsByTag("header");
//                            if (headers.size() > 0) {
//                                Element header = headers.get(0);
//                                header.remove();
//                            }
//                            originalContent = document.text();
//                            content = originalContent;
//                            for (String strSpecial : mapStrSpecial_strStandard.keySet()) {
//                                content = content.replaceAll(strSpecial, mapStrSpecial_strStandard.get(strSpecial));
//                            }
//                            log.debug("content: " + content);
//                            if (Strings.isNullOrEmpty(content)) {
//                                log.debug("Content empty! ");
//                                log.debug(actionContainerElement.parent().innerHtml());
//                            }
//
////                            listOfferToQueueFilterRecruiterAndCandidate.add(fbPostId);
////                        }
//                    } catch (Throwable t) {
//                        log.error("{}", t);
//                        content = "HAVE ERROR";
//                    }
//
//                /** Check and save recruiter, candidate */
//                    try {
//                    } catch (Throwable t) {
//                        log.error("{}", t);
//                    }
//
//                /** Scan link details content of post */
//                    if (!Strings.isNullOrEmpty(postLink) && postLink.contains("&refid")) {
//                        postLink = postLink.split("&refid")[0];
//                    }
//
//                /** Create new post and add to list for save */
//                    FbGroupPost newPost = createNewPost(fbGroupId, fbPostId, postLink, fbAuthorId, fbAuthor, linkAuthor, originalContent, content, postTime, titleDate, status);
//                    listNewPost.add(newPost);
//            } catch (Throwable t) {
//                log.error("{}", t);
//            }
//        }
//
//        fbGroupPostService.createAll(listNewPost);
//
//        /** Offer to ProcessScanContentForPost */
//            for (String eachFbPostId : listOfferToQueueScanContent) {
//                scanDetailsContentPostQueue.offer(eachFbPostId);
//            }
//
////        checkRemoveCache();
//
//        return existNewPost;
//    }
//
//    void removeElement(SelenideElement element) {
//        javascriptExecutor.executeScript("arguments[0].parentNode.removeChild(arguments[0])", element.toWebElement());
//    }
//
//    void clickMoreForShowContentPostDetails() {
//        List<SelenideElement> allBtnMoreElement = $$x("//span[@data-sigil= 'expose' and not(contains(@class, 'text_exposed'))]//span[@data-sigil= 'more']//a[contains(text(),'More') or contains(text(),'Khác')]");
//        for (SelenideElement eachBtn : allBtnMoreElement) {
//            eachBtn.click();
//            log.debug("click show content");
//        }
//    }
//
//    private void checkRestartBrowser() {
//        try {
//            int minuteCfgToMiniSecond = minuteCfgForForceRestartBrowser * 60 * 1000;
//            if ((System.currentTimeMillis() - lastTimeStartedBrowser) > minuteCfgToMiniSecond) {
//                lastTimeStartedBrowser = System.currentTimeMillis();
//                forceRestartBrowser = true;
//            }
//        } catch (Throwable t) {
//            log.error("{}", t.getStackTrace());
//        }
//    }
//
//    private void checkRemoveCache() {
//        if ((System.currentTimeMillis() - lastTimeMillisRemoveCache) > 60000 && !Strings.isNullOrEmpty(urlPage)) {
//            lastTimeMillisRemoveCache = System.currentTimeMillis();
//            RemoveCacheUtils.removeCache();
//            open(urlPage);
//        }
//    }
//
//    private void sleep(Integer miniSecond) {
//        try {
//            Thread.sleep(miniSecond);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void saveInfoScanPostHistory() {
//        scanPostHistoryCurrent.setFinishedScanDate(new Date());
//        scanPostHistoryCurrent.setAmountPageScanned(page);
//        scanPostHistoryCurrent.setAmountPostFound(listFindPostOfGroup.size());
//        scanPostHistoryCurrent.setAmountPostSuggestDuplicate(countSuggestDuplicatePost);
//        scanPostHistoryCurrent.setAmountNewPost(amountNewPost);
//        scanPostHistoryCurrent.setStatus(1);
//
//        scanPostHistoryService.update(scanPostHistoryCurrent);
//    }
//
//    private void sleepScan() {
//        while((new Date()).before(timeNextCycle) && !requireStop && !forceScan) {
//            try {
//                Thread.sleep(1000);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void setTimeNextCycle() {
//        Random rand = new Random();
//        int rand_int1 = rand.nextInt(5);
//        int minPlusMinute = 240;
//        Integer minuteSleepScan = (sysParamService.getAsLong("_MINUTE_SLEEP_SCAN_", 120l)).intValue();
//        timeNextCycle = (new DateTime().plusMinutes(minuteSleepScan + rand_int1)).toDate();
//        log.info("Next cycle fetch group posts by account "+ fbAccountId + " - " + fbUserName +" start by time: " + sdf.format(timeNextCycle) + " + 0->29s");
//    }
//
//    private void sleepForDevTest() {
//        forceScan = false;
//        while (!forceScan) {
//            try {
//                Thread.sleep(1000);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private FbGroupPost createNewPost(String fbGroupId, String fbPostId, String postLink, String fbAuthorId, String fbAuthor,
//                                      String fbAuthorUrl, String originalContent, String content, Date postTime, String pageUrl, Integer status)
//    {
//        FbGroupPost newPost = new FbGroupPost();
//        newPost.setFbGroupId(fbGroupId);
//        newPost.setFbPostId(Long.valueOf(fbPostId));
//        newPost.setPostLink(postLink);
//        newPost.setPostAuthor(fbAuthor);
//        newPost.setPostAuthorId(fbAuthorId);
//        newPost.setPostAuthorUrl(fbAuthorUrl);
//        newPost.setOriginalPostContent(originalContent);
//        newPost.setPostContent(content);
//        newPost.setCreatedDate(new Date());
//        newPost.setFbAccountScanId(fbAccountId);
//        newPost.setFbPostCreatedDate(postTime);
//        newPost.setStatusScanCmt(0);
//        newPost.setPageUrl(pageUrl);
//        newPost.setStatus(status);
//        newPost.setStatusFilterRecruiterCandidate(0);
//        return newPost;
//    }
//
//    private void scanContentPostDetails() throws CheckpointException {
//        while (!requireStop
//                && scanDetailsContentPostQueue.size() > 0) {
//            try {
//                String fbPostId = scanDetailsContentPostQueue.poll();
//                if (!Strings.isNullOrEmpty(fbPostId)) {
//                    scanContentForOnePost(fbPostId);
//                    checkRemoveCache();
//                }
//
//                checkRestartBrowser();
//            } catch (CheckpointException c) {
//                throw c;
//            } catch (Throwable t) {
//                log.error("{}", t);
//            }
//        }
//    }
//
//    @SneakyThrows
//    private void scanContentForOnePost(String fbPostId) throws CheckpointException {
//        log.info("call scanContentForOnePost("+ fbPostId +")");
//        try {
//            FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(Long.valueOf(fbPostId));
//            if (fbGroupPost == null) {
//                return;
//            }
//
//            openLink(fbGroupPost.getPostLink());
//            SelenideElement footerElement = Selenide.$x("//footer");
//            SelenideElement divParent = footerElement.parent();
//            SelenideElement headerElement = divParent.$x(".//header");
//            SelenideElement contentElement = headerElement.$(By.xpath("following-sibling::*"));
//            String content = contentElement.getText();
//            log.debug("content Details: " + content);
//            if (Strings.isNullOrEmpty(content)) {
//                log.debug(contentElement.innerHtml());
//            }
//
//            fbGroupPost.setOriginalPostContent(content);
//            for (String strSpecial : mapStrSpecial_strStandard.keySet()) {
//                content = content.replaceAll(strSpecial, mapStrSpecial_strStandard.get(strSpecial));
//            }
//            fbGroupPost.setPostContent(content);
//            fbGroupPost.setStatus(0);
//            fbGroupPostService.update(fbGroupPost);
//        } catch (CheckpointException c) {
//            throw c;
//        } catch (Throwable t) {
//            log.error("Error scan content post " + fbPostId);
//            log.error("{}" , t);
//        }
//    }
//
//    @SneakyThrows
//    void orderNextRequestFb() {
//        groupCfgScanForThisAcc = (String) mapAcc_GroupCfgScan.get(String.valueOf(fbAccountId));
//        configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
//        while (!LimitRequestFbUtils.tryOfferRequestFbForAccount(String.valueOf(fbAccountId), configScan.getInt("limit_request_one_hour"),
//                                                                configScan.getLong("min_seconds_between_requests"), configScan.getLong("millis_interval_sleeps_to_next_request"))
//        ) {
//            Thread.sleep(10000); // todo bỏ dòng này, xử lý chuyển quét qua acc khác
//            groupCfgScanForThisAcc = (String) mapAcc_GroupCfgScan.get(String.valueOf(fbAccountId));
//            configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
//        }
//    }
//
//    @SneakyThrows
//    void openLink(String link) throws CheckpointException {
//        orderNextRequestFb();
//        Selenide.open(link);
//        logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_POST,
//                                            HazelcastUtil.getCurrentCacheSizeByAcc(fbAccountId.toString()), configScan.getInt("limit_request_one_hour"));
//
//        if (DetectCheckpointUtils.detectCheckpointLv1()) {
//            throw new CheckpointException();
//        }
//    }
//
//    void put_To_HzList_fbGroupId_Scanning_Post(String fbGroupId) {
//        try {
//            listFbGroupIdScanningPost.put(fbGroupId, nodeId+"|"+fbAccountId+"|"+System.currentTimeMillis());
//        } catch (HazelcastClientNotActiveException e) {
//            listFbGroupIdScanningPost = HazelcastUtil.getMap("listFbGroupIdScanningPost");
//            listFbGroupIdScanningPost.put(fbGroupId, nodeId+"|"+fbAccountId+"|"+System.currentTimeMillis());
//        }
//    }
//
//    void remove_In_HzList_fbGroupId_Scanning_Post(String fbGroupId) {
//        try {
//            listFbGroupIdScanningPost.remove(fbGroupId);
//        } catch (HazelcastClientNotActiveException e) {
//            listFbGroupIdScanningPost = HazelcastUtil.getMap("listFbGroupIdScanningPost");
//            listFbGroupIdScanningPost.remove(fbGroupId);
//        }
//    }
//}