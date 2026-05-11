package vn.yotel.jobsearch247.cms.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import vn.yotel.jobsearch247.cms.helper.AccountCustomerHelper;
import vn.yotel.jobsearch247.cms.model.AccountCustomerBase;
import vn.yotel.jobsearch247.core.jpa.CustomerServicePackage;
import vn.yotel.jobsearch247.core.service.CustomerInfoService;
import vn.yotel.jobsearch247.core.service.CustomerServicePackageService;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(value = "/account-customer")
public class AccountCustomerController {

    @Autowired
    private CustomerInfoService customerInfoService;

    @Autowired
    private CustomerServicePackageService customerServicePackageService;

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public String listAccountCustomer(Model model, Pageable pageable) {
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
        Page<Object[]> page = customerInfoService.findAccountCustomer(null, _pageable);
        List<AccountCustomerBase> accountCustomerBaseList = AccountCustomerHelper.parseAccountCustomer(page.getContent());
        final Page<AccountCustomerBase> accountCustomerBasePage = new PageImpl<>(accountCustomerBaseList, pageable, page.getTotalElements());
        List<CustomerServicePackage> customerServicePackageList = customerServicePackageService.findAll();
        for (AccountCustomerBase accountCustomerBase : accountCustomerBaseList) {
            accountCustomerBase.setAccountType("Free");
            for (CustomerServicePackage customerServicePackage : customerServicePackageList) {
                BigInteger userId = accountCustomerBase.getUserId();
                Long customerUserId = customerServicePackage.getCustomerUserId();
                if (customerUserId.equals(Long.valueOf(String.valueOf(userId)))) {
                    accountCustomerBase.setAccountType("Vip");
                }
            }
        }
        model.addAttribute("accountCustomerPage", accountCustomerBasePage);
        return "AccountCustomer/list";
    }

    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public String search(Model model, @ModelAttribute(value = "phone_number") String phoneNumber, Pageable pageable) {
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
        if (phoneNumber.isEmpty()) phoneNumber = null;
        Page<Object[]> page = customerInfoService.findAccountCustomer(phoneNumber, _pageable);
        List<AccountCustomerBase> accountCustomerBaseList = AccountCustomerHelper.parseAccountCustomer(page.getContent());
        final Page<AccountCustomerBase> accountCustomerBasePage = new PageImpl<>(accountCustomerBaseList, pageable, page.getTotalElements());
        List<CustomerServicePackage> customerServicePackageList = customerServicePackageService.findAll();
        for (AccountCustomerBase accountCustomerBase : accountCustomerBaseList) {
            accountCustomerBase.setAccountType("Free");
            for (CustomerServicePackage customerServicePackage : customerServicePackageList) {
                BigInteger userId = accountCustomerBase.getUserId();
                Long customerUserId = customerServicePackage.getCustomerUserId();
                if (customerUserId.equals(Long.valueOf(String.valueOf(userId)))) {
                    accountCustomerBase.setAccountType("Vip");
                }
            }
        }
        model.addAttribute("phone_number", phoneNumber);
        model.addAttribute("accountCustomerPage", accountCustomerBasePage);
        return "AccountCustomer/list";
    }


}
