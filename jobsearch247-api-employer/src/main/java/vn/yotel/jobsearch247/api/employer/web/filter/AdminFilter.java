package vn.yotel.jobsearch247.api.employer.web.filter;


import lombok.extern.slf4j.Slf4j;
import vn.yotel.jobsearch247.api.employer.web.common.util.IpUtil;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
public class AdminFilter implements Filter {
    private boolean isAllowedAccessIp(String[] ipLimitedList, String remoteAddress) {
        for (String ipLimited : ipLimitedList) {
            if (ipLimited.equals(remoteAddress)) {
                return true;
            }
        }
        return false;
    }

    private final String[] ADMIN_IP_LIMITED_LIST = {"210.211.99.47", "210.211.99.48", "210.211.99.52", "127.0.0.1"};

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void destroy() {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        String remoteAddress = IpUtil.getIp(servletRequest);
        RequestWrapper request = new RequestWrapper((HttpServletRequest) servletRequest);
        boolean isVerifyIpSuccess = isAllowedAccessIp(ADMIN_IP_LIMITED_LIST, remoteAddress);
        if (!isVerifyIpSuccess) {
            log.error("--- Require register: ip {}, request data {} not permission!", remoteAddress, request.getBody());
            HttpServletResponse httpServletResponse = (HttpServletResponse) servletResponse;
            httpServletResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        filterChain.doFilter(request, servletResponse);
    }
}
