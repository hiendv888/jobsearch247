package vn.yotel.jobsearch247.cms.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import vn.yotel.jobsearch247.cms.helper.ServicePackageTransactionHelper;
import vn.yotel.jobsearch247.cms.model.ServicePackageTransactionBase;
import vn.yotel.jobsearch247.core.jpa.ServicePackageTransaction;
import vn.yotel.jobsearch247.core.service.ServicePackageTransactionService;

import org.springframework.data.domain.Pageable;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping(value = "/service-package-transaction")
public class ServicePackageTransactionController {

    @Autowired
    private ServicePackageTransactionService spts;

    @RequestMapping ( value = "/list", method = RequestMethod.GET)
    public String list ( @RequestParam(value = "from_date", required = false) String _fromDate,
                         @RequestParam(value = "to_date", required = false) String _toDate,
                         Model model, Pageable pageable) {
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
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
            Page<Object[]> sptPage = spts.getPage(fromDate, toDate, null, null, null, _pageable);
        List<ServicePackageTransactionBase> sptBaseList = ServicePackageTransactionHelper.parseServicePackageTransaction(sptPage.getContent());
        final Page<ServicePackageTransactionBase> page = new PageImpl<>(sptBaseList, pageable, sptPage.getTotalElements());
        model.addAttribute("sptPage", page);
        return "ServicePackageTransaction/list";
    }

    @RequestMapping ( value = "/search", method = RequestMethod.GET)
    public String search ( @RequestParam(value = "from_date", required = false) String _fromDate,
                         @RequestParam(value = "to_date", required = false) String _toDate,
                         @RequestParam(value = "phone_number", required = false) String phoneNumber,
                         @RequestParam(value = "code", required = false) String code,
                         @RequestParam(value = "location_name", required = false) String locationName,
                         Model model, Pageable pageable) {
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
        model.addAttribute("phone_number", phoneNumber);
        model.addAttribute("code", code);
        model.addAttribute("location_name", locationName);
        if ( code.equals("") ) code = null;
        if ( locationName.equals("")) locationName = null;
        if ( phoneNumber.equals("") ) phoneNumber = null;
        Pageable _pageable = new PageRequest(pageable.getPageNumber(), pageable.getPageSize(), null);
        Page<Object[]> sptPage = spts.getPage(fromDate, toDate, phoneNumber, code, locationName, _pageable);
        List<ServicePackageTransactionBase> sptBaseList = ServicePackageTransactionHelper.parseServicePackageTransaction(sptPage.getContent());
        final Page<ServicePackageTransactionBase> page = new PageImpl<>(sptBaseList, pageable, sptPage.getTotalElements());
        model.addAttribute("sptPage", page);
        return "ServicePackageTransaction/list";
    }
}
