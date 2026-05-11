package vn.yotel.jobsearch247.nlp.web.controller;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import lombok.extern.slf4j.Slf4j;
import vn.yotel.thread.ManageableThread;
import vn.yotel.thread.ThreadManager;
import vn.yotel.thread.domain.ThreadSearchModel;

/**
 * author hungtv
 * date 09/12/2019
 * cấu hình tham số gửi tin
 */
@Controller
@RequestMapping(value = "/param")
@Slf4j
public class ParamController {
    public static final Gson GSON_ALL = new GsonBuilder().serializeNulls().create();
    @Resource
    ThreadManager threadManager;

    @RequestMapping(value = {"/config_network_allow_send_sms.html"}, method = {RequestMethod.GET, RequestMethod.POST})
    @PreAuthorize(value = "hasAnyAuthority('ROLE_ADMIN')")
    public String listThreads(Model model, HttpServletRequest request,
                              @RequestParam(value = "displayName", defaultValue = "") String displayName) {
        if (Strings.isNullOrEmpty(displayName) && request.getMethod().equalsIgnoreCase("GET")) {
            ThreadSearchModel threadSearch = (ThreadSearchModel) request.getSession().getAttribute("threadSearch");
            if (threadSearch != null) {
                displayName = threadSearch.getDisplayName();
            } else {
                displayName = "";
            }
        }
        Collection<ManageableThread> collect = threadManager.getThreadList().values();
        List<ManageableThread> list = new ArrayList<ManageableThread>(collect);
        Collections.sort(list, new Comparator<ManageableThread>() {
            @Override
            public int compare(ManageableThread thread1, ManageableThread thread2) {
                return (thread1.getOrder() - thread2.getOrder());
            }
        });
        List<ManageableThread> displayThreadList = new ArrayList<>();
        for (ManageableThread manageableThread : list) {
            if (!Strings.isNullOrEmpty(displayName)) {
                if (manageableThread.getName().contains(displayName)
                        || manageableThread.getId().contains(displayName)) {
                    displayThreadList.add(manageableThread);
                }
            } else {
                displayThreadList.add(manageableThread);
            }
        }
        ThreadSearchModel threadSearch = new ThreadSearchModel();
        threadSearch.setDisplayName(displayName);
        model.addAttribute("threadSearch", threadSearch);
        model.addAttribute("threads", displayThreadList);
        model.addAttribute("haMode", threadManager.getServerMode());
        request.getSession().setAttribute("threadSearch", threadSearch);
        return "param/config_network_allow_send_sms";
    }

    @PreAuthorize(value = "hasAnyAuthority('ROLE_ADMIN')")
    @RequestMapping(value = {"/{id}/start.html"})
    public String allowNetworkSendSms(Model model, @PathVariable(value = "id") String threadId) throws InterruptedException {
        boolean oldStatus = threadManager.getThread(threadId).getStatus();
        threadManager.startThread(threadId);
        while (threadManager.getThread(threadId).getStatus() == oldStatus) {
            Thread.sleep(200);
        }
        return "redirect:/param/config_network_allow_send_sms.html";
    }

    @PreAuthorize(value = "hasAnyAuthority('ROLE_ADMIN')")
    @RequestMapping(value = {"/{id}/stop.html"})
    public String notAllowNetworkSendSms(Model model, @PathVariable(value = "id") String threadId) throws InterruptedException {
        boolean oldStatus = threadManager.getThread(threadId).getStatus();
        threadManager.stopThread(threadId);
        while (threadManager.getThread(threadId).getStatus() == oldStatus) {
            Thread.sleep(200);
        }
        return "redirect:/param/config_network_allow_send_sms.html";
    }

    @PreAuthorize(value = "hasAnyAuthority('ROLE_ADMIN')")
    @RequestMapping(value = {"/start_thread"})
    @ResponseBody
    public String startThread(Model model, @RequestParam("id") String threadId) throws InterruptedException {
        boolean oldStatus = threadManager.getThread(threadId).getStatus();
        threadManager.startThread(threadId);
        while (threadManager.getThread(threadId).getStatus() == oldStatus) {
            Thread.sleep(200);
        }
        return "success!";
    }

    @PreAuthorize(value = "hasAnyAuthority('ROLE_ADMIN')")
    @RequestMapping(value = {"/stop_thread"})
    @ResponseBody
    public String stopThread(Model model, @RequestParam("id") String threadId) throws InterruptedException {
        boolean oldStatus = threadManager.getThread(threadId).getStatus();
        threadManager.stopThread(threadId);
        while (threadManager.getThread(threadId).getStatus() == oldStatus) {
            Thread.sleep(200);
        }
        return "success!";
    }

}
