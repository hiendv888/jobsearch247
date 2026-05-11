package vn.yotel.jobsearch247.cms.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.joda.time.Hours;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.admin.jpa.AuthUser;
import vn.yotel.admin.service.AuthUserService;
import vn.yotel.jobsearch247.cms.helper.PartnerFGPHelper;
import vn.yotel.jobsearch247.cms.helper.PartnerHelper;
import vn.yotel.jobsearch247.cms.model.PartnerBase;
import vn.yotel.jobsearch247.cms.model.PartnerFGPBase;
import vn.yotel.jobsearch247.core.jpa.PartnerFbGroupPost;
import vn.yotel.jobsearch247.core.model.BaseChoice;
import vn.yotel.jobsearch247.core.service.PartnerFGPService;

import java.math.BigInteger;
import java.security.Principal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(value = "/ctv")
@Slf4j
public class PartnerFBGroupPostController {

    @Autowired
    private PartnerFGPService partnerFGPService;

    @Autowired
    private AuthUserService authUserService;

    @RequestMapping( value = "/", method = RequestMethod.GET)
    public String listJobPartner( @RequestParam(value = "from_date", required = false) String _fromDate,
                                  @RequestParam(value = "to_date", required = false) String _toDate,
                                  Model model, Pageable pageable, Principal principal) {
        try{
            AuthUser user = authUserService.findByUsername(principal.getName());
            List<Long> userRoleIds = this.authUserService.findRolesByUserId(user.getId());
            boolean isAdmin = false;
            for (int i = 0; i < userRoleIds.size(); i++) {
                if (userRoleIds.get(i) == 1 || userRoleIds.get(i) == 2) isAdmin = true;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // định dạng ngày tháng năm
            SimpleDateFormat sdf1 = new SimpleDateFormat("dd/MM/yyyy"); // định dạng ngày tháng năm
            Date date = new Date();
            Date fromDate;
            Date toDate;
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 00);
            calendar.set(Calendar.SECOND, 00);
            calendar.set(Calendar.MILLISECOND, 01);
            try {
                fromDate = sdf.parse(_fromDate + " 00:00:01" );
                toDate = sdf.parse(_toDate + " 23:59:59");
            } catch (Exception ex) {
                toDate = date;
                fromDate = calendar.getTime();
                _toDate = sdf1.format(toDate);
                _fromDate = sdf1.format(fromDate);
            }
            model.addAttribute("from_date", _fromDate);
            model.addAttribute("to_date", _toDate);
            List<Object[]> PartnerList = null;
            if (isAdmin) {
                PartnerList = partnerFGPService.getPagePartner(fromDate, toDate, null);
            } else {
                PartnerList = partnerFGPService.getPagePartner(fromDate, toDate, user.getId());
            }
            List<PartnerBase> partnerList = PartnerHelper.parsePartner(PartnerList);
            model.addAttribute("partnerList", partnerList);
            return "partnerfgp/list";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }

    }

    @RequestMapping(value = "/list/{id}", method = RequestMethod.GET)
    public String listPartner( @PathVariable(name = "id") BigInteger id,
            @RequestParam(value = "from_date", required = false) String _fromDate,
            @RequestParam(value = "to_date", required = false) String _toDate,
            Model model, Pageable pageable) {
        try{
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy"); // định dạng ngày tháng năm
            Date fromDate;
            Date toDate;
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 00);
            calendar.set(Calendar.SECOND, 01);
            try {
                fromDate = sdf.parse(_fromDate);
                toDate = sdf.parse(_toDate);
            } catch (Exception ex) {
                toDate = date;
                fromDate = calendar.getTime();
                _toDate = sdf.format(date);
                _fromDate = sdf.format(fromDate);
            }
            model.addAttribute("par_id", id);
            model.addAttribute("from_date", _fromDate);
            model.addAttribute("to_date", _toDate);
            Integer status = null;
            model.addAttribute("status", status);

            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]>   PartnerFGPPage = partnerFGPService.getPagePartnerFGP(fromDate, toDate, Long.valueOf(String.valueOf(id)), null, status, _pageable);
            List<PartnerFGPBase> PartnerFGPPageList = PartnerFGPHelper.parseFbGroupPost(PartnerFGPPage.getContent());
            final Page<PartnerFGPBase> page = new PageImpl<>(PartnerFGPPageList, pageable, PartnerFGPPage.getTotalElements());
            model.addAttribute("partnerFGPPage", page);
            return "partnerfgp/detail";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }

    }

    @RequestMapping(value = "/{id}/search", method = RequestMethod.GET)
    public String search(@PathVariable(name = "id") BigInteger id,
                         @RequestParam(value = "from_date", required = false) String _fromDate,
                         @RequestParam(value = "to_date", required = false) String _toDate,
                         @RequestParam(value = "status", required = false) Integer status,
                         @RequestParam(value = "post_id", required = false) String postId,
                         Model model, Pageable pageable) {
        try{
            Date date = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // định dạng ngày tháng năm
            Date fromDate;
            Date toDate;
            try {
                fromDate = sdf.parse(_fromDate + " 00:00:00");
                toDate = sdf.parse(_toDate + " 23:59:59");
            } catch (Exception ex) {
                fromDate = toDate = date;
                _fromDate = _toDate = sdf.format(date);
            }
            model.addAttribute("par_id", id);
            model.addAttribute("from_date", _fromDate);
            model.addAttribute("to_date", _toDate);
            model.addAttribute("status", status);
            model.addAttribute("post_id", postId);
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> PartnerFGPPage = null;

            Long fbPostId = null;
            if (!postId.equals("")) {
                fbPostId = Long.valueOf(String.valueOf(postId));
            }
            PartnerFGPPage = partnerFGPService.getPagePartnerFGP(fromDate, toDate, Long.valueOf(String.valueOf(id)), fbPostId, status, _pageable);
            List<PartnerFGPBase> PartnerFGPPageList = PartnerFGPHelper.parseFbGroupPost(PartnerFGPPage.getContent());
            final Page<PartnerFGPBase> page = new PageImpl<>(PartnerFGPPageList, pageable, PartnerFGPPage.getTotalElements());
            model.addAttribute("partnerFGPPage", page);
            return "partnerfgp/detail";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }

    }


    @RequestMapping(value = "/user", method = RequestMethod.GET)
    @ResponseBody
    public List<BaseChoice> getListLocationProvince() {
        try{
            List<BaseChoice> baseChoiceList = partnerFGPService.getListUserRoleForChoices((long) 3);
            return baseChoiceList;
        }catch (Exception e){
            log.error("", e);
            throw e;
        }

    }

    @RequestMapping(value = "/update", method = RequestMethod.GET)
    @ResponseBody
    public String updateStateJob(@RequestParam("status") Integer status,
                                 @RequestParam("id") Long id
    ) {
        try{
            PartnerFbGroupPost fbGroupPost = partnerFGPService.findOne(id);
            fbGroupPost.setStatus(status);
            partnerFGPService.update(fbGroupPost);
            return "success";
        }catch (Exception e){
            log.error("", e);
            return "500";
        }

    }
}
