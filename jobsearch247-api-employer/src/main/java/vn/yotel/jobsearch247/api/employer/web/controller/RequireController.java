package vn.yotel.jobsearch247.api.employer.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.api.employer.web.common.util.IpUtil;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.conextFacade.AuthenticationFacade;
import vn.yotel.jobsearch247.api.employer.web.constant.Constant;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.api.employer.web.requestDto.CustomerRequireRegisterDto;
import vn.yotel.jobsearch247.api.employer.web.service.AuthEmployerService;
import vn.yotel.jobsearch247.core.jpa.Captcha;
import vn.yotel.jobsearch247.core.jpa.CustomerRequire;
import vn.yotel.jobsearch247.core.model.CustomerRequireRegisterData;
import vn.yotel.jobsearch247.core.service.CaptchaService;
import vn.yotel.jobsearch247.core.service.CustomerRequireService;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/require")
@Slf4j
public class RequireController {
    @Autowired
    private AuthenticationFacade authenticationFacade;

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Autowired
    private AuthEmployerService authEmployerService;

    @Autowired
    private CustomerRequireService customerRequireService;

    @Autowired
    private CaptchaService captchaService;


    @RequestMapping(value = "/register/add", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> requireRegister(@RequestBody CustomerRequireRegisterDto customerRequireRegisterDto) {
        try {
            Map<String, String> responseData = new HashMap();
            CustomerRequireRegisterData customerRequireRegisterData = new CustomerRequireRegisterData();
            ObjectMapper objectMapper = new ObjectMapper();
            CustomerRequireRegisterDto.RequireData customerRequireData = customerRequireRegisterDto.getRequireData();
            Long servicePackageId = customerRequireData.getServicePackageId();
            Integer locationId = customerRequireData.getLocationId();
            Integer price = customerRequireData.getPrice();

            // start validate

//            if (locationId == null || price == null || servicePackageId == null || locationId == null) {
//                return RestResponseBuilder.buildValidError("Valid input error");
//            }
//            ServicePackage servicePackage = servicePackageService.findOne(servicePackageId);
//            if (servicePackage == null || !(
//                    ServicePackage.Status.ACTIVE.value().compareTo(servicePackage.getStatus()) == 0 &&
//                            locationId.compareTo(servicePackage.getLocationId()) == 0 &&
//                            price.compareTo(servicePackage.getPrice()) == 0)) {
//                return RestResponseBuilder.buildValidError("Dữ liệu gói cước đã được cập nhật, vui lòng tải lại trang");
//            }

            Long captchaId = customerRequireData.getCaptchaId();
            String captchaImgName = customerRequireData.getCaptchaImgName();
            String captchaValue = customerRequireData.getCaptchaValue();
            Captcha captcha = captchaService.findOne(captchaId);
            if (!(captcha != null && captchaImgName.equals(captcha.getImageName()) && captchaValue.equals(captcha.getValue()))) {
                responseData.put("captchaValue", "Mã bảo vệ không đúng");
                return RestResponseBuilder.buildValidError(responseData);
            }

            String requireCode;
            log.info("Start generate customer require code for id {}", captchaId);
            do {
                requireCode = RandomStringUtils.randomAlphanumeric(4).toUpperCase();
            } while (customerRequireService.findByRequireCode(requireCode) != null);
            log.info("Finish generate customer require code for id {}", captchaId);

            CustomerRequire customerRequire = new CustomerRequire();
            BeanUtils.copyProperties(customerRequireRegisterDto, customerRequire);
            authenticationFacade.getName().ifPresent(name -> {
                AuthEmployer currUser = authEmployerService.findByUsername(name);
                customerRequire.setCustomerUserId(currUser.getId());
            });
            Optional<String> userName = authenticationFacade.getName();
            if (userName.isPresent()) {
                AuthEmployer currUser = authEmployerService.findByUsername(userName.get());
                if (currUser == null) {
                    String error = "Không tìm thấy user theo session";
                    log.error("", error);
                    return RestResponseBuilder.buildValidError(error);
                }
                customerRequire.setCustomerUserId(currUser.getId());
                customerRequire.setPhoneNumber(currUser.getUsername());
            } else {
                String phoneNumber = customerRequire.getPhoneNumber();
                if (StringUtils.isEmpty(phoneNumber)) {
                    return RestResponseBuilder.buildValidError("Số điện thoại trống");
                }
                AuthEmployer existedUser = authEmployerService.findByUsername(phoneNumber);
                if (existedUser != null) {
                    responseData.put("phoneNumber", "Số điện thoại đã được đăng ký, mời nhập số khác");
                    return RestResponseBuilder.buildValidError(responseData);
                }
            }
            //end validate

            customerRequire.setCreatorType(CustomerRequire.CreatorType.CUSTOMER.value());
            customerRequire.setIp(httpServletRequest.getRemoteAddr());
            customerRequire.setRequireCode(requireCode);
            BeanUtils.copyProperties(customerRequireData, customerRequireRegisterData);
            customerRequire.setRequireData(objectMapper.writeValueAsString(customerRequireRegisterData));
            customerRequireService.create(customerRequire);
            responseData.put("requireCode", requireCode);
            return RestResponseBuilder.buildSuccess(responseData);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @RequestMapping(value = "/support", method = RequestMethod.POST)
    public ResponseEntity<ResponseData> requireSupport(@RequestParam("phoneNumber") String phoneNumber) {
        try {
            Map<String, Object> responseMap = new HashMap<>();
            Pattern pattern = Pattern.compile(Constant.REGEX_PHONE, Pattern.CASE_INSENSITIVE);

            //validate
            if (!pattern.matcher(phoneNumber).matches()) {
                responseMap.put("username", "Số điện thoại không đúng định dạng");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            List<Integer> listStatusProcessing = new ArrayList<>();
            listStatusProcessing.add(CustomerRequire.Status.PENDING.value());
            listStatusProcessing.add(CustomerRequire.Status.PROCESSING.value());
            List<CustomerRequire> customerRequireProcessingList = customerRequireService.findByPhoneNumberAndStatus(phoneNumber, listStatusProcessing);
            if (!CollectionUtils.isEmpty(customerRequireProcessingList)) {
                responseMap.put("errorMessage", "Yêu cầu của bạn đang được xử lý, xin chờ");
                return RestResponseBuilder.buildValidError(responseMap);
            }
            //end validate

            CustomerRequire customerRequire = new CustomerRequire();
            customerRequire.setRequireType(CustomerRequire.RequireType.SUPPORT.value());
            customerRequire.setCreatorType(CustomerRequire.CreatorType.CUSTOMER.value());
            customerRequire.setPhoneNumber(phoneNumber);
            customerRequire.setIp(IpUtil.getIp(httpServletRequest));

            authenticationFacade.getName().ifPresent(name -> {
                AuthEmployer currUser = authEmployerService.findByUsername(name);
                customerRequire.setCustomerUserId(currUser.getId());
            });
            customerRequireService.create(customerRequire);
            return RestResponseBuilder.buildSuccess(null);
        } catch (Exception ex) {
            log.error("", ex);
            ex.printStackTrace();
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}
