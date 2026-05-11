package vn.yotel.jobsearch247.scan_comments.web.controller;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.ElementNotFound;
import com.google.common.base.Strings;
import lombok.SneakyThrows;
import org.apache.commons.codec.binary.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import vn.yotel.admin.service.SysParamService;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.exception.AppException;
import vn.yotel.jobsearch247.core.jpa.CharacterSpecial;
import vn.yotel.jobsearch247.core.jpa.FbComment;
import vn.yotel.jobsearch247.core.jpa.FbGroupPost;
import vn.yotel.jobsearch247.core.model.pages.GroupPage;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.service.*;
import vn.yotel.jobsearch247.core.util.LimitRequestFbUtils;
import vn.yotel.jobsearch247.scan_comments.service.ManageThreadScanCmtService;
import vn.yotel.jobsearch247.scan_comments.thread.ProcessScanComments;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Selenide.$$x;

@Controller
@RequestMapping(value = "/test")
public class TestController {
    Logger logger = LoggerFactory.getLogger(TestController.class);

    @Resource ManageThreadScanCmtService manageThreadScanCmtService;
    @Resource Map<String /* group cfg */, Object> mapGroup_ConfigScan;
    @Resource SysParamService sysParamService;
    @Resource FilterService filterService;
    @Resource FbCommentService fbCommentService;
    @Resource CharacterSpecialService characterSpecialService;
    @Resource FbGroupPostService fbGroupPostService;
    @Resource Map<String , String> mapStrSpecial_strStandard;

    @RequestMapping("/testConvert")
    @ResponseBody
    public String testConvert() {
//        CharacterSpecial characterSpecial = characterSpecialService.findOne(3l);
//        String strSpecial = characterSpecial.getStrSpecial();
//        String cSpecial = strSpecial.charAt(1)+"";
//        logger.debug("cSpecial {}", cSpecial);
//        return cSpecial;

        List<CharacterSpecial> all = characterSpecialService.findAll();
        for (CharacterSpecial cs1 : all) {
            if (cs1.getStrSpecial().equals(cs1.getStrStandard()) || cs1.getStrStandard().contains(cs1.getStrSpecial()) || cs1.getStrSpecial().contains(cs1.getStrStandard())) {
                logger.debug("special same standard, id: {}, {} equals {}", cs1.getId(), cs1.getStrSpecial(), cs1.getStrStandard());
            }
            for (CharacterSpecial cs2 : all) {
                if (cs1.getId() != cs2.getId() && cs1.getStrSpecial().equals(cs2.getStrSpecial())) {
                    logger.debug("2 rows same, cs1: id:{}, {}; cs2: id:{}, {}", cs1.getId(), cs1.getStrSpecial(), cs2.getId(), cs2.getStrSpecial());
                }
            }
        }
        return "hihi";
    }


    @SneakyThrows
    @RequestMapping(value = "testFilterCR")
    @ResponseBody
    public String testFilterCR(@RequestParam(value = "iFrom", defaultValue = "") Integer iFrom,
                               @RequestParam(value = "iTo", defaultValue = "") Integer iTo,
                               @RequestParam(value = "cStandard", defaultValue = "") String cStandard,
                               @RequestParam(value = "type", defaultValue = "0") Integer type
    ) {
        /** fbComment content special
         * 5174127 , 5174843, 5174851, 5174853, 5176207
         * 5174111
         * */

//        Map<String, String> mapForConvert = new HashMap<>();
        List<CharacterSpecial> listSpecial = characterSpecialService.findAll();
//        for (CharacterSpecial c : listSpecial) {
//            mapForConvert.put(c.getStrSpecial(), c.getStrStandard());
//        }
//        FbComment fbComment = fbCommentService.findOneCmtLv1ByCommentId("1420501078281447");
//        FbComment fbComment = fbCommentService.findOne(5170755l);
        FbComment fbComment = fbCommentService.findOne(5172791l);
        String content = fbComment.getCommentContent();
//        FbGroupPost fbGroupPost = fbGroupPostService.findOne(269041l);
//        String content = fbGroupPost.getPostContent();
//        for (CharacterSpecial c : listSpecial) {
//            content = content.replaceAll(c.getStrSpecial(), c.getStrStandard());
//        }
//        System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver/geckodriver-v0.27.0-linux64/geckodriver");
//        Selenide.open("https://onlineutf8tools.com/convert-html-entities-to-utf8");
//        SelenideElement textareaInputElement = Selenide.$x("//textarea[@class='data']");
//        textareaInputElement.setValue(fbComment.getCommentContent());
//        Thread.sleep(60000);
//        filterService.checkIsContentOfRecruiter(fbComment.getCommentContent());
        logger.debug("--------------------------------------");
//        logger.debug(fbComment.getCommentContent().charAt(6)+"");
//        logger.debug(fbComment.getCommentContent().charAt(7)+"");
//        logger.debug(fbComment.getCommentContent().charAt(8)+"");
//        logger.debug(fbComment.getCommentContent().charAt(9)+"");


//        logger.debug("--------------------------------------");
//        logger.debug("content {}", content);
//        return content;
        logger.debug("--------------------------------------");
        content = convertStr(content);
        String str = content;
        logger.debug("str {}", str);
        boolean allowCreateToDb = true;
        if (iFrom == null || iTo == null || cStandard.equals("nodata")) {
            if (iFrom == null) iFrom = 1;
            if (iTo == null) iTo = 1;
            allowCreateToDb = false;
        }
        if (type == 0) {
            allowCreateToDb = false;
        }
        String strSp = "";
        for(int i=iFrom; i<=iTo;i++) {
            strSp += str.charAt(i);
        }
        logger.debug("{}-{} {}", iFrom, iTo,strSp);
//        CharacterSpecial c1 = characterSpecialService.findOne(211l);
//        if (c1.getStrSpecial().contains(strSp)) {
//            logger.debug(c1.getStrSpecial() +" contains "+ strSp);
//        } else {
//            logger.debug(c1.getStrSpecial() +" not contains e"+ strSp);
//        }

        List<CharacterSpecial> all = characterSpecialService.findAll();
        for (CharacterSpecial cs : all) {
            if (cs.getStrSpecial().equals(strSp)) {
                logger.debug("strSpecial {} exist inDb, {}, id:{}", strSp, cs.getStrSpecial(), cs.getId());
                break;
            }
        }
        CharacterSpecial characterSpecial = new CharacterSpecial();
        characterSpecial.setStrSpecial(strSp);
        characterSpecial.setStrStandard(cStandard);
        characterSpecial.setCreatedAt(new Date());
        characterSpecial.setUpdatedAt(new Date());
        characterSpecial.setStatus(0);
        if (allowCreateToDb) {
            characterSpecialService.create(characterSpecial);
        }
        String contentAfter = convertStr(fbComment.getCommentContent());
        logger.debug("contentAfter: {}", contentAfter);
        String strViewIndex = "";
        String strArrayCharStandard = getStrArrayCharStandard();
        for (int i=0; i<contentAfter.length(); i++) {
            if (!strArrayCharStandard.contains(contentAfter.charAt(i)+"")) {
                strViewIndex += "(" + i + ")" + contentAfter.charAt(i);
            } else {
                strViewIndex += contentAfter.charAt(i);
            }
        }
        logger.debug(strViewIndex);
//        for (int i=0; i<str.length(); i++) {
//            logger.debug("{} {}", i, str.charAt(i)+"");
//        }
//        String[] lst = str.split("\\s");
//        for (int i=0; i<lst.length; i++) {
//            logger.debug("{}", lst[i]);
//        }

//        CharacterSpecial
//        str = str.split("\\s")[0];
//        str = str.replaceAll("n", "");
//        str = str.replaceAll(",", "");
//        String strCharacterSpecial = str;
//        logger.debug("strCharacterSpecial {}", strCharacterSpecial);
//        if (content.contains(strCharacterSpecial)) {
//            logger.debug("contains strSpecial");
//        }
//        String newContent = content.replaceAll(strCharacterSpecial, "ấ");
//        logger.debug("newContent {}", newContent);
//        createMaps(strCharacterSpecial, "e");

//        CharacterSpecial cDb = characterSpecialService.findOne(12l);
//        String strCP = cDb.getStrSpecial();
//        for (int i=0; i< strCP.length(); i++) {
//            logger.debug(strCP.charAt(i)+"");
//        }
//        strCP = strCP.replace("", "E");

        logger.debug("--------------------------------------");
        logger.debug("--------------------------------------");
//        return strCP + " Hễm CHÍ MINH";
        return "ờm";
    }

    @RequestMapping("/testConvertPost")
    @ResponseBody
    public String testConvertPost() {
//        FbGroupPost fbGroupPost = fbGroupPostService.findOne(408945l); 403249
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                List<FbGroupPost> listContentError = fbGroupPostService.listContentError();
                for(FbGroupPost fbGroupPost : listContentError) {
                    String content = fbGroupPost.getOriginalPostContent();
                    List<CharacterSpecial> all = characterSpecialService.getAllTypeWordByStatus(1);
                    for (CharacterSpecial cs : all) {
                        content = content.replaceAll(cs.getStrSpecial(), cs.getStrStandard());
                    }
                    fbGroupPost.setPostContent(content);
                    fbGroupPost.setStatus(null);
                    fbGroupPostService.update(fbGroupPost);
                }
            }
        });
        thread.start();
        return "hihi";
    }

    public String convertStr(String str) {
        String contentAfter = str;
        List<CharacterSpecial> listSpecial = characterSpecialService.getAllTypeWordByStatus(1);
        List<CharacterSpecial> listSpecial2 = characterSpecialService.getAllTypeWordByStatus(2);
        List<CharacterSpecial> listSpecial3 = characterSpecialService.getAllTypeWordByStatus(3);
        List<CharacterSpecial> listSpecial0 = characterSpecialService.getAllTypeWordByStatus(0);
//        logger.debug("listSpecial {}, listSpecial2 {}", listSpecial.size(), listSpecial2.size());
        listSpecial.addAll(listSpecial2);
        listSpecial.addAll(listSpecial3);
        listSpecial.addAll(listSpecial0);
//        logger.debug("listSpecial {}, listSpecial2 {}", listSpecial.size(), listSpecial2.size());
//        List<CharacterSpecial> listSpecial = characterSpecialService.findAll();
        for (CharacterSpecial cs : listSpecial) {
            contentAfter = contentAfter.replaceAll(cs.getStrSpecial(), cs.getStrStandard());
        }
        return contentAfter;
    }
    public List<String> getCStandardList() {
        String cStandardListUpperCase = "QWẾỀỂỄỆÊÉÈẺẼẸERTÝỲỶỸỴYỨỪỬỮỰƯÚÙỦŨỤUÍÌỈĨỊIỐỒỔỖỘÔỚỜỞỠỢƠÓÒỎÕỌOPẤẦẨẪẬÂẮẰẲẴẶĂÁÀẢÃẠASDFGHJKLZXCVBNM";
        String cStandardListLowerCase = cStandardListUpperCase.toLowerCase();
        List<String> listCStandard = new ArrayList<>();
        for (int i=0; i<cStandardListUpperCase.length();i++) {
            listCStandard.add(cStandardListUpperCase.charAt(i)+"");
        }
        for (int i=0; i<cStandardListLowerCase.length();i++) {
            listCStandard.add(cStandardListLowerCase.charAt(i)+"");
        }
        return listCStandard;
    }

    public String getStrArrayCharStandard() {
        String cStandardListUpperCase = "QWẾỀỂỄỆÊÉÈẺẼẸERTÝỲỶỸỴYỨỪỬỮỰƯÚÙỦŨỤUÍÌỈĨỊIỐỒỔỖỘÔỚỜỞỠỢƠÓÒỎÕỌOPẤẦẨẪẬÂẮẰẲẴẶĂÁÀẢÃẠASDĐFGHJKLZXCVBNM";
        String cStandardListLowerCase = cStandardListUpperCase.toLowerCase();
        return cStandardListLowerCase+cStandardListUpperCase+" :()-{}[],;0123456789.?!@#$%^&*=+_~<>/";
    }

    @RequestMapping("/splitSpecial")
    @ResponseBody
    public String testSplitSpecial(){
        FbComment fbComment = fbCommentService.findOneCmtLv1ByCommentId("1420501078281447");
        String content = fbComment.getCommentContent();
//        content = convertStr(content);
//        List<CharacterSpecial> listSpecial = characterSpecialService.findAll();
//        for (CharacterSpecial cs : listSpecial) {
//            content2 = content2.replaceAll(cs.getStrSpecial(), cs.getStrStandard());
//        }
        logger.debug("contentAfterV1 {}", content);
        String strViewIndex = "";
        for (int i=0; i<content.length(); i++) {
            strViewIndex += "("+i+")"+content.charAt(i);
        }
        logger.debug(strViewIndex);
        String cSpecial = content.charAt(309)+"";
        logger.debug("cSpecial {}", cSpecial);
        createMaps(cSpecial);
        content = convertStr(content);
        logger.debug("contentAfterV2 {}", content);
        return "ok";
    }

    void createMaps(String cSpecial) {
        String strListStandardLoserCase = "âăaôơoêeiyưu";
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
        characterSpecial.setStatus(0);
        characterSpecialService.create(characterSpecial);
    }

    @RequestMapping(value = "/testStrSpecial")
    @ResponseBody
    public String testStrSpecial() {
        return "ẳm";
    }

    @RequestMapping(value = "/testGetSpecial")
    @ResponseBody
    public String testGetSpecial() {
        System.setProperty("webdriver.gecko.driver", "/home/hoatran/Downloads/geckodriver/geckodriver-v0.27.0-linux64/geckodriver");
        System.setProperty("selenide.browser", "Firefox");
        Configuration.browser = "firefox";
        Selenide.open("http://localhost:8603/test/testStrSpecial");
        SelenideElement selenideElement = Selenide.$x("//body");
        logger.debug("text: {}", selenideElement.text());
        return "ok";
    }

    @RequestMapping(value = "/testCache")
    @ResponseBody
    public String testThread() {
//        for (int i=0; i<10; i++) {
//            boolean ableRequest = LimitRequestFbUtils.tryOfferRequestFbForAccount("2323333331251251", 5, 4);
//            logger.info("{}", ableRequest);
//        }
        String strJsonConfig = sysParamService.getAsString("_CONFIG_SCAN_GROUP_1_", "{}");
        JSONObject jsonObjectDb = new JSONObject(strJsonConfig);
        JSONObject jsonObjectCache = (JSONObject) mapGroup_ConfigScan.get("_CONFIG_SCAN_GROUP_1_");
        jsonObjectCache.put("limit_request_one_hour", jsonObjectDb.get("limit_request_one_hour"));
        jsonObjectCache.put("min_seconds_between_requests", jsonObjectDb.get("min_seconds_between_requests"));
        return "Done";
    }

    @RequestMapping(value = "/force")
    @ResponseBody
    public String forceRetry() {
        ProcessScanComments.sleepForDevDebug = false;
//        isForceRetry = true;
        return "OK";
    }

    @RequestMapping(value = "/run")
    @ResponseBody
    public String run() throws AppException {
        return "Running!";
    }

    public static boolean forceRetry = true;
    Object notifier = new Object();
    boolean requireStop = false;

    String OPEN_REPLY_BTN = "//a[@class='_4sxc _42ft' and @role='button']";
//    String CMT_TEXT = ".//span[@class='_3l3x']";
    String CMT_TEXT = ".//span[@dir='ltr']";
    String CMT_LEVEL1_CONTAINER_ELEMENT = "//div[contains(@class,'_4eek clearfix') and @aria-label='Comment'  and @role='article']";
    String CMT_REPLY_CONTAINER_ELEMENT = "//div[@class='_2h2j']";
    String BTN_SHOW_CMT = "//a[@class='_3hg- _42ft' and @role='button']";
    String COMMENT_USER = ".//a[contains(@data-hovercard,'/ajax/hovercard/user.php?id=') and @class='_6qw4']";
    String LINK_CMT = ".//a[contains(@href,'?comment_id') and @class='_6qw7']";
    String LINK_REPLY_CMT = ".//a[contains(@href,'reply_comment_id') and @class='_6qw7']";

    Long fbAccountId = 0l;
    String fbUserName = "";
    String fbPassword = "";

    FbUiInteractionService fb;

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    SimpleDateFormat sdf2 = new SimpleDateFormat("E, MMMM dd, yyyy 'at' h:mm a");

    public static boolean isForceRetry = true;

    protected void loadParams() throws AppException {
        fbAccountId = 100052792650443L;
        fbUserName = "hoatv@yotel.vn";
        fbPassword = "caigidenhoy";

        fbCommentService = (FbCommentService) AppContext.getBean("fbCommentService");
        fbGroupPostService = (FbGroupPostService) AppContext.getBean("fbGroupPostService");

        LoginPage loginPage = new LoginPage();
        GroupPage groupPage = new GroupPage();
        fb = new FbUiInteractionService(loginPage, groupPage);
    }

    void clickReplyBtnElement() {
        try {
            logger.info("Click Reply Btn");
            List<SelenideElement> allBtnReply = $$x(OPEN_REPLY_BTN);
            for (SelenideElement eachBtn : allBtnReply) {
                eachBtn.click();
            }
        } catch (Exception e) {
            logger.error("ERROR clickReplyBtnElement()");
            logger.error("{}", e);
        }

    }

    void clickSeeMoreBtn() {
        try {
            logger.info("Click Btn See more");
            String BTN_SEE_MORE = "//a[@class='_5v47 fss' and @role='button']";
            List<SelenideElement> allBtnSeeMore = $$x(BTN_SEE_MORE);
            for (SelenideElement eachBtn : allBtnSeeMore) {
                eachBtn.click();
            }
            logger.info("End Click Btn See more");
        } catch (Exception e) {
            logger.error("ERROR clickSeeMoreBtn()");
            logger.error("{}", e);
        }
    }


    private String getCommentContent(SelenideElement cmtContainerElement) {
        String commentContent = "";

        try {
            SelenideElement textElement = cmtContainerElement.$x(CMT_TEXT);
            if (textElement != null) {
                try {
                    commentContent = textElement.getText();
                } catch (ElementNotFound e) {
                    try {
                        SelenideElement element = cmtContainerElement.$x(".//div[@class='_4eeo']");
                        SelenideElement img = element.$x(".//img");
                        if (img != null) commentContent = "IMG";
                    } catch (ElementNotFound e1) {
                        logger.error("Error get element //div[@class='_4eeo']");
                        logger.info(cmtContainerElement.innerHtml());
                        commentContent = "Error while scan cmt";
                    }
                }
                logger.info(commentContent);
            } else {
                logger.error("textElement is null");
            }
        } catch (Throwable t) {
            logger.error("ERROR Get text cmt!");
            logger.error("{}", t);
        }

        return commentContent;
    }
}
