//package vn.yotel.jobsearch247.scan_comments.thread;
//
//import com.codeborne.selenide.Selenide;
//import com.codeborne.selenide.SelenideElement;
//import com.codeborne.selenide.WebDriverRunner;
//import com.google.common.base.Strings;
//import com.google.common.cache.Cache;
//import com.hazelcast.client.HazelcastClientNotActiveException;
//import com.hazelcast.core.HazelcastException;
//import lombok.SneakyThrows;
//import org.joda.time.DateTime;
//import org.json.JSONObject;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.jsoup.nodes.Element;
//import org.jsoup.select.Elements;
//import org.openqa.selenium.WebDriver;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import vn.yotel.admin.service.SysParamService;
//import vn.yotel.commons.context.AppContext;
//import vn.yotel.commons.exception.AppException;
//import vn.yotel.jobsearch247.core.jpa.*;
//import vn.yotel.jobsearch247.core.model.exceptions.CheckpointException;
//import vn.yotel.jobsearch247.core.model.pages.LoginPage;
//import vn.yotel.jobsearch247.core.service.*;
//import vn.yotel.jobsearch247.core.util.DetectCheckpointUtils;
//import vn.yotel.jobsearch247.core.util.HazelcastUtil;
//import vn.yotel.jobsearch247.core.util.LimitRequestFbUtils;
//import vn.yotel.jobsearch247.core.util.RemoveCacheUtils;
//import vn.yotel.thread.ManageableThread;
//
//import java.text.SimpleDateFormat;
//import java.util.*;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//import java.util.stream.Collectors;
//
//import static com.codeborne.selenide.Selenide.$$x;
//import static com.codeborne.selenide.Selenide.$x;
//
//public class ProcessScanCommentsOld extends ManageableThread {
//    Logger logger = LoggerFactory.getLogger(ProcessScanCommentsOld.class);
//
//    public static boolean forceRetry = false;
//
//    Long fbAccountId = 0l;
//    String fbUserName = "";
//    String fbPassword = "";
//    String groupCfgScanForThisAcc = "0";
//
//    /** Config */
//        Integer limitRequestFbOneHour = 0;
//        JSONObject configScan;
//        Map<String, Object> mapGroup_ConfigScan;
//        Map<String, Object> mapAcc_GroupCfgScan;
//
//    LoginPage loginPage;
//
//    /** Service */
//        SysParamService sysParamService;
//        FbGroupPostService fbGroupPostService;
//        FbCommentService fbCommentService;
//        HistoryScanErrorService historyScanErrorService;
//        FilterService filterService;
//        LogRequestFacebookService logRequestFacebookService;
//        FbAccountScanService fbAccountScanService;
//
//        String nodeId;
//
//    /** Cache */
//        Cache<String, String> limitContentAlertTelegramCache;
//        Cache<String, Integer> linkCommentReplyExistCache;
//        Map<Long /* fbPostId */, String /* nodeId|fbAccId|timeMillisPut */> listFbPostIdScanningCmt;
//        Map<String , String> mapStrSpecial_strStandard;
//
//    /** Queue */
//        Queue<Long /* id of FbComment */> offerFilterRecruiterCandidateForCmtQueue;
//        Queue<Long /* fbPostId */> offerScanCommentQueue;
//        Queue<Long /* fbPostId */> offerScanCommentQueuePriority;
//
//    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
//    SimpleDateFormat sdf2 = new SimpleDateFormat("E, MMMM dd, yyyy 'at' h:mm a");
//    Pattern patternForScanFbAuthorCmtCase1 = Pattern.compile("profile.php\\?id=([0-9]{1,})&");
//    Pattern patternForScanFbAuthorCmtCase2 = Pattern.compile("facebook.com\\/(.+)\\?");
//    Pattern patternForScanAmountReplyCmt_Eng = Pattern.compile(". ([0-9]{1,3}) reply");
//    Pattern patternForScanAmountReplyCmt_Vie = Pattern.compile(". ([0-9]{1,3}) câu trả lời");
//
//    FbGroupPost fbGroupPostCurrent = null;
//
//    int numCountForAlertCheckPoint = 0, maxCountToAlertCheckPoint = 30;
//    public boolean stopScanByAlertCheckPoint = false;
//
//    /** For check restart browser */
//    boolean forceRestartBrowser = false;
//    long lastTimeStartedBrowser = System.currentTimeMillis();
//    int minuteCfgForForceRestartBrowser = 120;
//
//    long lastTimeMillisRemoveCache = System.currentTimeMillis();
//
//
//    /** For dev */
//        public static boolean isDev = true;
//        public static boolean sleepForDevDebug = false;
//
//    protected void loadParams() throws AppException {
//        fbAccountId = params.getLong("fbAccountId");
//
//        sysParamService = (SysParamService) AppContext.getBean("sysParamService");
//        fbCommentService = (FbCommentService) AppContext.getBean("fbCommentService");
//        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");
//        historyScanErrorService = (HistoryScanErrorService) AppContext.getBean("historyScanErrorService");
//        filterService = (FilterService) AppContext.getBean("filterService");
//        logRequestFacebookService = (LogRequestFacebookService) AppContext.getBean("logRequestFacebookService");
////        offerScanCommentQueue = (Queue<Long /* fbPostId */>) AppContext.getBean("offerScanCommentQueue");
////        offerScanCommentQueuePriority = (Queue<Long /* fbPostId */>) AppContext.getBean("offerScanCommentQueuePriority");
//
//        offerScanCommentQueue = HazelcastUtil.getQueue("offerScanCommentQueue");
//        offerScanCommentQueuePriority = HazelcastUtil.getQueue("offerScanCommentQueuePriority");
//        listFbPostIdScanningCmt = HazelcastUtil.getMap("listFbPostIdScanningCmt");
//        mapStrSpecial_strStandard = (Map<String , String>) AppContext.getBean("mapStrSpecial_strStandard");
//
//        nodeId = (String) AppContext.getBean("nodeId");
//
//        limitContentAlertTelegramCache = (Cache<String, String>) AppContext.getBean("limitContentAlertTelegramCache");
//        linkCommentReplyExistCache = (Cache<String, Integer>) AppContext.getBean("linkCommentReplyExistCache");
//
//        offerFilterRecruiterCandidateForCmtQueue = (Queue<Long /* fbCommentId */>) AppContext.getBean("offerFilterRecruiterCandidateForCmtQueue");
//        fbAccountScanService = (FbAccountScanService) AppContext.getBean("fbAccountScanService");
//
//        mapGroup_ConfigScan = (Map<String, Object>) AppContext.getBean("mapGroup_ConfigScan");
//        mapAcc_GroupCfgScan = (Map<String, Object>) AppContext.getBean("mapAcc_GroupCfgScan");
//
//        loginPage = new LoginPage();
//        FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
//        fbUserName = fbAccountScan.getFbUserName();
//        fbPassword = fbAccountScan.getFbPassword();
//        groupCfgScanForThisAcc = fbAccountScan.getGroup();
//        configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
//    }
//
//    @Override
//    protected boolean processSession() throws AppException {
//        loadParams();
//        try {
//            lastTimeStartedBrowser = System.currentTimeMillis();
//            forceRestartBrowser = false;
//
//            /** login */
//                boolean logged = loginPage.doLogIn(fbAccountId.toString(), fbPassword);
//                if (!logged) {
//                    requireStop = true;
//                }
//
//            /** scan */
//                scanComment();
//
//        } catch (CheckpointException c) {
//            requireStop = true;
//            logger.info("Detect checkpoint, process scan cmt by fbAccountId = {} will stop", fbAccountId);
//            fbAccountScanService.updateStatusCheckpoint(fbAccountId);
//        } catch (Throwable t) {
//            logger.error("{}", t.getStackTrace());
//        } finally {
//            WebDriverRunner.getWebDriver().quit();
//            return true;
//        }
//    }
//
//    public void scanComment() throws CheckpointException {
//        logger.info("call scanComment()");
//        while (!requireStop && !forceRestartBrowser) {
//            try {
//                Long fbPostId = null;
//                try {
//                    fbPostId = offerScanCommentQueuePriority.poll();
//                } catch (HazelcastClientNotActiveException | HazelcastException e) {
//                    offerScanCommentQueuePriority = HazelcastUtil.getQueue("offerScanCommentQueuePriority");
//                    fbPostId = offerScanCommentQueuePriority.poll();
//                }
//                if (fbPostId == null) {
//                    try {
//                        fbPostId = offerScanCommentQueue.poll();
//                    } catch (HazelcastClientNotActiveException | HazelcastException e) {
//                        offerScanCommentQueue = HazelcastUtil.getQueue("offerScanCommentQueue");
//                        fbPostId = offerScanCommentQueue.poll();
//                    }
//                }
//                if (fbPostId != null) {
//                    try {
//                        logger.info("scanComment() fbPostId: {}", fbPostId);
//                        logger.info("------------------- Next post ! -------------------");
//                        FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(fbPostId);
//                        if (fbGroupPost == null || fbGroupPost.getStatus() != 1) {
//                            continue;
//                        } else {
//                            putToListPostIdScanningCmtCache(fbGroupPost.getFbPostId());
//                        }
//
//                        fbGroupPost.setLastTimeScanCmt(new Date());
//                        fbGroupPostService.update(fbGroupPost);
//                        fbGroupPostCurrent = fbGroupPost;
//
//                        /** Check & filter Recruiter, Candidate for post if fbGroupPost.getStatusFilterRecruiterCandidate() == 0 */
//                            if (fbGroupPost.getStatusFilterRecruiterCandidate() != null
//                                && fbGroupPost.getStatusFilterRecruiterCandidate() == 0) {
//                                filterRecruiterAndCandidateForPost(fbGroupPost.getFbPostId());
//                            }
//
//                        /** Scan cmt */
//                            if (!Strings.isNullOrEmpty(fbGroupPost.getPostLink())) {
//                                try {
//                                    String postLink = fbGroupPost.getPostLink();
//                                    if (postLink.contains("https://www.facebook.com")) {
//                                        postLink = postLink.replace("https://www.facebook.com", "https://m.facebook.com");
//                                    }
//                                    logger.info("link post: " + fbGroupPost.getPostLink());
//                                    openLink(postLink);
//
//                                    /** Scan comment level 1 */
//                                        List<String> linkReplyCmtList = scanAllCmtLevel1();
//
//                                    /** Scan reply cmt */
//                                        logger.info("linkReplyCmtList.size() = {}", linkReplyCmtList.size());
//                                        scanReplyCmt(linkReplyCmtList);
//
//                                } catch (CheckpointException c) {
//                                    throw c;
//                                } catch (Throwable e) {
//                                    logger.error("{}", e);
//                                } finally {
//                                }
//                            } else {
//                                logger.error("fbGroupPost.getPostLink() is null or empty, fbPostId = {}", fbGroupPost.getFbPostId());
//                            }
//
//                        /** Remove cache */
//                            checkRemoveCache();
//                    } catch (CheckpointException c) {
//                        throw c;
//                    } catch (Throwable t) {
//                        logger.error("{}", t);
//                    } finally {
//                        removeInListPostIdScanningCmtCache(fbPostId);
//                    }
//                } else {
//                    Thread.sleep(5000);
//                }
//            } catch (CheckpointException c) {
//                throw c;
//            } catch (Throwable t) {
//                logger.error("{}", t);
//            } finally {
//                checkRestartBrowser();
//            }
//        }
//    }
//
//    private void filterRecruiterAndCandidateForPost(Long fbPostId) {
//        try {
//            if (fbPostId != null) {
//                FbGroupPost fbGroupPost = fbGroupPostService.findByFbPostId(fbPostId);
//
//                if (fbGroupPost != null) {
//                    fbGroupPost.setStatusFilterRecruiterCandidate(1);
//                    fbGroupPostService.update(fbGroupPost);
//
//                    String content = fbGroupPost.getPostContent();
//                    String fbAuthorId = fbGroupPost.getPostAuthorId();
//                    String fbAuthorName = fbGroupPost.getPostAuthor();
//                    Long jobId = fbGroupPost.getJobId();
//                    Integer locationId = fbGroupPost.getLocationId();
//
//                    filterService.filterRecruiterAndCandidate(fbAuthorId, fbAuthorName, content, jobId, locationId,
//                                                                CandidateJob.FoundFrom.FOUND_FROM_POST, fbPostId);
//                } else {
//                    logger.error("ERROR fbGroupPost " + fbPostId + " from Db is null");
//                }
//            } else {
//            }
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//    }
//
//
//    void scanReplyCmt(List<String> linkReplyCmtList) throws CheckpointException {
//        for (String linkReplyCmt : linkReplyCmtList) {
//            try {
//                List<FbComment> fbCommentReplyNewList = new ArrayList<>();
//                openLink(linkReplyCmt);
//
//                String cmtLv1Id = scanGetCmtLv1Id();
//
//                List<SelenideElement> replyElementList = scanGetListReplyElement();
//
//                /** Scan all reply cmt one link */
//                    List<FbComment> fbCommentFoundList = scanGetFbCommentReplyFound(replyElementList);
//
//                /** Check reply cmt exist? */
//                    for (FbComment fbComment : fbCommentFoundList) {
//                        if (!Strings.isNullOrEmpty(fbComment.getReplyCommentId())) {
//                            FbComment fbCommentFromDb = fbCommentService.findByReplyCommentId(fbComment.getReplyCommentId());
//                            if (fbCommentFromDb != null) {
//                                continue;
//                            } else {
//                                fbCommentReplyNewList.add(fbComment);
//                                fbComment.setCommentId(cmtLv1Id);
//                                fbComment.setPostId(String.valueOf(fbGroupPostCurrent.getFbPostId()));
//                                fbComment.setCreatedDate(new Date());
//                            }
//                        }
//                    }
//
//                /** save all reply cmt */
//                    fbCommentService.saveAll(fbCommentReplyNewList);
//                    logger.info("save amount {} fbComment reply", fbCommentReplyNewList.size());
//
//                /** Offer Filter FbCandidate and FbRecruiter for all reply comment new */
//                    offerFilterCandidateAndRecruiter(fbCommentReplyNewList);
//
//            } catch (CheckpointException c) {
//                throw c;
//            } catch (Throwable t) {
//                logger.error("{}", t);
//            } finally {
//            }
//        }
//    }
//
// /** For scan comment level 1 */
//
//    List<String /* linksReplyCmt */> scanAllCmtLevel1() throws CheckpointException {
//        Map<String /* linksReplyCmt */, String /* linksReplyCmt */> mapLinkReplyCmt = new HashMap<>();
//
//        WebDriver webDriver = WebDriverRunner.getWebDriver();
//        String linkStart = webDriver.getCurrentUrl();
//
//        boolean ableSeeOtherComment = false;
//        boolean isScanningSeeNextComment = false;
//        boolean isFirstOfWhile = true;
//        do {
//            try {
//                /** Scan all cmt level 1 one page */
//                    List<FbComment> fbCommentNewList = scanAllCmtLevel1OnePage();
//                    logger.info("amount new cmtLv1 found = {}", fbCommentNewList.size());
//
//                /** Offer filter Candidate And Recruiter for all comment level 1 new */
//                    offerFilterCandidateAndRecruiter(fbCommentNewList);
//
//                /** Scan all link reply cmt */
//                    List<String> linkReplyCmtList = scanLinkReplyCmt();
//                    for (String linkReplyCmt : linkReplyCmtList) {
//                        if (mapLinkReplyCmt.get(linkReplyCmt) == null) {
//                            mapLinkReplyCmt.put(linkReplyCmt, linkReplyCmt);
//                        }
//                    }
//
//                /** check able View more comments… */
//                    if (isFirstOfWhile || isScanningSeeNextComment) {
//                        try {
//                            logger.info("check able View more comments…");
//
//                            SelenideElement divSeeNextElement = $x("//div[contains(@id, 'see_next_')]");
//                            if (divSeeNextElement.exists()) {
//                                SelenideElement aLinkSeeNextElement = divSeeNextElement.$x(".//a");
//                                if (aLinkSeeNextElement.exists()) {
//                                    orderNextRequestFb();
//                                    aLinkSeeNextElement.click();
//                                    logRequestFacebookService.createLog(String.valueOf(fbAccountId), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
//                                            HazelcastUtil.getCurrentCacheSizeByAcc(fbAccountId.toString()), configScan.getInt("limit_request_one_hour"));
//                                    if (DetectCheckpointUtils.detectCheckpointLv1()) {
//                                        throw new CheckpointException();
//                                    }
//
//                                    ableSeeOtherComment = true;
//                                    isScanningSeeNextComment = true;
//                                } else {
//                                    alertError("aLinkSeePrevElement: .//a not exist", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
//                                }
//                            } else {
//                                ableSeeOtherComment = false;
//                                isScanningSeeNextComment = false;
//                                if (!isFirstOfWhile) {
//                                    openLink(linkStart);
//                                }
//                            }
//                        } catch (CheckpointException c) {
//                            throw c;
//                        } catch (Throwable t) {
//                            ableSeeOtherComment = false;
//                            isScanningSeeNextComment = false;
//                            logger.error("{}", t);
//                        }
//                    }
//
//                /** check able View previous comments… */
//                if (!isScanningSeeNextComment) {
//                    try {
//                        logger.info("check able View previous comments…");
//
//                        SelenideElement divSeePrevElement = $x("//div[contains(@id, 'see_prev_')]");
//                        if (divSeePrevElement.exists()) {
//                            SelenideElement aLinkSeePrevElement = divSeePrevElement.$x(".//a");
//                            if (aLinkSeePrevElement.exists()) {
//                                orderNextRequestFb();
//                                aLinkSeePrevElement.click();
//                                logRequestFacebookService.createLog(String.valueOf(fbAccountId), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
//                                                                 HazelcastUtil.getCurrentCacheSizeByAcc(fbAccountId.toString()), configScan.getInt("limit_request_one_hour"));
//                                if (DetectCheckpointUtils.detectCheckpointLv1()) {
//                                    throw new CheckpointException();
//                                }
//                                ableSeeOtherComment = true;
//                            } else {
//                                alertError("aLinkSeePrevElement: .//a not exist" , HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
//                            }
//                        } else {
//                            ableSeeOtherComment = false;
//                        }
//                    } catch (CheckpointException c) {
//                        throw c;
//                    } catch (Throwable t) {
//                        ableSeeOtherComment = false;
//                        logger.error("{}", t);
//                    }
//                }
//            } catch (CheckpointException c) {
//                throw c;
//            } catch (Throwable t) {
//                logger.error("{}", t);
//            } finally {
//                isFirstOfWhile = false;
//            }
//        } while (ableSeeOtherComment && !requireStop);
//
//        List<String> linkReplyCmtListResult = mapLinkReplyCmt.values().stream().collect(Collectors.toList());
//        return linkReplyCmtListResult;
//    }
//
//    /**
//     * return list cmt level 1 new
//     * */
//    List<FbComment> scanAllCmtLevel1OnePage() {
//        logger.info("call scanAllCmtLevel1OnePage()");
//
//        List<FbComment> fbCommentNewList = new ArrayList<>();
//
//        try {
//            /** get list cmt Lv1 Elements */
//                List<SelenideElement> cmtLv1ElementList = getCmtLv1List();
//
//            /** scan each Cmt level 1 */
//                for (SelenideElement cmtLv1Element : cmtLv1ElementList) {
//                    FbComment fbComment = scanOneCmtLv1(cmtLv1Element);
//
//                    if (fbComment != null
//                        && !Strings.isNullOrEmpty(fbComment.getCommentId())
//                        && checkIsDbNotExistCommentLv1(fbComment.getCommentId())
//                        ) {
//                            fbCommentNewList.add(fbComment);
//                    }
//                }
//
//            /** Set postId for comment from fbGroupPost */
//                setFieldsFbCommentsFromFbGroupPost(fbCommentNewList, fbGroupPostCurrent);
//
//            /** Save all cmt new */
//                fbCommentService.saveAll(fbCommentNewList);
//                logger.info("save fbCommentNewList.size() = {}", fbCommentNewList.size());
//
//        } catch (Throwable e) {
//            logger.error("ERROR scanAllCmtLevel1OnePage()");
//            logger.error("{}", e);
//        }
//
//        return fbCommentNewList;
//    }
//
//    List<String /* linksReplyCmt */> scanLinkReplyCmt() {
//        List<String> linkReplyCmtList = new ArrayList<>();
//        try {
//            logger.info("call scanLinkReplyCmt()");
//
//            List<SelenideElement> divCmtReplyElements = $$x("//div[contains(@id, 'comment_replies_more_1')]");
//            for (SelenideElement eachDivCmtReplyElement : divCmtReplyElements) {
//                SelenideElement aLinkReplyElement = eachDivCmtReplyElement.$x(".//a[contains(@id, 'u_0')]");
//                if (aLinkReplyElement.exists()) {
//                    String linkReply = aLinkReplyElement.attr("href");
//                    if (!Strings.isNullOrEmpty(linkReply)) {
//                        /** check link đã đc quét & số lượng reply không đổi thì bỏ qua */
//                            try {
//                                String strLinkText = aLinkReplyElement.getText();
//                                Matcher matcher = patternForScanAmountReplyCmt_Eng.matcher(strLinkText);
//
//                                boolean isFind = false;
//                                if (matcher.find()) {
//                                    isFind = true;
//                                } else {
//                                    matcher = patternForScanAmountReplyCmt_Vie.matcher(strLinkText);
//                                    if (matcher.find()) {
//                                        isFind = true;
//                                    }
//                                }
//                                if (isFind) {
//                                    String strAmountReply = matcher.group(1);
//                                    Integer amountReply = Integer.parseInt(strAmountReply);
//                                    Integer amountReplyFindFromCache = linkCommentReplyExistCache.getIfPresent(linkReply);
//                                    if (amountReplyFindFromCache != null
//                                            && amountReplyFindFromCache == amountReply) {
//                                        logger.info("Found link reply comment exist");
//                                        continue;
//                                    } else {
//                                        linkCommentReplyExistCache.put(linkReply, amountReply);
//                                    }
//                                }
//                            } catch (Throwable t) {
//                                logger.error("{}", t.getStackTrace());
//                            }
//                        /** Add new link reply */
//                        linkReplyCmtList.add(linkReply);
//                        logger.info("Found link reply cmt: {}", linkReply);
//                    }
//                } else {
//                    alertError("scanLinkReplyCmt(): aLinkReplyElement: .//a[contains(@id, 'u_0')] not exist!", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//                }
//            }
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//
//        return linkReplyCmtList;
//    }
//
//    FbComment scanOneCmtLv1(SelenideElement cmtLv1Element) {
//        if (cmtLv1Element.exists()) {
//            FbComment fbComment = new FbComment();
//
//            /** Scan cmtLv1Id */
//                scanCmtLv1Id(fbComment, cmtLv1Element);
//
//            /** Check exist commentId */
//                if (Strings.isNullOrEmpty(fbComment.getCommentId())) {
//                    return null;
//                }
//
//            /** Scan fbAuthorId & fbAuthorCmtName & fbAuthorCmtLink*/
//                scanAuthorCmtLv1(fbComment, cmtLv1Element);
//
//            /** Scan content cmtLv1 */
//                scanCmtLv1Content(fbComment, cmtLv1Element);
//
//            /** Scan time comment */
//                scanCommentDate(fbComment, cmtLv1Element);
//
//            /** Return FbComment */
//            return fbComment;
//        }
//
//        return null;
//    }
//
//    private List<SelenideElement> getCmtLv1List() {
//        List<SelenideElement> cmtLv1List = new ArrayList<>();
//        try {
//            SelenideElement divContainsAllCmt = getElementContainsAllCmt();
//            if (divContainsAllCmt == null) {
//                return cmtLv1List;
//            }
//
//            SelenideElement child0 = divContainsAllCmt.$x(".//div");
//            if (child0.exists()) {
//                if (!child0.attr("id").contains("see_prev")) {
//                    cmtLv1List.add(child0);
//                }
//
//                SelenideElement childSibling = null, childSiblingPrev = child0;
//                do {
//                    childSibling = childSiblingPrev.$x("following-sibling::div");
//                    if (childSibling.exists() && !childSibling.attr("id").contains("see_next_")) {
//                        cmtLv1List.add(childSibling);
//                        childSiblingPrev = childSibling;
//                    } else {
//                        childSibling = null;
//                    }
//                } while (childSibling != null);
//            }
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//
//        return cmtLv1List;
//    }
//
//    private SelenideElement getElementContainsAllCmt() {
//        try {
//            SelenideElement resultElement = null;
//
////            SelenideElement divContainsActionAndCmtOnPage = $x("//div[contains(@id,'ufi_')]");
////            if (!divContainsActionAndCmtOnPage.exists() ) {
////                alertError("divContainsAllCmtOnePage: //div[contains(@id,'ufi_')] not exist!", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
////                return null;
////            }
////
////            SelenideElement divContainsActionAndCmtOnPageLv2 = divContainsActionAndCmtOnPage.$x(".//div");
////            if (!divContainsActionAndCmtOnPageLv2.exists()) {
////                alertError("divContainsAllCmtOnePageLv2: .//div not exist!", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
////                return null;
////            }
////
////
////            SelenideElement divSentence = divContainsActionAndCmtOnPageLv2.$x(".//div[contains(@id, 'sentence')]");
////            if (!divSentence.exists()) {
////                alertError("divSentence: .//div[contains(@id, 'sentence')] not exist!", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
////                return null;
////            }
////
////            SelenideElement divSentenceNextSibling = divSentence.$x("following-sibling::*");
////            if (!divSentenceNextSibling.exists()) {
////                alertError("divSentenceNextSibling: following-sibling::* not exist!", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
////                return null;
////            }
////
////            if (divSentenceNextSibling.attr("id").contains("u_0")) {
////                return null;
////            }
////
////            SelenideElement divSentenceNextNextSibling = divSentenceNextSibling.$x("following-sibling::*");
////            if (!divSentenceNextNextSibling.exists()) {
////                alertError("divSentenceNextNextSibling: following-sibling::* not exist!", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
////                return null;
////            }
////
////            SelenideElement divU0 = divContainsActionAndCmtOnPageLv2.$x(".//div[contains(@id,'u_0')]");
////            if (divU0.exists() && divSentenceNextNextSibling.attr("id").contains("u_0")) {
////                resultElement = divSentenceNextSibling;
////            }
//
//            SelenideElement spanIdLikeElementFirst = $x("//span[contains(@id, 'like_')]");
//            resultElement = spanIdLikeElementFirst.parent().parent().parent().parent();
//            if (resultElement.exists()) {
//                return resultElement;
//            }
//
//            return resultElement;
//        } catch (Throwable t) {
//            logger.error("{}", t);
//            return null;
//        }
//    }
//
//    private void scanCmtLv1Id(FbComment fbComment, SelenideElement cmtLv1Element) {
//        try {
//            String fbCmtLv1Id = cmtLv1Element.attr("id");
//            if (Strings.isNullOrEmpty(fbCmtLv1Id)) {
//                logger.error("Cannot scan Id cmtLv1, html: " + cmtLv1Element.innerHtml());
//                return;
//            }
//
//            fbComment.setCommentId(fbCmtLv1Id);
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//    }
//
//    private void scanAuthorCmtLv1(FbComment fbComment, SelenideElement cmtLv1Element) {
//        try {
//            logger.info("call scanAuthorCmtLv1(...)");
//            SelenideElement h3Element = cmtLv1Element.$x(".//h3");
//            if (h3Element.exists()) {
//                SelenideElement aLinkFbAuthorCmtElement = h3Element.$x(".//a");
//                if (aLinkFbAuthorCmtElement.exists()) {
//                    /** Scan fbAuthorCmtName */
//                    try {
//                        String fbAuthorCmtName = aLinkFbAuthorCmtElement.getText();
//                        fbComment.setDisplayName(fbAuthorCmtName);
//                    } catch (Throwable t) {
//                        logger.error("{}", t);
//                    }
//
//                    /** Scan fbAuthorLink */
//                    String fbAuthorLink = "";
//                    try {
//                        fbAuthorLink = aLinkFbAuthorCmtElement.attr("href");
//                        fbComment.setUidLink(fbAuthorLink);
//                    } catch (Throwable t) {
//                        logger.error("{}", t);
//                    }
//
//                    /** Scan uid */
//                    try {
//                        if (!Strings.isNullOrEmpty(fbAuthorLink)) {
//                            String fbAuthorId = "";
//
//                            Matcher matcher = patternForScanFbAuthorCmtCase1.matcher(fbAuthorLink);
//                            if (matcher.find()) {
//                                fbAuthorId = matcher.group(1);
//                            } else {
//                                matcher = patternForScanFbAuthorCmtCase2.matcher(fbAuthorLink);
//                                if (matcher.find()) {
//                                    fbAuthorId = matcher.group(1);
//                                }
//                            }
//
//                            fbComment.setUid(fbAuthorId);
//                        }
//                    } catch (Throwable t) {
//                        logger.error("{}", t);
//                    }
//
//                } else {
//                    alertError("Scan fbAuthorCmtName & fbAuthorLink: aLinkFbAuthorCmtElement: .//a not exist!", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
//                }
//            } else {
//                alertError("Scan fbAuthorCmtName & fbAuthorLink: h3Element: .//h3 not exist!", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
//            }
//
//
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//    }
//
//    private void scanCmtLv1Content(FbComment fbComment, SelenideElement cmtLv1Element) {
//        try {
//            String commentContent = "";
//
//            String cmtLv1Html = cmtLv1Element.innerHtml();
//            Document cmtLv1Document = Jsoup.parse(cmtLv1Html);
//            Elements h3Elements = cmtLv1Document.getElementsByTag("h3");
//            if (h3Elements.size() > 0) {
//                Element h3Element = h3Elements.get(0);
//                Element divContainElements = h3Element.parent();
//                Elements childrenElements = divContainElements.children();
//                for (Element childElement : childrenElements) {
//                    if (childElement.tagName().equals("h3")
//                        || (childElement.children().size() == 0 && Strings.isNullOrEmpty(childElement.text()))
//                        || (childElement.children().size() > 0 && childElement.child(0).attr("id").contains("like_"))
//                        || (childElement.children().size() > 0 && childElement.child(0).attr("id").contains("comment_replies_more_1"))
//                        ) {
//                        childElement.remove();
//                    }
//                }
//
//                String originalCommentContent = divContainElements.text();
//                fbComment.setOriginalCommentContent(originalCommentContent);
//
//                commentContent = originalCommentContent;
//                for (String strSpecial : mapStrSpecial_strStandard.keySet()) {
//                    commentContent = commentContent.replaceAll(strSpecial, mapStrSpecial_strStandard.get(strSpecial));
//                }
//                fbComment.setCommentContent(commentContent);
//
//                logger.info("Found cmt lv1: {}", commentContent);
//            } else {
//                alertError("Error: scanCmtLv1Content: h3Elements.size() = 0", HistoryScanError.Type.SCAN_COMMENT_LV1_ERROR);
//            }
//        } catch (Throwable t) {
//            logger.error("ERROR Get text cmt!");
//            logger.error("{}", t);
//        }
//    }
//
//    private void setFieldsFbCommentsFromFbGroupPost(List<FbComment> fbCommentList, FbGroupPost fbGroupPost) {
//        for (FbComment fbComment : fbCommentList) {
//            try {
//                fbComment.setPostId(String.valueOf(fbGroupPost.getFbPostId()));
//            } catch (Throwable t) {
//                logger.error("{}",t);
//            }
//        }
//    }
//
//    private void offerFilterCandidateAndRecruiter(List<FbComment> fbCommentNewList) {
//        logger.info("call offerFilterCandidateAndRecruiter(List<FbComment>), listFbComment.size() = {}", fbCommentNewList.size());
//        for (FbComment fbComment : fbCommentNewList) {
//            try {
//                if (fbComment.getDisplayName().equals(fbGroupPostCurrent.getPostAuthor())) {
//                    continue;
//                }
//                offerFilterRecruiterCandidateForCmtQueue.offer(fbComment.getId());
//            } catch (Throwable t) {
//                logger.error("{}", t);
//            }
//        }
//    }
//
//    boolean checkIsDbNotExistCommentLv1(String fbCommentId) {
//        boolean isNotExist = true;
//        FbComment fbCommentFromDb = fbCommentService.findOneCmtLv1ByCommentId(fbCommentId);
//        if (fbCommentFromDb != null) {
//            isNotExist = false;
//        }
//        return isNotExist;
//    }
//
// /** For scan reply comment */
//
//    List<SelenideElement> scanGetListReplyElement() {
//        List<SelenideElement> replyElementList = new ArrayList<>();
//        try {
//            logger.info("call scanGetListReplyElement()");
//
//            SelenideElement divRootElement = $x("//div[@id='root']");
//            if (!divRootElement.exists()) {
//                alertError("scanGetListReplyElement() -> divRootElement : //div[@id='root'] not exist!", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//            }
//
//            SelenideElement headerElement = divRootElement.$x(".//header");
//            if (!headerElement.exists()) {
//                alertError("scanGetListReplyElement() -> headerElement : .//header not exist!", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//            }
//
//            SelenideElement cmtLv1Element = headerElement.$x("following-sibling::div");
//            if (!cmtLv1Element.exists()) {
//                alertError("scanGetListReplyElement() -> cmtLv1Element : following-sibling::div not exist!", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//            }
//
//            SelenideElement divContainsAllReplyElement = cmtLv1Element.$x("following-sibling::div");
//            SelenideElement firstReplyElement = divContainsAllReplyElement.$x(".//div");
//            if (!firstReplyElement.exists()) {
//                alertError("scanGetListReplyElement() -> firstReplyElement not exist", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//            } else {
//                replyElementList.add(firstReplyElement);
//                SelenideElement divReplyCmtCurrentElement = firstReplyElement;
//                SelenideElement divReplyCmtNextElement = null;
//                do {
//                    divReplyCmtNextElement = divReplyCmtCurrentElement.$x("following-sibling::div");
//
//                    if (divReplyCmtNextElement.exists()) {
//                        replyElementList.add(divReplyCmtNextElement);
//                        divReplyCmtCurrentElement = divReplyCmtNextElement;
//                    } else {
//                        divReplyCmtNextElement = null;
//                    }
//                } while (divReplyCmtNextElement != null);
//            }
//
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//
//        logger.info("Found amount replyElement = {}", replyElementList.size());
//        return replyElementList;
//    }
//
//    String scanGetCmtLv1Id() {
//        String cmtLv1Id = "";
//        try {
//            logger.info("call scanGetCmtLv1Id()");
//
//            SelenideElement divRootElement = $x("//div[@id='root']");
//            if (!divRootElement.exists()) {
//                alertError("scanGetCmtLv1Id() -> divRootElement : //div[@id='root'] not exist!", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//            }
//
//            SelenideElement headerElement = divRootElement.$x(".//header");
//            if (!headerElement.exists()) {
//                alertError("scanGetCmtLv1Id() -> headerElement : .//header not exist!", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//            }
//
//            SelenideElement cmtLv1Element = headerElement.$x("following-sibling::div");
//            if (!cmtLv1Element.exists()) {
//                alertError("scanGetCmtLv1Id() -> cmtLv1Element : following-sibling::div not exist!", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//            }
//
//            cmtLv1Id = cmtLv1Element.attr("id");
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//        return cmtLv1Id;
//    }
//
//    void scanReplyId(FbComment fbComment, SelenideElement replyCmtElement) {
//        try {
//            String replyId = replyCmtElement.attr("id");
//            fbComment.setReplyCommentId(replyId);
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//    }
//
//    boolean scanAuthorInfo(FbComment fbComment, SelenideElement replyCmtElement) {
//        try {
//            SelenideElement h3Element = replyCmtElement.$x(".//h3");
//            if (!h3Element.exists()) {
//                logger.error("{}", replyCmtElement.innerHtml());
//                alertError("scanAuthorInfo() -> h3Element : .//h3 not exist", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//                return false;
//            }
//
//            SelenideElement aLinkAuthor = h3Element.$x(".//a");
//            if (!aLinkAuthor.exists()) {
//                alertError("scanAuthorInfo() -> aLinkAuthor : .//a not exist", HistoryScanError.Type.SCAN_COMMENT_REPLY);
//                return false;
//            }
//
//            /** Scan Link author */
//                String linkAuthor = "";
//                try {
//                    linkAuthor = aLinkAuthor.attr("href");
//                    if (!Strings.isNullOrEmpty(linkAuthor)) {
//                        fbComment.setUidLink(linkAuthor);
//                    }
//                } catch (Throwable t) {
//                    logger.error("{}", t);
//                }
//
//            /** Scan Uid */
//                try {
//                    String uid = "";
//                    if (!Strings.isNullOrEmpty(linkAuthor)) {
//                        Matcher matcher = patternForScanFbAuthorCmtCase1.matcher(linkAuthor);
//                        if (matcher.find()) {
//                            uid = matcher.group(1);
//                        } else {
//                            matcher = patternForScanFbAuthorCmtCase2.matcher(linkAuthor);
//                            if (matcher.find()) {
//                                uid = matcher.group(1);
//                            }
//                        }
//
//                    }
//                    fbComment.setUid(uid);
//                } catch (Throwable t) {
//                    logger.error("{}", t);
//                }
//
//            /** Scan authorName */
//                String authorName = "";
//                try {
//                    authorName = aLinkAuthor.getText();
//                } catch (Throwable t) {
//                    logger.error("{}", t);
//                }
//                fbComment.setDisplayName(authorName);
//
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//
//        return true;
//    }
//
//    void scanContentReplyComment(FbComment fbComment, SelenideElement replyCmtElement) {
//        String originalContent = "";
//        try {
//            String replyCmtElementHtml = replyCmtElement.innerHtml();
//            Document replyCmtDocument = Jsoup.parse(replyCmtElementHtml);
//            Elements h3Elements = replyCmtDocument.getElementsByTag("h3");
//            if (h3Elements.size() > 0) {
//                Element divParentH3Element = h3Elements.get(0).parent();
//
//                Elements childrenElement = divParentH3Element.children();
//                for (Element element : childrenElement) {
//                    if (element.tagName().equals("h3")
//                            || (element.children().size() == 0 && Strings.isNullOrEmpty(element.text()))
//                            || (element.children().size() > 0 && element.child(0).attr("id").contains("like_"))
//                    ) {
//                        element.remove();
//                    }
//                }
//
//                originalContent = divParentH3Element.text();
//            }
//        } catch (Throwable t) {
//            logger.error("{}", t);
//        }
//
//        fbComment.setCommentContent(originalContent);
//        String content = originalContent;
//        if (!Strings.isNullOrEmpty(content)) {
//            for (String strSpecial : mapStrSpecial_strStandard.keySet()) {
//                content = content.replaceAll(strSpecial, mapStrSpecial_strStandard.get(strSpecial));
//            }
//        }
//        logger.info("Found reply cmt content: {}", content);
//        fbComment.setCommentContent(content);
//
//    }
//
//    List<FbComment> scanGetFbCommentReplyFound(List<SelenideElement> replyElementList) {
//        logger.info("call scanGetFbCommentReplyFound, replyElementList.size() = {}", replyElementList.size());
//        List<FbComment> fbCommentFoundList = new ArrayList<>();
//        for (SelenideElement eachReplyCmtElement : replyElementList) {
//            FbComment fbComment = new FbComment();
//
//            /** Scan replyId */
//                scanReplyId(fbComment, eachReplyCmtElement);
//
//            /** Check replyId not null or empty */
//                if (!Strings.isNullOrEmpty(fbComment.getReplyCommentId())) {
//                    fbCommentFoundList.add(fbComment);
//                } else {
//                    continue;
//                }
//
//            /** Scan author info */
//                scanAuthorInfo(fbComment, eachReplyCmtElement);
//
//            /** Scan content reply comment */
//                scanContentReplyComment(fbComment, eachReplyCmtElement);
//
//            /** Scan time comment */
//                scanCommentDate(fbComment, eachReplyCmtElement);
//        }
//
//        return fbCommentFoundList;
//    }
//
///** for both: scan cmt lv1 & reply */
//    private void scanCommentDate(FbComment fbComment, SelenideElement cmtLv1Element) {
////         try {
////             SelenideElement pointer = cmtLv1Element.$x(".//span[contains(@id, 'like_')]");
////             pointer = pointer.$x("following-sibling::abbr");
////             if (!pointer.exists()) {
////                 return;
////             }
////
////             String timeDisplay = pointer.getText();
////             Date commentDate = DateTimeUtils.getDateFromTitle(timeDisplay);
////             fbComment.setCommentDate(commentDate);
////         } catch (Throwable t) {
////             logger.error("{}", t.getStackTrace());
////         }
//    }
//
//    @SneakyThrows
//    void orderNextRequestFb() {
//        groupCfgScanForThisAcc = (String) mapAcc_GroupCfgScan.get(String.valueOf(fbAccountId));
//        configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
//        while (!LimitRequestFbUtils.tryOfferRequestFbForAccount(String.valueOf(fbAccountId), configScan.getInt("limit_request_one_hour"),
//                                                                    configScan.getLong("min_seconds_between_requests"), configScan.getLong("millis_interval_sleeps_to_next_request"))
//        ) {
//            Thread.sleep(10000); // todo bỏ dòng này, xử lý chuyển quét sang acc khác
//            groupCfgScanForThisAcc = (String) mapAcc_GroupCfgScan.get(String.valueOf(fbAccountId));
//            configScan = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_"+ groupCfgScanForThisAcc +"_");
//        }
//    }
//
//    @SneakyThrows
//    void openLink(String link) throws CheckpointException {
//        orderNextRequestFb();
//        Selenide.open(link);
//        logRequestFacebookService.createLog(fbAccountId.toString(), nodeId, LogRequestFacebook.Action.GO_TO_LINK_SCAN_COMMENT,
//                                            HazelcastUtil.getCurrentCacheSizeByAcc(fbAccountId.toString()), configScan.getInt("limit_request_one_hour"));
//
//        if (DetectCheckpointUtils.detectCheckpointLv1()) {
//            throw new CheckpointException();
//        }
//    }
//
//    void putToListPostIdScanningCmtCache(Long fbPostId) {
//        try {
//            listFbPostIdScanningCmt.put(fbPostId, nodeId+"|"+fbAccountId+"|"+ System.currentTimeMillis());
//        } catch (HazelcastClientNotActiveException e) {
//            listFbPostIdScanningCmt = HazelcastUtil.getMap("listFbPostIdScanningCmt");
//            listFbPostIdScanningCmt.put(fbPostId, nodeId+"|"+fbAccountId+"|"+ System.currentTimeMillis());
//        }
//    }
//
//    void removeInListPostIdScanningCmtCache(Long fbPostId) {
//        try {
//            listFbPostIdScanningCmt.remove(fbPostId);
//        } catch (HazelcastClientNotActiveException e) {
//            listFbPostIdScanningCmt = HazelcastUtil.getMap("listFbPostIdScanningCmt");
//            listFbPostIdScanningCmt.remove(fbPostId);
//        }
//    }
//
///** For process */
//
//    void alertError(String content, Integer type){
//        logger.error(content);
//        HistoryScanError historyScanError = new HistoryScanError();
//        historyScanError.setType(type);
//
//        WebDriver webDriver = WebDriverRunner.getWebDriver();
//        historyScanError.setLinkPage(webDriver.getCurrentUrl());
//        historyScanError.setDescription(content);
//        historyScanError.setStatus(0);
//
//        historyScanErrorService.create(historyScanError);
//
////        /** Check limit content alert telegram */
////        limitContentAlertTelegramCache.cleanUp();
////        String key =  limitContentAlertTelegramCache.getIfPresent(content);
////        if (Strings.isNullOrEmpty(key)) {
////            TelegramNotifierUtils.Bot01.sendMessageText(content);
////        }
//
//        /** Sleep for check */
////        sleepForCheck();
//    }
//
//    void sleepForCheck() {
//        if(isDev) {
//            sleepForDevDebug = true;
//            while (sleepForDevDebug) {
//                try {
//                    Thread.sleep(1000);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }
//        }
//    }
//
//    private void sleep(int miniSecond) {
//        try {
//            Date timeNextCycle = (new DateTime()).plusMillis(miniSecond).toDate();
//            while (!forceRetry && (new Date()).before(timeNextCycle)) {
//                Thread.sleep(1000);
//            }
//            forceRetry = false;
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        } finally {
//        }
//    }
//
//    private void checkRemoveCache() {
//        if ((System.currentTimeMillis() - lastTimeMillisRemoveCache) > 60000) {
//            lastTimeMillisRemoveCache = System.currentTimeMillis();
//            RemoveCacheUtils.removeCache();
//        }
//    }
//
//    private void checkRestartBrowser() {
//        int minuteCfgToMiniSecond = minuteCfgForForceRestartBrowser * 120 * 1000;
//        if ((System.currentTimeMillis() - lastTimeStartedBrowser) > minuteCfgToMiniSecond) {
//            lastTimeStartedBrowser = System.currentTimeMillis();
//            forceRestartBrowser = true;
//        }
//    }
//
//}
