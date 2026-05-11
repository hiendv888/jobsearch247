package vn.yotel.jobsearch247.api.employer.web.controller.admin;

import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import vn.yotel.jobsearch247.api.employer.web.common.util.RestResponseBuilder;
import vn.yotel.jobsearch247.api.employer.web.constant.Constant;
import vn.yotel.jobsearch247.api.employer.web.enums.UserRoleEnum;
import vn.yotel.jobsearch247.api.employer.web.enums.UserStatusEnum;
import vn.yotel.jobsearch247.api.employer.web.jpa.AuthEmployer;
import vn.yotel.jobsearch247.api.employer.web.jpa.EmployerRole;
import vn.yotel.jobsearch247.api.employer.web.jpa.OAuthEmployerAccessToken;
import vn.yotel.jobsearch247.api.employer.web.model.ResponseData;
import vn.yotel.jobsearch247.api.employer.web.service.AuthEmployerService;
import vn.yotel.jobsearch247.api.employer.web.service.EmployerRoleService;
import vn.yotel.jobsearch247.api.employer.web.service.OAuthEmployerAccessTokenService;
import vn.yotel.jobsearch247.core.helper.ServicePackageHelper;
import vn.yotel.jobsearch247.core.jpa.*;
import vn.yotel.jobsearch247.core.model.*;
import vn.yotel.jobsearch247.core.service.*;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/admin")
@Slf4j
public class AdminAuthController {
    @Value("${app.setting.service_package.multi}")
    private boolean isMultiServicePackage;

    @Value("${durtaion_use.when.pay.pending.hours}")
    Integer durationHoursWhenPending;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CustomerRequireService customerRequireService;

    @Autowired
    private ServicePackageService servicePackageService;

    @Autowired
    private ServicePackageTransactionService servicePackageTransactionService;

    @Autowired
    private CustomerServicePackageService customerServicePackageService;

    @Autowired
    private AuthEmployerService authEmployerService;

    @Autowired
    private CustomerInfoService customerInfoService;

    @Autowired
    private EmployerRoleService employerRoleService;

    @Autowired
    private PaymentTransactionService paymentTransactionService;

    @Autowired
    private OAuthEmployerAccessTokenService oAuthEmployerAccessTokenService;

    private CustomerServicePackage prepareNew(Date firstRegister, Long userId, Long servicePackageId) {
        CustomerServicePackage customerServicePackage = new CustomerServicePackage();
        customerServicePackage.setFirstRegister(firstRegister);
        customerServicePackage.setCustomerUserId(userId);
        customerServicePackage.setServicePackageId(servicePackageId);
        return customerServicePackage;
    }

    private void saveCustomerServiceMulti(Long userId, Long servicePackageId, Integer durationHours,
                                          boolean isPayWaiting, boolean isSetToPayWaiting) {
        Calendar servicePackageExpired = Calendar.getInstance();
        Date now = new Date();
        CustomerServicePackage customerServicePackage = customerServicePackageService.
                findByCustomerUserIdAndServicePackageId(userId, servicePackageId);
        Boolean isNotExist = customerServicePackage == null;
        if (isNotExist) {
            customerServicePackage = prepareNew(now, userId, servicePackageId);
        }
        customerServicePackage.setLastRegister(now);

        Date expiredTime = customerServicePackage.getExpiredTime();
        if (expiredTime != null && expiredTime.compareTo(now) > 0) {
            servicePackageExpired.setTime(expiredTime);
        }
        int plusHours;
        if (isSetToPayWaiting) {
            plusHours = durationHoursWhenPending;
        } else if (isPayWaiting) {
            plusHours = durationHours - durationHoursWhenPending;
        } else {
            plusHours = durationHours;
        }
        servicePackageExpired.add(Calendar.HOUR_OF_DAY, plusHours);
        customerServicePackage.setExpiredTime(servicePackageExpired.getTime());
        customerServicePackage.setStatus(CustomerServicePackage.Status.ACTIVE.value());
        if (isNotExist) {
            customerServicePackageService.create(customerServicePackage);
        } else {
            customerServicePackageService.update(customerServicePackage);
        }
    }

    private void saveCustomerServiceSingle(Long userId, Long servicePackageId, Integer durationHours,
                                           boolean isPayWaiting, boolean isSetToPayWaiting) {
        List<Long> listIdToUpdateToInActive = new ArrayList<>();
        Calendar servicePackageExpired = Calendar.getInstance();
        Date now = new Date();
        CustomerServicePackage customerServicePackage = null;
        boolean isNotExist;
        List<CustomerServicePackage> customerServicePackages =
                customerServicePackageService.findBy(userId, null, CustomerServicePackage.Status.ACTIVE.value());
        for (CustomerServicePackage customerServicePackageElement : customerServicePackages) {
            if (customerServicePackageElement.getServicePackageId().equals(servicePackageId)) {
                customerServicePackage = customerServicePackageElement;
            } else {
                listIdToUpdateToInActive.add(customerServicePackageElement.getId());
            }
        }
        isNotExist = customerServicePackage == null;
        if (isNotExist) {
            customerServicePackage = prepareNew(now, userId, servicePackageId);
        }
        customerServicePackage.setLastRegister(now);

        Date expiredTime = customerServicePackage.getExpiredTime();
        if (expiredTime != null && expiredTime.compareTo(now) > 0) {
            servicePackageExpired.setTime(expiredTime);
        }
        servicePackageExpired.add(Calendar.HOUR_OF_DAY, isPayWaiting ? durationHours - durationHoursWhenPending : durationHours);
        customerServicePackage.setExpiredTime(servicePackageExpired.getTime());
        customerServicePackage.setStatus(CustomerServicePackage.Status.ACTIVE.value());
        if (isNotExist) {
            customerServicePackageService.create(customerServicePackage);
        } else {
            customerServicePackageService.update(customerServicePackage);
        }
        customerServicePackageService.updateStatus(listIdToUpdateToInActive, CustomerServicePackage.Status.INACTIVE.value());
    }

    private void saveCustomerService(Long userId, Long servicePackageId, Integer durationHours, boolean isPayWaiting, boolean isSetToPayWaiting) {
        if (isMultiServicePackage) {
            saveCustomerServiceMulti(userId, servicePackageId, durationHours, isPayWaiting, isSetToPayWaiting);
        } else {
            saveCustomerServiceSingle(userId, servicePackageId, durationHours, isPayWaiting, isSetToPayWaiting);
        }
    }

    private AuthEmployer createNewUser(String userName, String fullName) {
        List<EmployerRole> roles = new ArrayList<>();
        AuthEmployer authEmployer = new AuthEmployer();
        EmployerRole employerRole = employerRoleService.findOne(UserRoleEnum.ROLE_EMPLOYER.id());
        roles.add(employerRole);
        Date createdDate = new DateTime().toDate();
        String salt = "5876695f8e4e1811";
        String encryptPassword = passwordEncoder.encode(userName);
        authEmployer.setCreatedDate(createdDate);
        authEmployer.setModifiedDate(null);
        authEmployer.setUserName(userName);
        authEmployer.setSalt(salt);
        authEmployer.setPassword(encryptPassword);
        authEmployer.setStatus(UserStatusEnum.ACTIVE.value());
        authEmployer.setAuthEmployerRoles(roles);

        authEmployerService.create(authEmployer);
        CustomerInfo customerInfo = new CustomerInfo();
        customerInfo.setPhoneNumber(userName);
        customerInfo.setUserId(authEmployer.getId());
        customerInfo.setFullName(fullName);
        customerInfoService.create(customerInfo);

        return authEmployer;
    }

    @Transactional
    @RequestMapping(value = "/real-register", method = {RequestMethod.POST})
    public ResponseEntity<ResponseData> approveRequireRegister(@RequestBody RealRegisterDto realRegisterDto) {
        try {
            Long requireId = realRegisterDto.getRegisterRequireId();
            String handlerUser = realRegisterDto.getHandlerUser();
            CustomerRequire.Status finishedStatus = CustomerRequire.Status.FINISHED;
            CustomerRequire.Status payWaitingStatus = CustomerRequire.Status.PAY_WAITING;
            Integer resultCodeSuccess = CustomerRequire.ResultCode.SUCCESS.value();
            Integer resultCodeErrorSystem = CustomerRequire.ResultCode.ERROR_SYSTEM.value();
            boolean isSetToPayWaiting = realRegisterDto.getPayStatus() == CustomerRequire.Status.PAY_WAITING;

            if (requireId == null || StringUtils.isEmpty(handlerUser)) {
                return RestResponseBuilder.buildValidError("Id yêu cầu hoặc user trống ");
            }
            CustomerRequire customerRequire = customerRequireService.findOne(requireId);
            if (customerRequire == null) {
                String error = String.format("ERROR : Không tìm thấy request register với id %s", requireId);
                return RestResponseBuilder.buildValidError(error);
            }
            if (customerRequire.getStatus().compareTo(finishedStatus.value()) == 0) {
                String error = "ERROR : Request đã hoàn thành ";
                return RestResponseBuilder.buildValidError(error);
            }

            // create user if does't have account
            boolean isCreateNewUser = customerRequire.getCustomerUserId() == null;
            customerRequire.setFinishedTime(new Date());
            customerRequire.setHandlerUser(handlerUser);
            AuthEmployer authEmployer = null;

            if (isCreateNewUser) {
                String userName = customerRequire.getPhoneNumber();
                Pattern pattern = Pattern.compile(Constant.REGEX_PHONE, Pattern.CASE_INSENSITIVE);
                if (!pattern.matcher(userName).matches()) {
                    String error = String.format("ERROR : Username %s sai định dạng", userName);
                    customerRequire.setStatus(finishedStatus.value());
                    customerRequire.setResultCode(resultCodeErrorSystem);
                    customerRequire.setResultInfo(error);
                    customerRequireService.update(customerRequire);
                    return RestResponseBuilder.buildValidError(error);
                }

                userName = userName.trim().toLowerCase();
                if (authEmployerService.findByUsername(userName) != null) {
                    String error = String.format("ERROR : Username %S đã tồn tại", userName);
                    customerRequire.setStatus(finishedStatus.value());
                    customerRequire.setResultCode(resultCodeErrorSystem);
                    customerRequire.setResultInfo(error);
                    customerRequireService.update(customerRequire);
                    return RestResponseBuilder.buildValidError(error);
                }
                authEmployer = createNewUser(userName, customerRequire.getFullName());
            }

            boolean isPayWaiting = customerRequire.getStatus().compareTo(CustomerRequire.Status.PAY_WAITING.value()) == 0;
            ObjectMapper objectMapper = new ObjectMapper();
            CustomerRequireRegisterData registerData = objectMapper.readValue(customerRequire.getRequireData(), CustomerRequireRegisterData.class);
            Long servicePackageId = registerData.getServicePackageId();
            String servicePackageCode = registerData.getServicePackageCode();
            Integer duration = registerData.getDuration();
            Integer durationHours = null;
            ServicePackageItem servicePackageItem = null;
            Integer payment = registerData.getPayment();
            Integer totalPrice;
            List<ServicePackageDurationType> servicePackageDurationTypes = ServicePackageHelper.getListDurationType(true);
            for (ServicePackageDurationType servicePackageDurationType : servicePackageDurationTypes) {
                if (servicePackageDurationType.getNumber().compareTo(duration) == 0) {
                    durationHours = servicePackageDurationType.getHours();
                    break;
                }
            }
            if (durationHours == null) {
                String error = "ERROR : Không tìm thấy thời lượng gói đăng ký trên config hệ thống";
                customerRequire.setStatus(finishedStatus.value());
                customerRequire.setResultCode(resultCodeErrorSystem);
                customerRequire.setResultInfo(error);
                return RestResponseBuilder.buildValidError(error);
            }

            if (isSetToPayWaiting && durationHoursWhenPending > durationHours) {
                String error = "ERROR : Thời lượng dùng thử trên hệ thống phải nhỏ hơn thời lượng gói đăng ký";
                customerRequire.setStatus(finishedStatus.value());
                customerRequire.setResultCode(resultCodeErrorSystem);
                customerRequire.setResultInfo(error);
                return RestResponseBuilder.buildValidError(error);
            }

            List<ServicePackage> servicePackageList = servicePackageService.findByStatus(ServicePackage.Status.ACTIVE.value());
            if (servicePackageId != null && servicePackageCode != null) {
                servicePackageItem = ServicePackageHelper.filterByServicePackageIdAndCode(servicePackageList, servicePackageId, servicePackageCode);
            }
            if (servicePackageItem == null) {
                String error = "ERROR : Không tìm thấy thông tin gói dịch vụ trên hệ thống";
                customerRequire.setStatus(finishedStatus.value());
                customerRequire.setResultCode(resultCodeErrorSystem);
                customerRequire.setResultInfo(error);
                return RestResponseBuilder.buildValidError(error);
            }
            totalPrice = servicePackageItem.getTotalPrice();
            if (payment == null || payment.compareTo(totalPrice) != 0) {
                String error = String.format("ERROR : Giá gói không khớp với trên hệ thống: %s", totalPrice);
                customerRequire.setStatus(finishedStatus.value());
                customerRequire.setResultCode(resultCodeErrorSystem);
                customerRequire.setResultInfo(error);
                return RestResponseBuilder.buildValidError(error);
            }
            Integer price = registerData.getPrice();
            Long userId = isCreateNewUser ? authEmployer.getId() : customerRequire.getCustomerUserId();
            String phoneNumber = customerRequire.getPhoneNumber();
            ServicePackage servicePackage;
            if (StringUtils.isEmpty(servicePackageCode) || price == null || price.equals(0)) {
                String error = "ERROR : Thông tin đăng ký không đầy đủ";
                customerRequire.setStatus(finishedStatus.value());
                customerRequire.setResultCode(resultCodeErrorSystem);
                customerRequire.setResultInfo(error);
                return RestResponseBuilder.buildValidError(error);
            }
            servicePackage = servicePackageService.findOne(servicePackageId);

            if (servicePackage == null) {
                String error = String.format("ERROR : không tìm thấy service package với id: %s", servicePackageId);
                customerRequire.setStatus(finishedStatus.value());
                customerRequire.setResultCode(resultCodeErrorSystem);
                customerRequire.setResultInfo(error);
                return RestResponseBuilder.buildValidError(error);
            }

            // save customer service
            saveCustomerService(userId, servicePackageId, durationHours, isPayWaiting, isSetToPayWaiting);

            //save service package transaction
            ServicePackageTransaction servicePackageTransaction = new ServicePackageTransaction();
            servicePackageTransaction.setRequireCode(customerRequire.getRequireCode());
            servicePackageTransaction.setPhoneNumber(phoneNumber);
            servicePackageTransaction.setLocationName(servicePackage.getLocationName());
            servicePackageTransaction.setServicePackageCode(servicePackageCode);
            servicePackageTransaction.setDurationHours(isSetToPayWaiting ? durationHoursWhenPending : durationHours);
            servicePackageTransaction.setType(isSetToPayWaiting ?
                    ServicePackageTransaction.Type.PAY_WAITING.value() : ServicePackageTransaction.Type.REAL.value());
            servicePackageTransaction.setUserCreated(handlerUser);
            servicePackageTransactionService.create(servicePackageTransaction);

            // save payment transaction
            if (!isSetToPayWaiting) {
                PaymentTransaction paymentTransaction = new PaymentTransaction();
                paymentTransaction.setPhoneNumber(phoneNumber);
                paymentTransaction.setLocationName(servicePackage.getLocationName());
                paymentTransaction.setServicePackageCode(servicePackageCode);
                paymentTransaction.setServicePackageCost(totalPrice);
                paymentTransactionService.create(paymentTransaction);
            }

            customerRequire.setStatus(isSetToPayWaiting ? payWaitingStatus.value() : finishedStatus.value());
            customerRequire.setResultCode(resultCodeSuccess);
            String successMessage = isCreateNewUser ?
                    "SUCCESS: Tạo tài khoản và đăng ký dịch vụ thành công" : "SUCCESS: Đăng ký dịch vụ thành công";
            customerRequire.setResultInfo(successMessage);
            customerRequireService.update(customerRequire);
            return RestResponseBuilder.buildSuccess(successMessage);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError("ERROR: Lỗi hệ thống");
        }
    }

    @Transactional
    @RequestMapping(value = "/try-register", method = {RequestMethod.POST})
    public ResponseEntity<ResponseData> tryRegister(@RequestBody TryRegisterDto tryRegisterDto) {
        try {
            String userName = tryRegisterDto.getPhoneNumber();
            String servicePackageCode;
            Long servicePackageId;
            String locationName;
            ServicePackageTransaction.Type tryType = ServicePackageTransaction.Type.TRY;
            Long userId;
            Pattern pattern = Pattern.compile(Constant.REGEX_PHONE, Pattern.CASE_INSENSITIVE);
            if (!pattern.matcher(userName).matches()) {
                String error = String.format("ERROR : Username %s sai định dạng", userName);
                return RestResponseBuilder.buildValidError(error);
            }

            //tạm bỏ qua validate
            String handlerUser = tryRegisterDto.getHandlerUser();
            servicePackageCode = tryRegisterDto.getServicePackageCode();
            servicePackageId = tryRegisterDto.getServicePackageId();
            locationName = servicePackageService.findById(servicePackageId).getLocationName();
            Integer durationHours = ServicePackage.TryDurationType.valueOf(servicePackageCode).getHours();

            // create user if does't have account
            userName = userName.trim().toLowerCase();
            AuthEmployer authEmployer;
            authEmployer = authEmployerService.findByUsername(userName);
            boolean isCreateNewUser = authEmployer == null;
            if (isCreateNewUser) {
                authEmployer = createNewUser(userName, null);
            }
            userId = authEmployer.getId();

            //save customer service
            saveCustomerService(userId, servicePackageId, durationHours, false, false);

            //save customer service transaction
            ServicePackageTransaction servicePackageTransaction = new ServicePackageTransaction();
            servicePackageTransaction.setPhoneNumber(userName);
            servicePackageTransaction.setLocationName(locationName);
            servicePackageTransaction.setServicePackageCode(servicePackageCode);
            servicePackageTransaction.setDurationHours(durationHours);
            servicePackageTransaction.setType(tryType.value());
            servicePackageTransaction.setUserCreated(handlerUser);
            servicePackageTransactionService.create(servicePackageTransaction);

            String successMessage = isCreateNewUser ?
                    "SUCCESS: Tạo tài khoản và đăng ký dịch vụ thành công" : "SUCCESS: Đăng ký dịch vụ thành công";
            return RestResponseBuilder.buildSuccess(successMessage);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError("ERROR: Lỗi hệ thống");
        }
    }

    @Transactional
    @RequestMapping(value = "/reset-password", method = {RequestMethod.POST})
    public ResponseEntity<ResponseData> resetPassword(@RequestParam String username) {
        try {
            AuthEmployer authEmployer = authEmployerService.findByUsername(username);
            if (authEmployer == null) {
                return RestResponseBuilder.buildValidError(String.format("Không tìm thấy tài khoản với userName: %s", username));
            }

            List<OAuthEmployerAccessToken> oAuthEmployerAccessTokens = oAuthEmployerAccessTokenService.findByUserName(username);
            for (OAuthEmployerAccessToken oAuthEmployerAccessToken : oAuthEmployerAccessTokens) {
                oAuthEmployerAccessTokenService.delete(oAuthEmployerAccessToken);
            }

            String newEncodedPassword = passwordEncoder.encode(username);
            authEmployer.setPassword(newEncodedPassword);
            authEmployerService.update(authEmployer);
            return RestResponseBuilder.buildSuccess(null);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }

    @Transactional
    @RequestMapping(value = "/change-account-status", method = {RequestMethod.POST})
    public ResponseEntity<ResponseData> changeAccountStatus(@RequestParam String username, @RequestParam String status) {
        try {
            AuthEmployer authEmployer = authEmployerService.findByUsername(username);
            if (authEmployer == null) {
                return RestResponseBuilder.buildValidError(String.format("Không tìm thấy tài khoản với userName: %s", username));
            }

            UserStatusEnum userStatusEnum = Enums.getIfPresent(UserStatusEnum.class, status).orNull();
            if (userStatusEnum == null) {
                return RestResponseBuilder.buildValidError(String.format("Không tìm thấy status enum %s", status));
            }
            if(userStatusEnum == UserStatusEnum.INACTIVE) {
                List<OAuthEmployerAccessToken> oAuthEmployerAccessTokens = oAuthEmployerAccessTokenService.findByUserName(username);
                for (OAuthEmployerAccessToken oAuthEmployerAccessToken : oAuthEmployerAccessTokens) {
                    oAuthEmployerAccessTokenService.delete(oAuthEmployerAccessToken);
                }
            }
            authEmployer.setStatus(userStatusEnum.value());
            authEmployerService.update(authEmployer);
            return RestResponseBuilder.buildSuccess(null);
        } catch (Exception ex) {
            log.error("", ex);
            return RestResponseBuilder.buildRuntimeError(null);
        }
    }
}