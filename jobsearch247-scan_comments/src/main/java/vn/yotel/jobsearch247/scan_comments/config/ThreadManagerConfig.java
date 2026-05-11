package vn.yotel.jobsearch247.scan_comments.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.*;
import vn.yotel.commons.context.AppContext;
import vn.yotel.thread.ThreadManager;

import javax.annotation.Resource;
import java.util.List;

/**
 *
 */
@Configuration
@Profile("FootballGame")
public class ThreadManagerConfig {

	@Value("#{'${threadmanager.configfiles}'.split(',')}")
	private List<String> threadConfigFiles;

	@Value("${threadmanager.server_mode}")
	private String serverMode;

//	@Resource
//	FbAccountScanService fbAccountScanService;

	@Bean(name = "threadManager", initMethod = "startManager", destroyMethod = "stopManager")
	@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
	@Primary
	public ThreadManager threadManager() {
		ThreadManager threadManager = new ThreadManager(threadConfigFiles);
		threadManager.setServerMode(serverMode);
		return threadManager;
	}

	@Resource
	ThreadManager threadManager;

	@Resource
	AppContext appContext;

//	@PostConstruct
//	private void createProcessScanComments() {
//		ThreadConfigs threadConfigs = new ThreadConfigs();
//
//		List<FbAccountScan> listAllFbAccountActive = fbAccountScanService.getAllAccountActive();
//
//		for (FbAccountScan fbAccountScan : listAllFbAccountActive) {
//			String threadId = "ProcessScanComments-" + fbAccountScan.getFbAccountId() + "-" + fbAccountScan.getFbUserName();
//			String threadName = "ProcessScanComments-" + fbAccountScan.getFbAccountId() + "-" + fbAccountScan.getFbUserName();
//			String className = "vn.yotel.jobsearch247.scan_comments.thread.ProcessScanComments";
//			boolean autoStart = true;
//			int delayTime = 30;
//
//			JSONObject params = new JSONObject();
//			params.put("fbAccountId", fbAccountScan.getFbAccountId());
//			params.put("fbUserName", fbAccountScan.getFbUserName());
//			params.put("fbPassword", fbAccountScan.getFbPassword());
//
//			int order = 1;
//			boolean enabled = true;
//
//			ThreadConfig threadConfig = new ThreadConfig();
//			threadConfig.setId(threadId);
//			threadConfig.setName(threadName);
//			threadConfig.setClassName(className);
//			threadConfig.setAutoStart(autoStart);
//			threadConfig.setDelayTime(delayTime);
//			threadConfig.setOrder(order);
//			threadConfig.setEnabled(enabled);
//			threadConfig.setParams(params);
//			threadConfigs.getThreads().add(threadConfig);
//		}
//
//		threadManager.processThreadConfigs(threadConfigs);
//	}


}
