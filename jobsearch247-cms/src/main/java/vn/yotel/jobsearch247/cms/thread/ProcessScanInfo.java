package vn.yotel.jobsearch247.cms.thread;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.google.common.base.Strings;
import jnr.ffi.annotations.In;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import vn.yotel.commons.context.AppContext;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.jpa.RptSummaryPostDaily;
import vn.yotel.jobsearch247.core.model.OrderGetInfoModel;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.core.service.RptSummaryPostDailyService;
import vn.yotel.jobsearch247.core.util.RemoveCacheUtils;
import vn.yotel.thread.ManageableThread;

import java.util.List;
import java.util.Map;
import java.util.Queue;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.open;

@Slf4j
public class ProcessScanInfo extends ManageableThread {
    /**
     *  Process quét thông tin của group khi thêm mới group, khi tổng hợp dữ liệu hàng ngày
     * */

    LoginPage loginPage;
    Queue<OrderGetInfoModel> orderGetInfoPriorityQueue;
    Queue<OrderGetInfoModel> orderGetInfoQueue;
    Map<String, FbGroup> resultScanInfoGroupForAddNew;
    RptSummaryPostDailyService rptSummaryPostDailyService;
    FbGroupService fbGroupService;

    /** For remove cache browser */
    long lastTimeMillisRemoveCache = System.currentTimeMillis();

    /** For check restart browser */
    boolean forceRestartBrowser = false;
    long lastTimeStartedBrowser = System.currentTimeMillis();
    int minuteCfgForForceRestartBrowser = 120;

    @SneakyThrows
    @Override
    protected boolean processSession() {
        loadParams();
        loginPage.doLogIn("thanhpv@yotel.vn", "caigidenhoy");
        open("https://m.facebook.com/");

        while (!requireStop) {
            try {
                OrderGetInfoModel model = orderGetInfoPriorityQueue.poll();
                if (model == null) {
                    model = orderGetInfoQueue.poll();
                }

                if (model != null) {
                    Integer type = model.getType();
                    if (type == Constants.TypeGetInfo.GET_INFO_GROUP_FOR_ADD_GROUP) {
                        String url = model.getObject().toString();
                        scanInfoGroupForAddNew(url);
                    } else if (type == Constants.TypeGetInfo.GET_INFO_GROUP_FOR_REPORT) {
                        Long rptId = (Long) model.getObject();
                        getInfoGroupForReport(rptId);
                    } else if (type == Constants.TypeGetInfo.GET_INFO_GROUP_DAILY) {
                        getInfoGroupDaily();
                    }
                }
            } catch (Throwable t) {
                log.error("{}", t);
            }

            if (orderGetInfoPriorityQueue.size() == 0 && orderGetInfoQueue.size() == 0) {
                checkRemoveCache();
                checkRestartBrowser();
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        return true;
    }

    private void loadParams() {
        loginPage = new LoginPage();

        orderGetInfoPriorityQueue = (Queue<OrderGetInfoModel>) AppContext.getBean("orderGetInfoPriorityQueue");
        orderGetInfoQueue = (Queue<OrderGetInfoModel>) AppContext.getBean("orderGetInfoQueue");
        resultScanInfoGroupForAddNew = (Map<String, FbGroup>) AppContext.getBean("resultScanInfoGroupForAddNew");
        rptSummaryPostDailyService = (RptSummaryPostDailyService) AppContext.getBean("rptSummaryPostDailyService");
        fbGroupService = (FbGroupService) AppContext.getBean("fbGroupService");
    }

    private void scanInfoGroupForAddNew(String linkGroup) {
        FbGroup fbGroup = new FbGroup();

        /** Open page of group */
            try {
                open(linkGroup);
            } catch (Throwable t) {
                log.error("{}", t);
            }

        /** Scan area */
            String area = scanAreaGroup();
            fbGroup.setArea(area);

        /** Scan fbGroupId */
            try {
                SelenideElement metaElement = $x("//meta[@property='al:ios:url']");
                String contentMeta = metaElement.attr("content");
                String fbGroupId = contentMeta.split("id=")[1];
                fbGroup.setFbGroupId(fbGroupId);
            } catch (Throwable t) {
                log.error("{}", t);
            }

        /** Scan group name */
            String groupName = scanGroupName();
            fbGroup.setFbGroupName(groupName);

        /** Scan type Public or Private */
            try {
                SelenideElement h1Element = $x("//h1[@id='seo_h1_tag']");;
                SelenideElement elementContainTypeGroup = h1Element.$(By.xpath("following-sibling::*"));
                String strType = elementContainTypeGroup.getText();
                if (strType.equals("Public group")) {
                    fbGroup.setType(FbGroup.Type.PUBLIC_GROUP.value());
                } else if (strType.equals("Private group")) {
                    fbGroup.setType(FbGroup.Type.PRIVATE_GROUP.value());
                }
            } catch (Throwable t) {
                log.error("{}", t);
            }

        /** Click About show info about */
            clickShowAboutInfo();

        /** Scan amount post daily Fb suggest info */
            Integer amountPostDaily = scanAmountPostDaily();
            if (amountPostDaily != null) {
                fbGroup.setAmountPostDaily(amountPostDaily);
            }

        /** Go to m.facebook.com */
            try {
                open("https://m.facebook.com/");
            } catch (Throwable t){}

        /** Push to queue result for update view add new group*/
            resultScanInfoGroupForAddNew.put(linkGroup, fbGroup);
    }

    private void getInfoGroupForReport(Long rptId) {
        RptSummaryPostDaily rpt = rptSummaryPostDailyService.findOne(rptId);
        if (rpt != null) {
            try {
                /** Open page of group */
                    String fbGroupId = rpt.getFbGroupId();
                    Selenide.open("https://www.facebook.com/groups/" + fbGroupId);

                /** Scan area for group */
                    String area = scanAreaGroup();

                /** Click show about info */
                    clickShowAboutInfo();

                /** Scan amount post daily Fb info */
                    Integer amountPostDaily = scanAmountPostDaily();
                    if (amountPostDaily != null) {
                        rpt.setAmountPostFbSuggest(amountPostDaily);
                    }

                /** Set rate */
                    try {
                        Integer rate = rpt.getAmountPost() * 100;
                        rate = rate / amountPostDaily;
                        rpt.setRate(rate);
                    } catch (Throwable t) {
                        log.error("{}", t);
                    }

                /** Scan group name */
                    String groupName = scanGroupName();
                    rpt.setFbGroupName(groupName);

                /** Go to m.facebook.com */
                    try {
                        open("https://m.facebook.com/");
                    } catch (Throwable t) {}

                /** Update summary posts */
                    rptSummaryPostDailyService.update(rpt);

                /** Update amount posts daily and area for FbGroup */
                    if (!Strings.isNullOrEmpty(fbGroupId)) {
                        FbGroup fbGroup = fbGroupService.findOneByFbGroupId(fbGroupId);
                        if (fbGroup != null) {
                            fbGroup.setAmountPostDaily(amountPostDaily);
                            fbGroup.setArea(area);
                            fbGroupService.update(fbGroup);
                        }
                    }
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }
    }

    private void getInfoGroupDaily() {
        List<FbGroup> listActiveGroups = fbGroupService.getAllActiveGroup();
        for (FbGroup fbGroup : listActiveGroups) {
            try {
                /** Open page of group */
                    String fbGroupId = fbGroup.getFbGroupId();
                    Selenide.open("https://www.facebook.com/groups/" + fbGroupId);

                /** Scan area for group */
                    String area = scanAreaGroup();
                    fbGroup.setArea(area);

                /** Click show about info */
                    boolean clicked = clickShowAboutInfo();
                    if (!clicked) {
                        Selenide.open("https://www.facebook.com/groups/" + fbGroupId + "/about");
                    }

                /** Scan amount post daily Fb info */
                    Integer amountPostDaily = scanAmountPostDaily();
                    if (amountPostDaily != null) {
                        fbGroup.setAmountPostDaily(amountPostDaily);
                    }

                /** Scan topics of group */
                    // TODO: Scan topic of group

                /** Go to m.facebook.com */
                    try {
                        open("https://m.facebook.com/");
                    } catch (Throwable t) {
                    }
            } catch (Throwable t) {
                log.error("{}", t);
            }
        }

        fbGroupService.updateAll(listActiveGroups);
    }

    private String scanGroupName() {
        String groupName = "";
        try {
            SelenideElement h1Element = $x("//h1[@id='seo_h1_tag']");
            groupName = h1Element.getText();
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return groupName;
    }

    private Integer scanAmountPostDaily() {
        Integer amountPostDaily = null;
        boolean existError = false;

        /** case 1 */
        try {
            SelenideElement element = $x("//div[text()='New posts today']");
            SelenideElement infoAmountPostElement = element.parent().$x(".//div");
            String strAmountInfo = infoAmountPostElement.getText();
            strAmountInfo = strAmountInfo.replaceAll(",", "");
            amountPostDaily = Integer.valueOf(strAmountInfo);
        } catch (Throwable t) {
            existError = true;
            log.error("{}", t);
        }

        /** case 2 */
        if (existError) {
            existError = false;
            try {
                SelenideElement iconElement = $x("//i[@class='_3-99 img sp_fkBbFGzKGwc sx_817b04']");
                SelenideElement infoAmountPostElement = iconElement.parent();
                String strAmountInfo = infoAmountPostElement.getText();
                strAmountInfo = strAmountInfo.replaceAll(",", "");
                log.info("strAmountInfo " + strAmountInfo);
                amountPostDaily = Integer.valueOf(strAmountInfo);
            } catch (Throwable t) {
                existError = true;
                log.error("{}", t);
            }
        }

        return amountPostDaily;
    }

    private String scanAreaGroup() {
        String area = "";
        try {
            SelenideElement areaContainerElement = $x("//div[@class='groupsEditLocationArea']");
            if (!areaContainerElement.exists()) {
                clickShowDiscussionInfo();
                areaContainerElement = $x("//div[@class='groupsEditLocationArea']");
            }

            SelenideElement child0Element = areaContainerElement.$x(".//div");
            if (child0Element.exists()) {
                SelenideElement locationElement = child0Element.$x("following-sibling::*");
                if (locationElement.exists()) {
                    String locationText = locationElement.getText();
                    if (locationText.contains("More")) {
                        SelenideElement btnMoreElement = locationElement.$x(".//span[text()='More']");
                        if (btnMoreElement.exists()) {
                            btnMoreElement.parent().click();
                        }
                    }
                    area = locationElement.getText();
                    log.info("area: " + area);
                } else {
                    log.error("locationElement not exist!");
                }
            } else {
                log.error("child0Element not exist!");
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return area;
    }

    private boolean clickShowAboutInfo() {
        try {
            SelenideElement btnAboutElement = $x("//div[@title='About']");
            if (btnAboutElement.exists()) {
                btnAboutElement.click();
            } else {
                return false;
            }
        } catch (Throwable t) {
            log.error("{}", t);
            return false;
        }
        return true;
    }

    private void clickShowDiscussionInfo() {
        try {
            SelenideElement discussionElement = $x("//div[@title='Discussion']");
            if (discussionElement.exists() && !discussionElement.getClass().equals("_2yaa _2yap")) {
                discussionElement.click();
            }
        } catch (Throwable t) {
            log.error("{}", t);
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
