package vn.yotel.jobsearch247.cms.web.controller.customer_care;

import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import vn.yotel.admin.service.AuthUserService;
import vn.yotel.jobsearch247.cms.ConextFacade.AuthenticationFacade;
import vn.yotel.jobsearch247.cms.enums.RestResponseEnum;
import vn.yotel.jobsearch247.cms.model.ResponseData;
import vn.yotel.jobsearch247.core.helper.ServicePackageHelper;
import vn.yotel.jobsearch247.core.jpa.CustomerRequire;
import vn.yotel.jobsearch247.core.jpa.ServicePackage;
import vn.yotel.jobsearch247.core.model.*;
import vn.yotel.jobsearch247.core.service.CustomerRequireService;
import vn.yotel.jobsearch247.core.service.ServicePackageService;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Slf4j
@Controller
public class RequireRegisterController {
    @Autowired
    private AuthenticationFacade authenticationFacade;

    @Autowired
    private CustomerRequireService customerRequireService;

    @Autowired
    private ServicePackageService servicePackageService;

    @Autowired
    private AuthUserService authUserService;

    @Value("${api.employer.host}")
    String apiEmployerHost;

    @Value("${api.employer.path.register.real}")
    String apiEmployerPathRegisterReal;

    @Value("${api.employer.path.register.try}")
    String apiEmployerPathRegisterTry;

    @Value("${durtaion_use.when.pay.pending.number}")
    Integer durationNumberWhenPending;

    @Value("${durtaion_use.when.pay.pending.unit}")
    String durationUnitWhenPending;

    @Value("${durtaion_use.when.pay.pending.hours}")
    Integer durationHoursWhenPending;

    private final SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy");

    @RequestMapping("customer-care/request-register")
    public String getPage(Model model, Pageable pageable,
                          @RequestParam(value = "requireCode", required = false) String requireCode,
                          @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                          @RequestParam(value = "ip", required = false) String ip,
                          @RequestParam(value = "status", required = false) String status,
                          @RequestParam(value = "fromDate", required = false) String fromDate,
                          @RequestParam(value = "toDate", required = false) String toDate) {
        Calendar calendar = Calendar.getInstance();
        Date fromDateObj;
        Date toDateObj;
        Integer statusObj;
        if ("".equals(requireCode)) {
            requireCode = null;
        }
        if ("".equals(phoneNumber)) {
            phoneNumber = null;
        }
        if ("".equals(ip)) {
            ip = null;
        }
        try {
            fromDateObj = df.parse(fromDate);
            toDateObj = df.parse(toDate);
            statusObj = Integer.parseInt(status);
        } catch (Exception ex) {
            fromDateObj = new Date();
            toDateObj = new Date();
            fromDate = df.format(fromDateObj);
            toDate = df.format(toDateObj);
            statusObj = CustomerRequire.Status.PENDING.value();
            status = CustomerRequire.Status.PENDING.value().toString();
        }
        calendar.setTime(fromDateObj);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        fromDateObj = calendar.getTime();

        calendar.setTime(toDateObj);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.SECOND, 999);
        toDateObj = calendar.getTime();

        try {
            Sort sort = new Sort(Sort.Direction.DESC, "createdTime");
            Pageable _pageable = new PageRequest(pageable.getPageNumber(), 20, sort);
            Page<CustomerRequire> requireRegisterPage = customerRequireService.getPage(
                    _pageable, CustomerRequire.RequireType.REGISTER.value(),
                    requireCode, phoneNumber, ip, statusObj, fromDateObj, toDateObj);
            model.addAttribute("page", requireRegisterPage);
            model.addAttribute("requireCode", requireCode);
            model.addAttribute("phoneNumber", phoneNumber);
            model.addAttribute("ip", ip);
            model.addAttribute("status", status);
            model.addAttribute("fromDate", fromDate);
            model.addAttribute("toDate", toDate);
            return "customer_care/list_register";
        } catch (Exception ex) {
            log.error("", ex);
            return "500";
        }
    }

    @RequestMapping(value = "/customer-care/request-register/{id}", method = RequestMethod.GET)
    public String detail(Model model, @PathVariable("id") Long id) {
        try {

            CustomerRequire customerRequire = customerRequireService.findOne(id);
            CustomerRequireRegisterData registerData = null;
            if (customerRequire == null) {
                return "404";
            }
            boolean isCreateNewUser = customerRequire.getCustomerUserId() == null;
            boolean isVerifyNewUser = false;
            ServicePackageItem servicePackageItem = null;
            String registerDataStr = customerRequire.getRequireData();
            if (!StringUtils.isEmpty(registerDataStr)) {
                ObjectMapper objectMapper = new ObjectMapper();
                registerData = objectMapper.readValue(registerDataStr, CustomerRequireRegisterData.class);
                Long servicePackageId = registerData.getServicePackageId();
                String servicePackageCode = registerData.getServicePackageCode();
                List<ServicePackage> servicePackageList = servicePackageService.findByStatus(ServicePackage.Status.ACTIVE.value());
                if (servicePackageId != null && servicePackageCode != null) {
                    servicePackageItem = ServicePackageHelper.filterByServicePackageIdAndCode(servicePackageList, servicePackageId, servicePackageCode);
                }
            }
            if (isCreateNewUser && authUserService.findByUsername(customerRequire.getPhoneNumber()) == null) {
                isVerifyNewUser = true;
            }
            model.addAttribute("servicePackageRequire", registerData);
            model.addAttribute("durationWhenPendingStr", durationNumberWhenPending + " " + durationUnitWhenPending);
            model.addAttribute("servicePackageVerify", servicePackageItem);
            model.addAttribute("customerRequire", customerRequire);
            model.addAttribute("isCreateNewUser", isCreateNewUser);
            model.addAttribute("isVerifyNewUser", isVerifyNewUser);
            return "customer_care/register_real";
        } catch (Exception ex) {
            log.error("", ex);
            return "500";
        }
    }

    @RequestMapping(value = "/customer-care/request-register/{id}/approve")
    public String approve(@PathVariable(value = "id") Long id,
                          @RequestParam("isPayWaiting") boolean isPayWaiting) {
        try {
            String registerEmployerApi = apiEmployerHost + apiEmployerPathRegisterReal;
            RealRegisterDto realRegisterDto = new RealRegisterDto();
            realRegisterDto.setRegisterRequireId(id);
            realRegisterDto.setHandlerUser(authenticationFacade.getName().orElse(null));
            realRegisterDto.setPayStatus(isPayWaiting ? CustomerRequire.Status.PAY_WAITING : CustomerRequire.Status.FINISHED);
            ObjectMapper objectMapper = new ObjectMapper();

            String body = objectMapper.writeValueAsString(realRegisterDto);
            String response = Jsoup.connect(registerEmployerApi).timeout(300000).method(Connection.Method.POST)
                    .ignoreContentType(true).header("Content-Type", "application/json").header("accept", "application/json").
                            requestBody(body).execute().body();
            ResponseData responseData = objectMapper.readValue(response, ResponseData.class);
            if (responseData.getReturnCode().compareTo(RestResponseEnum.SUCCESS.returnCode()) != 0) {
                log.error("register service package error, requireId:  {}, response: {}", id, responseData);
                return "500";
            }
            return "redirect:/customer-care/request-register/" + id;
        } catch (Exception ex) {
            log.error("", ex);
            return "500";
        }
    }

    @RequestMapping(value = "/customer-care/try", method = RequestMethod.GET)
    public String registerTry(Model model) {
        try {
            List<ServicePackageDurationType> servicePackageDurationTypes = ServicePackageHelper.getListDurationType(false);
            List<ServicePackage> servicePackages = servicePackageService.findByStatus(ServicePackage.Status.ACTIVE.value());
            model.addAttribute("durationTypes", servicePackageDurationTypes);
            model.addAttribute("servicePackages", servicePackages);

            return "customer_care/register_try";
        } catch (Exception ex) {
            log.error("", ex);
            return "500";
        }
    }

    @RequestMapping(value = "/customer-care/try", method = RequestMethod.POST)
    @ResponseBody
    public String registerTry(@RequestBody TryRegisterDto tryRegisterDto) {
        try {
            String registerEmployerApi = apiEmployerHost + apiEmployerPathRegisterTry;
            tryRegisterDto.setHandlerUser(authenticationFacade.getName().orElse(null));
            ObjectMapper objectMapper = new ObjectMapper();

            String body = objectMapper.writeValueAsString(tryRegisterDto);
            String response = Jsoup.connect(registerEmployerApi).timeout(300000).method(Connection.Method.POST)
                    .ignoreContentType(true).header("Content-Type", "application/json").header("accept", "application/json").
                            requestBody(body).execute().body();
            ResponseData responseData = objectMapper.readValue(response, ResponseData.class);
            if (responseData.getReturnCode().compareTo(RestResponseEnum.SUCCESS.returnCode()) != 0) {
                log.error("register service package error, phone number:  {}, response: {}", tryRegisterDto.getPhoneNumber(), responseData);
                return "0";
            }
            return responseData.getData();
        } catch (Exception ex) {
            log.error("", ex);
            return "-1";
        }
    }


    @RequestMapping(value = "/customer-care/request-register/{id}/reject", method = RequestMethod.GET)
    public String reject(@PathVariable(value = "id") Long id, @RequestParam("reason") String reason) {
        try {
            if (id == null || StringUtils.isEmpty(reason)) {
                return "500";
            }
            CustomerRequire customerRequire = customerRequireService.findOne(id);
            if (customerRequire == null) {
                return "404";
            }

            customerRequire.setHandlerUser(authenticationFacade.getName().orElse(null));
            customerRequire.setStatus(CustomerRequire.Status.FINISHED.value());
            customerRequire.setResultCode(CustomerRequire.ResultCode.ERROR_CUSTOMER.value());
            customerRequire.setResultInfo("ERROR: " + reason);
            customerRequire.setFinishedTime(new Date());
            customerRequireService.update(customerRequire);
            return "redirect:/customer-care/request-register/" + id;
        } catch (Exception ex) {
            log.error("", ex);
            return "500";
        }
    }
}
