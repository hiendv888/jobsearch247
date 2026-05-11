package vn.yotel.jobsearch247.cms.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.cms.helper.AccountCustomerHelper;
import vn.yotel.jobsearch247.cms.helper.CustomerServicePackageHelper;
import vn.yotel.jobsearch247.cms.model.AccountCustomerBase;
import vn.yotel.jobsearch247.cms.model.CustomerServicePackageBase;
import vn.yotel.jobsearch247.core.service.CustomerServicePackageService;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(value = "/customer-service-package")
public class CustomerServicePackageController {

    @Autowired
    private CustomerServicePackageService customerServicePackageService;

//    @RequestMapping(value = "/list", method = RequestMethod.GET)
//    public String list (Model model,  Pageable pageable) {
//        Date date = new Date();
//        SimpleDateFormat sdfHasTime = new SimpleDateFormat("dd/MM/yyyy"); // định dạng ngày tháng năm
//        Date fromDate;
//        Date toDate;
//        Calendar calendar = Calendar.getInstance();
//        toDate = calendar.getTime();
//        String toDateStr = sdfHasTime.format(toDate);
//        calendar.add(Calendar.DATE, -12);
//        calendar.set(Calendar.HOUR, -12);
//        calendar.set(Calendar.MINUTE, 0);
//        calendar.set(Calendar.SECOND, 0);
//        fromDate = calendar.getTime();
//        String fromDateStr = sdfHasTime.format(fromDate);
//        model.addAttribute("from_date", fromDateStr);
//        model.addAttribute("to_date", toDateStr);
//        Calendar calendar1 = Calendar.getInstance();
//        calendar1.add(Calendar.DATE, +2);
//        Date setDate = calendar1.getTime();
//        Timestamp fromDate1 = new Timestamp(fromDate.getTime());
//        Timestamp toDate1 = new Timestamp(toDate.getTime());
//        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
//        Page<Object[]> page = customerServicePackageService.findPage(fromDate1, toDate1, null,  null, _pageable);
//        List<CustomerServicePackageBase> customerServicePackageBaseList = CustomerServicePackageHelper.parseCustomerServicePackage(page.getContent());
//        for ( CustomerServicePackageBase customerServicePackageBase: customerServicePackageBaseList) {
//            int x = customerServicePackageBase.getExpiredTime().compareTo(setDate);
//            int y = customerServicePackageBase.getExpiredTime().compareTo(date);
//            if ( y > 0 && x > 0) {
//                customerServicePackageBase.setStatus("Chưa hết hạn");
//            }
//            else if ( y > 0 && x < 0 ) {
//                customerServicePackageBase.setStatus("Sắp hết hạn");
//            } else {
//                customerServicePackageBase.setStatus("Đã hết hạn");
//            }
//        }
//        final Page<CustomerServicePackageBase> customerServicePackageBasePage = new PageImpl<>(customerServicePackageBaseList, pageable, page.getTotalElements());
//        model.addAttribute("customerSPPage", customerServicePackageBasePage);
//        return "CustomerServicePackage/list";
//    }
//
//    @RequestMapping(value = "/search", method = RequestMethod.GET)
//    public String search (Model model, Pageable pageable,
//                          @RequestParam(value = "from_date", required = false) String _fromDate,
//                          @RequestParam(value = "to_date", required = false) String _toDate,
//                          @ModelAttribute(name = "phone_number") String phoneNumber) {
//        Date date = new Date();
//        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss"); // định dạng ngày tháng năm
//        Date fromDate;
//        Date toDate;
//        try {
//            fromDate = sdf.parse(_fromDate + " 00:00:00");
//            toDate = sdf.parse(_toDate + " 23:59:59");
//        } catch (Exception ex) {
//            fromDate = toDate = date;
//            _fromDate = _toDate = sdf.format(date);
//        }
//        model.addAttribute("from_date", _fromDate);
//        model.addAttribute("to_date", _toDate);
//        Calendar calendar1 = Calendar.getInstance();
//        calendar1.add(Calendar.DATE, +1);
//        Date setDate = calendar1.getTime();
//        if ( phoneNumber.isEmpty() ){
//            phoneNumber = null;
//        } else {
//            phoneNumber = phoneNumber.replaceAll("\\s", "");
//        }
//        Timestamp fromDate1 = new Timestamp(fromDate.getTime());
//        Timestamp toDate1 = new Timestamp(toDate.getTime());
//        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
//        Page<Object[]> page = customerServicePackageService.findPage(fromDate1, toDate1, phoneNumber,  null, _pageable);
//        List<CustomerServicePackageBase> customerServicePackageBaseList = CustomerServicePackageHelper.parseCustomerServicePackage(page.getContent());
//        for ( CustomerServicePackageBase customerServicePackageBase: customerServicePackageBaseList) {
//            int x = customerServicePackageBase.getExpiredTime().compareTo(setDate);
//            int y = customerServicePackageBase.getExpiredTime().compareTo(date);
//            if ( y > 0 && x > 0) {
//                customerServicePackageBase.setStatus("Chưa hết hạn");
//            }
//            else if ( y > 0 && x < 0 ) {
//                customerServicePackageBase.setStatus("Sắp hết hạn");
//            } else {
//                customerServicePackageBase.setStatus("Đã hết hạn");
//            }
//        }
//        final Page<CustomerServicePackageBase> customerServicePackageBasePage = new PageImpl<>(customerServicePackageBaseList, pageable, page.getTotalElements());
//        model.addAttribute("customerSPPage", customerServicePackageBasePage);
//        model.addAttribute("phone_number", phoneNumber);
//        return "CustomerServicePackage/list";
//    }

    @RequestMapping(value = "/show/{userId}", method = RequestMethod.GET)
    public String searchByPhoneNumber (Model model, @PathVariable(name = "userId") Long userId, Pageable pageable) {
        Date date = new Date();
        Calendar calendar1 = Calendar.getInstance();
        calendar1.add(Calendar.DATE, +1);
        Date setDate = calendar1.getTime();
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
        Page<Object[]> page = customerServicePackageService.findByUserId(userId, _pageable);
        List<CustomerServicePackageBase> customerServicePackageBaseList = CustomerServicePackageHelper.parseCustomerServicePackage(page.getContent());
        for ( CustomerServicePackageBase customerServicePackageBase: customerServicePackageBaseList) {
            int x = customerServicePackageBase.getExpiredTime().compareTo(setDate);
            int y = customerServicePackageBase.getExpiredTime().compareTo(date);
            if ( y > 0 && x > 0) {
                customerServicePackageBase.setStatus("Chưa hết hạn");
            }
            else if ( y > 0 && x < 0 ) {
                customerServicePackageBase.setStatus("Sắp hết hạn");
            } else {
                customerServicePackageBase.setStatus("Đã hết hạn");
            }
        }
        final Page<CustomerServicePackageBase> customerServicePackageBasePage = new PageImpl<>(customerServicePackageBaseList, pageable, page.getTotalElements());
        model.addAttribute("customerSPPage", customerServicePackageBasePage);
        return "CustomerServicePackage/list";
    }
}
