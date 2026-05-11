package vn.yotel.jobsearch247.api.employer.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.conextFacade.AuthenticationFacade;
import vn.yotel.jobsearch247.api.employer.web.constant.Constant;
import vn.yotel.jobsearch247.api.employer.web.helper.CustomerServicePackageHelper;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.model.CustomerServicePackageDetail;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.api.employer.web.requestDto.CustomerInfoDto;
import vn.yotel.jobsearch247.api.employer.web.service.AuthEmployerService;
import vn.yotel.jobsearch247.core.jpa.CustomerInfo;
import vn.yotel.jobsearch247.core.service.CustomerInfoService;
import vn.yotel.jobsearch247.core.service.CustomerServicePackageService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/customer")
@Slf4j
public class CustomerController {
    @Autowired
    private AuthenticationFacade authenticationFacade;

    @Autowired
    private AuthEmployerService authEmployerService;

    @Autowired
    private CustomerInfoService customerInfoService;

    @Autowired
    private CustomerServicePackageService customerServicePackageService;

    @RequestMapping(value = "/profile/get-info", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> getUserInfo() {
        Map<String, Object> dataResponse = new HashMap<>();
        try {
            if (!authenticationFacade.getName().isPresent()) {
                return RestResponseBuilder.buildAuthDeny(null);
            }
            AuthEmployer authUser = authEmployerService.findByUsername(authenticationFacade.getName().get());
            if (authUser == null) {
                return RestResponseBuilder.buildAuthDeny(null);
            }
            CustomerInfo customerInfo = customerInfoService.findByUserId(authUser.getId());
            dataResponse.put("customerInfo", customerInfo);
            return RestResponseBuilder.buildSuccess(dataResponse);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @RequestMapping(value = "/profile/update-info", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> updateUserInfo(@RequestBody CustomerInfoDto customerInfoDto) {
        try {
            Map<String, String> dataResponse = new HashMap<>();
            Pattern pattern = Pattern.compile(Constant.REGEX_EMAIL, Pattern.CASE_INSENSITIVE);
            String email = customerInfoDto.getEmail();
            if (!StringUtils.isEmpty(email) && !pattern.matcher(email).matches()) {
                dataResponse.put("email", "Email sai định dạng ");
                return RestResponseBuilder.buildValidError(dataResponse);
            }
            if (!authenticationFacade.getName().isPresent()) {
                return RestResponseBuilder.buildAuthDeny(null);
            }
            AuthEmployer authUser = authEmployerService.findByUsername(authenticationFacade.getName().get());
            if (authUser == null) {
                return RestResponseBuilder.buildAuthDeny(null);
            }
            CustomerInfo customerInfo = customerInfoService.findByUserId(authUser.getId());
            if (customerInfo == null) {
                customerInfo = new CustomerInfo();
                customerInfo.setUserId(authUser.getId());
                customerInfo.setPhoneNumber(authUser.getUsername());
                log.warn("Cant find customer infor for user id {}", authUser.getId());
            }
            if (!StringUtils.isEmpty(email) && !email.equals(customerInfo.getEmail()) &&
                    customerInfoService.findByEmail(email) != null) {
                dataResponse.put("email", "Email đã tồn tại");
                return RestResponseBuilder.buildValidError(dataResponse);
            }
            BeanUtils.copyProperties(customerInfoDto, customerInfo);
            customerInfoService.update(customerInfo);
            return RestResponseBuilder.buildSuccess(null);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @RequestMapping(value = "/profile/get-service-package", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> getServicePackage() {
        try {
            if (!authenticationFacade.getName().isPresent()) {
                return RestResponseBuilder.buildAuthDeny(null);
            }
            AuthEmployer authUser = authEmployerService.findByUsername(authenticationFacade.getName().get());
            if (authUser == null) {
                return RestResponseBuilder.buildAuthDeny(null);
            }
            List<Object[]> customerServicePackages = customerServicePackageService.
                    getListByCustomerUserIdAndStatus(authUser.getId(), null);
            List<CustomerServicePackageDetail> servicePackageDetails = CustomerServicePackageHelper.
                    parseToListDetail(customerServicePackages);
            return RestResponseBuilder.buildSuccess(servicePackageDetails);
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}
