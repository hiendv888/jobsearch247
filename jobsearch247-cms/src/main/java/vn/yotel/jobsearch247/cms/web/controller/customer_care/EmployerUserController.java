package vn.yotel.jobsearch247.cms.web.controller.customer_care;

import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.jsoup.Connection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.yotel.jobsearch247.cms.enums.RestApiReturnCode;
import vn.yotel.jobsearch247.cms.enums.RestResponseEnum;
import vn.yotel.jobsearch247.cms.model.ResponseData;
import vn.yotel.jobsearch247.cms.util.JsoupUtil;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping(value = "/employer-user")
public class EmployerUserController {
    @Value("${api.employer.host}")
    String apiEmployerHost;

    @Value("${api.employer.path.reset_password}")
    String apiEmployerPathResetPassword;

    @Value("${api.employer.path.change_account_status}")
    String apiEmployerPathChangeAccountStatus;

    @RequestMapping(value = "/reset-password", method = RequestMethod.POST)
    public String resetPassword(@RequestParam String username) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("username", username);
            String resetPasswordApi = apiEmployerHost + apiEmployerPathResetPassword;

            String response = JsoupUtil.connect(resetPasswordApi, params, Connection.Method.POST).execute().body();
            ObjectMapper objectMapper = new ObjectMapper();
            ResponseData responseData = objectMapper.readValue(response, ResponseData.class);
            if (responseData.getReturnCode().compareTo(RestResponseEnum.SUCCESS.returnCode()) != 0) {
                log.error("register service package error (phone number:  {}), response: {}", username, responseData);
                return RestApiReturnCode.SYSTEM_ERROR.value();
            }

            return RestApiReturnCode.SUCCESS.value();
        } catch (Exception ex) {
            log.error("", ex);
            return RestApiReturnCode.SYSTEM_ERROR.value();
        }
    }

    @RequestMapping(value = "/change-account-status", method = RequestMethod.POST)
    public String changeAccountStatus(@RequestParam String username, @RequestParam String status) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("username", username);
            params.put("status", status);
            String changeAccountStatusApi = apiEmployerHost + apiEmployerPathChangeAccountStatus;

            String response = JsoupUtil.connect(changeAccountStatusApi, params, Connection.Method.POST).execute().body();
            ObjectMapper objectMapper = new ObjectMapper();
            ResponseData responseData = objectMapper.readValue(response, ResponseData.class);

            if (responseData.getReturnCode().compareTo(RestResponseEnum.SUCCESS.returnCode()) != 0) {
                log.error("register service package error (phone number:  {}, status: {}), response: {}", username, responseData);
                return RestApiReturnCode.SYSTEM_ERROR.value();
            }
            return RestApiReturnCode.SUCCESS.value();
        } catch (Exception ex) {
            log.error("", ex);
            return RestApiReturnCode.SYSTEM_ERROR.value();
        }
    }
}
