package vn.yotel.jobsearch247.cms.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.jobsearch247.core.service.ThreadManagerService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.Date;

@Controller
@RequestMapping(value = "/fb_account")
public class FbAccountScanController {
    Logger logger = LoggerFactory.getLogger(FbAccountScanController.class);

    @Resource
    private FbAccountScanService fbAccountScanService;

    @Resource
    ThreadManagerService threadManagerService;

    @RequestMapping("/fb_account_list.html")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public String listFbAccount(Model model, HttpSession session, HttpServletRequest request, Pageable pageable,
                                @ModelAttribute("fbAccountSearchingForm") @Valid FbAccountScan searchModel) {
        logger.info("listing Fb account ...");

        model.addAttribute("fbAccountSearchingForm", searchModel);

        Sort sort = new Sort(new Sort.Order[]{new Sort.Order(Sort.Direction.DESC, "createdDate")});
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<FbAccountScan> page = fbAccountScanService.getPage(searchModel.getFbAccountId(), searchModel.getFbUserName(), searchModel.getType(), searchModel.getStatus(), _pageable);
        model.addAttribute("page", page);

        return "fb_account/fb_account_list";
    }

    @RequestMapping(value = "/fb_account_add.html", method = RequestMethod.GET)
    public String fbAccountAddShow(Model model) {
        model.addAttribute("fbAccountScan", new FbAccountScan());
        return "fb_account/fb_account_add";
    }

    @RequestMapping(value = "/fb_account_add.html", method = RequestMethod.POST)
    public String fbAccountAdd(@ModelAttribute("fbAccountSearchingForm") @Valid FbAccountScan fbAccountScan) {
        fbAccountScan.setCreatedDate(new Date());
        fbAccountScan.setUpdatedAt(new Date());
        if (fbAccountScan.getStatus() == FbAccountScan.Status.ACTIVE.value()) {
            fbAccountScan.setLastActive(new Date());
        }
        fbAccountScanService.create(fbAccountScan);
        logger.debug("created account " + fbAccountScan.getFbAccountId());

        if (fbAccountScan.getStatus() == FbAccountScan.Status.ACTIVE.value()) {
            threadManagerService.pubsubHzEnableThreadScanPostByAccount(fbAccountScan.getFbAccountId().toString());
        }

        return "redirect:/fb_account/fb_account_list.html";
    }

    @RequestMapping(value = "/check_acc_exist.api")
    @ResponseBody
    public boolean checkAccExist(@RequestParam("fbAccountId") Long fbAccountId) {
        FbAccountScan fbAccountScan = fbAccountScanService.findOneByFbAccountId(fbAccountId);
        if (fbAccountScan != null) {
            return true;
        }
        return false;
    }

    @RequestMapping(value = {"/{id}/fb_account_update.html"}, method = {RequestMethod.GET})
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public String updateFbAccountShow(Model model, @PathVariable Long id) {
        FbAccountScan fbAccountScan = fbAccountScanService.findOne(id);
        model.addAttribute("fbAccountScan", fbAccountScan);

        return "fb_account/fb_account_update";
    }

    @RequestMapping(value = "/fb_account_update.html", method = RequestMethod.POST)
    public String updateFbAccount(@ModelAttribute("fbAccountSearchingForm") @Valid FbAccountScan fbAccountScan) {
        FbAccountScan fbAccountScanDb = fbAccountScanService.findOne(fbAccountScan.getId());
        fbAccountScanDb.setFbAccountId(fbAccountScan.getFbAccountId());
//        fbAccountScanDb.setFbAccountName(fbAccountScan.getFbAccountName());
//        fbAccountScanDb.setFbUserName(fbAccountScan.getFbUserName());
        fbAccountScanDb.setFbPassword(fbAccountScan.getFbPassword());
        fbAccountScanDb.setType(fbAccountScan.getType());
        fbAccountScanDb.setGroup(fbAccountScan.getGroup());
        Integer oldStatus = fbAccountScanDb.getStatus();
        fbAccountScanDb.setStatus(fbAccountScan.getStatus());
        fbAccountScanDb.setNodeId(fbAccountScan.getNodeId());
        fbAccountScanDb.setKey2FA(fbAccountScan.getKey2FA());
        fbAccountScanDb.setCookies(fbAccountScan.getCookies());
        fbAccountScanDb.setUserAgent(fbAccountScan.getUserAgent());
        fbAccountScanDb.setUpdatedAt(new Date());
        if (fbAccountScanDb.getStatus() != fbAccountScan.getStatus()
            && fbAccountScan.getStatus() != FbAccountScan.Status.ACTIVE.value()
        ) {
            fbAccountScanDb.setLastActive(new Date());
        }

        fbAccountScanService.update(fbAccountScanDb);

        if (oldStatus != fbAccountScan.getStatus()
                && fbAccountScan.getStatus() == FbAccountScan.Status.ACTIVE.value()) {
            threadManagerService.pubsubHzEnableThreadScanPostByAccount(fbAccountScan.getFbAccountId().toString());
        } else if (fbAccountScan.getStatus() == FbAccountScan.Status.INACTIVE.value()) {
            threadManagerService.pubsubHzDisableThreadScanPostByAccount(fbAccountScan.getFbAccountId().toString());
        }

        return "redirect:/fb_account/fb_account_list.html";
    }

    @RequestMapping(value = "/isBan/{id}", method = {RequestMethod.GET})
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public String updateStatus(Model model, @PathVariable Long id) {
        FbAccountScan fbAccountScanDb = fbAccountScanService.findOne(id);
        fbAccountScanDb.setStatus(3);
        fbAccountScanDb.setUpdatedAt(new Date());
        fbAccountScanService.update(fbAccountScanDb);
        return "redirect:/fb_account/fb_account_list.html";
    }

    @RequestMapping(value = "/update_status.api", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public String update_status(@RequestParam("status") Integer status,
                                @RequestParam("id") Long id
    ) {
        FbAccountScan fbAccountScan = fbAccountScanService.findOne(id);
        if (status != fbAccountScan.getStatus()) {
            fbAccountScan.setUpdatedAt(new Date());
            fbAccountScan.setStatus(status);
            if (status == FbAccountScan.Status.INACTIVE.value()) {
                fbAccountScan.setLastActive(new Date());
            }
            fbAccountScanService.update(fbAccountScan);

            if (fbAccountScan.getStatus() == FbAccountScan.Status.ACTIVE.value()) {
                threadManagerService.pubsubHzEnableThreadScanPostByAccount(fbAccountScan.getFbAccountId().toString());
            } else if (fbAccountScan.getStatus() == FbAccountScan.Status.INACTIVE.value()) {
                threadManagerService.pubsubHzDisableThreadScanPostByAccount(fbAccountScan.getFbAccountId().toString());
            }
        }

        return "success";
    }
}
