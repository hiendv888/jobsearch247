package vn.yotel.jobsearch247.cms.web.controller;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ITopic;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.core.Constants;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.jpa.FbGroup;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.model.OrderGetInfoModel;
import vn.yotel.jobsearch247.core.model.ResponseData;
import vn.yotel.jobsearch247.core.model.pages.LoginPage;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.FbGroupService;
import vn.yotel.jobsearch247.core.util.HazelcastUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.*;

import static com.codeborne.selenide.Selenide.$x;

@Controller
@RequestMapping(value = "/fb_group")
@Slf4j
public class FbGroupController {
    Logger logger = LoggerFactory.getLogger(FbGroupController.class);
    ObjectMapper objectMapper = new ObjectMapper();
    @Resource
    private FbGroupService fbGroupService;

    @Resource
    private FbAccountScanService fbAccountScanService;

    @Resource
    private Queue<OrderGetInfoModel> orderGetInfoPriorityQueue;

    @Resource
    Map<String, FbGroup> resultScanInfoGroupForAddNew;

    HazelcastInstance hazelcastClient = HazelcastUtil.hazelcastClient();

    @SneakyThrows
    void reloadHazelcastParams() {
        boolean loadSuccess = false;
        while (!loadSuccess) {
            if (hazelcastClient != null) {
                hazelcastClient = null;
            }
            hazelcastClient = HazelcastUtil.hazelcastClient();
            loadSuccess = loadParametersHazelcast();
            if (!loadSuccess) {
                log.error("reload Hz params fail");
                Thread.sleep(5000);
            }
        }
    }

    boolean loadParametersHazelcast() {
        try {
            if (hazelcastClient == null) {
                hazelcastClient = HazelcastUtil.hazelcastClient();
            }
            if (hazelcastClient != null && hazelcastClient.getLifecycleService().isRunning()) {
                Map listFbPostIdScanningCmt = hazelcastClient.getMap(Constants.HzKey.PREFIX + "listFbPostIdScanningCmt");
                listFbPostIdScanningCmt.size();
                return true;
            }
        } catch (Throwable t) {
            log.error("{}", t);
        }
        return false;
    }

    @RequestMapping(value = "/list/group", method = RequestMethod.GET)
    @ResponseBody
    public List<BaseChoice> ListLocation() {
        List<BaseChoice> listGroup = fbGroupService.getBaseChoice();
        return listGroup;
    }

    @RequestMapping("/fb_group_list.html")
    public String listFbAccount(Model model, HttpSession session, HttpServletRequest request, Pageable pageable,
                                @ModelAttribute("fbGroupSearchingForm") @Valid FbGroup searchModel) {
        logger.info("listing Fb groups ...");

        model.addAttribute("fbGroupsSearchingForm", searchModel);

        Sort sort = new Sort(new Sort.Order[]{new Sort.Order(Sort.Direction.DESC, "createdDate")});
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<FbGroup> page = fbGroupService.getPage(searchModel.getFbGroupId(), searchModel.getType(), searchModel.getStatus(), _pageable);
        model.addAttribute("page", page);

        return "fb_group/fb_group_list";
    }

    @RequestMapping(value = "/search.html")
    public String searchFbAccount(Model model, Pageable pageable,
                                  @ModelAttribute("fbGroupSearchingForm") @Valid FbGroup searchModel) {
        model.addAttribute("fbGroupsSearchingForm", searchModel);
        Sort sort = new Sort(new Sort.Order[]{new Sort.Order(Sort.Direction.DESC, "createdDate")});
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<FbGroup> page = fbGroupService.getPage(searchModel.getFbGroupId(), searchModel.getType(), searchModel.getStatus(), _pageable);
        model.addAttribute("page", page);
        return "fb_group/fb_group_list";
    }

    @SneakyThrows
    @RequestMapping(value = "/listAccScan", method = {RequestMethod.POST, RequestMethod.GET}, produces = "application/json")
    @ResponseBody
    public List<String> getListLocationTags() {
        String test = "[\"test\"]";
        try {
            List<String> listLocationTags = objectMapper.readValue(test, List.class);
            return listLocationTags;
        } catch (Exception e) {
            log.error("", e);
            throw e;
        }
    }

    @RequestMapping(value = "/fb_group_add.html", method = RequestMethod.GET)
    public String fbGroupAddShow(Model model) {
        model.addAttribute("fbGroup", new FbGroup());
        Integer ACTIVE = 1;
        List<FbAccountScan> listFbAccountScan = fbAccountScanService.findAccount(ACTIVE);
        model.addAttribute("listFbAccountScan", listFbAccountScan);
        return "fb_group/fb_group_add";
    }

    @RequestMapping(value = "/fb_group_add.html", method = RequestMethod.POST)
    public String fbGroupAdd(@ModelAttribute("fbGroup") @Valid FbGroup fbGroup,
                             @ModelAttribute("stringFbAccountScan") List<String> stringFbAccountScan) {
        fbGroup.setCreatedDate(new Date());
        Long fbAccountId = fbGroup.getFbAccountId();
        if (fbAccountId != null) {
            FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
            fbGroup.setFbAccountUsername(fbAccountScan.getFbUserName());
        }
        String string = "";

        if (stringFbAccountScan.size() != 1 && !stringFbAccountScan.get(0).equals("empty")) {
            string = String.join(",", stringFbAccountScan);
        }
        fbGroup.setListFbAccountIdScan(string);
        fbGroupService.create(fbGroup);

        if (fbGroup.getStatus() == 1 && fbGroup.getStateScanPosts() == 1) {
            offerScanPostToHzEvent(fbGroup.getFbGroupId());
        }

        return "redirect:/fb_group/fb_group_list.html";
//        return "fb_group/fb_group_add";
    }

    @RequestMapping(value = {"/{id}/fb_group_update.html"}, method = {RequestMethod.GET})
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public String updateFbAccountShow(Model model, @PathVariable Long id) {
        FbGroup fbGroup = fbGroupService.findOne(id);
        List<Long> ListFbAccountScan = new ArrayList<>();
        String listAccount = String.valueOf(fbGroup.getListFbAccountIdScan());
        List<String> list = Arrays.asList(listAccount.split(", "));
        for ( int i = 0; i < list.size(); i++) {
            list.set(i, list.get(i).replace("[", ""));
            list.set(i, list.get(i).replace("]", ""));
            if ( !list.get(i).equals("")) {
                ListFbAccountScan.add(Long.valueOf(list.get(i)));
            }
        }
        model.addAttribute("list", ListFbAccountScan);
        model.addAttribute("fbGroup", fbGroup);

        List<FbAccountScan> listFbAccountScan = fbAccountScanService.findAccount(1);
        model.addAttribute("listFbAccountScan", listFbAccountScan);

        return "fb_group/fb_group_update";
    }

    @RequestMapping(value = "/fb_group_update.html", method = RequestMethod.POST)
    public String updateFbAccount(@ModelAttribute("fbGroup") @Valid FbGroup fbGroup,
                                  @ModelAttribute("stringFbAccountScan") List<String> stringFbAccountScan ) {
        logger.debug("call /fb_group_update.html");
        FbGroup fbGroupDb = fbGroupService.findOne(fbGroup.getId());
        fbGroupDb.setFbGroupId(fbGroup.getFbGroupId());
        fbGroupDb.setFbGroupName(fbGroup.getFbGroupName());
        fbGroupDb.setFbAccountId(fbGroup.getFbAccountId());
        fbGroupDb.setArea(fbGroup.getArea());
        fbGroupDb.setType(fbGroup.getType());
        fbGroupDb.setStatus(fbGroup.getStatus());
        fbGroupDb.setStateScanPosts(fbGroup.getStateScanPosts());
        fbGroupDb.setStateScanComments(fbGroup.getStateScanComments());
        String string = "";

        if (stringFbAccountScan.size() != 1 && !stringFbAccountScan.get(0).equals("empty")) {
            string = String.join(",", stringFbAccountScan);
        }
        fbGroupDb.setListFbAccountIdScan(string);
        fbGroupService.update(fbGroupDb);

        if (fbGroup.getStatus() == 1 && fbGroup.getStateScanPosts() == 1) {
            offerScanPostToHzEvent(fbGroup.getFbGroupId());
        }

        return "redirect:/fb_group/fb_group_list.html";
    }

    private void offerScanPostToHzEvent(String fbGroupId) {
        try {
            ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.OFFER_SCAN_POST);
            topic.publish(fbGroupId);
        } catch (HazelcastClientNotActiveException | HazelcastException e) {
            reloadHazelcastParams();
            ITopic<String> topic = hazelcastClient.getTopic(Constants.HazelcastTopicName.OFFER_SCAN_POST);
            topic.publish(fbGroupId);
        } catch (Throwable t) {
            log.error("{}", t);
        }

    }

    @RequestMapping(value = "/update_sate_scan_posts", method = RequestMethod.GET)
    public String updateStateScanPosts(@RequestParam("state") Integer state,
                                       @RequestParam("id") Long id
    ) {
        FbGroup fbGroup = fbGroupService.findOne(id);
        fbGroup.setStateScanPosts(state);
        fbGroupService.update(fbGroup);

        if (fbGroup.getStatus() == 1 && fbGroup.getStateScanPosts() == 1) {
            offerScanPostToHzEvent(fbGroup.getFbGroupId());
        }

        return "redirect:/fb_group/fb_group_list.html";
    }

    @RequestMapping(value = "/update_sate_scan_comments", method = RequestMethod.GET)
    public String updateStateScanComments(@RequestParam("state") Integer state,
                                          @RequestParam("id") Long id
    ) {
        FbGroup fbGroup = fbGroupService.findOne(id);
        fbGroup.setStateScanComments(state);
        fbGroupService.update(fbGroup);
        return "redirect:/fb_group/fb_group_list.html";
    }

    @RequestMapping(value = "/update_status.api", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public String update_status(@RequestParam("status") Integer status,
                                @RequestParam("id") Long id
    ) {
        FbGroup fbGroup = fbGroupService.findOne(id);
        Integer oldStatus = fbGroup.getStatus();
        if (oldStatus != status) {
            fbGroup.setStatus(status);
            fbGroupService.update(fbGroup);

            if (fbGroup.getStatus() == 1) {
                offerScanPostToHzEvent(fbGroup.getFbGroupId());
            }
        }

        return "success";
    }

    @RequestMapping(value = "/update_state_scan_post.api")
    @ResponseBody
    public String updateStateScanPostApi(@RequestParam("state") Integer state,
                                         @RequestParam("id") Long id
    ) {
        FbGroup fbGroup = fbGroupService.findOne(id);
        fbGroup.setStateScanPosts(state);
        fbGroupService.update(fbGroup);

        if (fbGroup.getStatus() == 1 && fbGroup.getStateScanPosts() == 1) {
            offerScanPostToHzEvent(fbGroup.getFbGroupId());
        }

        return "Success!";
    }

    @RequestMapping(value = "/scan_info_group.api")
    @ResponseBody
    public String scanInfoGroup(@RequestParam("linkGroup") String linkGroup) {
        OrderGetInfoModel model = new OrderGetInfoModel();
        model.setType(Constants.TypeGetInfo.GET_INFO_GROUP_FOR_ADD_GROUP);
        model.setObject(linkGroup);
        orderGetInfoPriorityQueue.offer(model);
        return "Success!";
    }

    @RequestMapping(value = "/get_result_scan_info_group.api")
    @ResponseBody
    public ResponseData getResultScanInfoGroup(@RequestParam("linkGroup") String linkGroup) {
        ResponseData responseData = new ResponseData();
//        logger.info("resultScanInfoGroupForAddNew.size() = " + resultScanInfoGroupForAddNew.size());
        FbGroup fbGroup = resultScanInfoGroupForAddNew.get(linkGroup);
        if (fbGroup != null) {
            FbGroup fromDb = fbGroupService.findOneByFbGroupId(fbGroup.getFbGroupId());
            if (fromDb != null) {
                responseData.setStatus(ResponseData.ERROR_DATA_EXIST);
            } else {
                responseData.setStatus(ResponseData.SUCCESS);
            }
            responseData.setData(fbGroup);
            resultScanInfoGroupForAddNew.remove(linkGroup);
        } else {
            responseData.setStatus(ResponseData.PENDING);
            responseData.setData("PENDING");
        }

        return responseData;
    }

    @RequestMapping(value = "/scan_info_account.api")
    @ResponseBody
    public ResponseData scanInfoAccountScanForAddNew(@RequestParam("userame") String userName,
                                                     @RequestParam("password") String password
    ) {
        ResponseData responseData = new ResponseData();
        FbAccountScan accountScan = new FbAccountScan();
        try {
            LoginPage loginPage = new LoginPage();
            loginPage.doLogIn(userName, password);

            SelenideElement liTagElementInfo = $x("//li[@data-type='type_user']");
            String uidInfo = liTagElementInfo.attr("data-nav-item-id");
            accountScan.setFbAccountId(Long.valueOf(uidInfo));

            SelenideElement aTagChildElement = liTagElementInfo.$x(".//a[@draggable='false' or @draggable='true']");
            String fbAccountName = aTagChildElement.attr("title");
            accountScan.setFbAccountName(fbAccountName);
        } catch (Throwable throwable) {
        } finally {
            WebDriverRunner.getWebDriver().quit();
        }
        responseData.setData(accountScan);
        responseData.setStatus(ResponseData.SUCCESS);
        return responseData;
    }

    @RequestMapping(value = "/check_allow_create_group.api")
    @ResponseBody
    public ResponseData checkAllowCreateGroup(@RequestParam("fbGroupId") String fbGroupId) {
        ResponseData responseData = new ResponseData();
        FbGroup fromDb = fbGroupService.findOneByFbGroupId(fbGroupId);
        responseData.setStatus(ResponseData.SUCCESS);
        if (fromDb != null) {
            responseData.setData("exist");
        } else {
            responseData.setData("notExist");
        }
        return responseData;
    }
}
