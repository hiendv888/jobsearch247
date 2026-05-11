package vn.yotel.jobsearch247.scan_posts.config;


import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.*;
import vn.yotel.jobsearch247.core.jpa.FbAccountScan;
import vn.yotel.jobsearch247.core.service.FbAccountScanService;
import vn.yotel.thread.ThreadManager;
import vn.yotel.thread.domain.ThreadConfig;
import vn.yotel.thread.domain.ThreadConfigs;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;

/**
 * 
 */
@Configuration
@Profile("FootballGame")
@Slf4j
public class ThreadManagerConfig {
	
	@Value("#{'${threadmanager.configfiles}'.split(',')}") 
    private List<String> threadConfigFiles;
	
	@Value("${threadmanager.server_mode}")
	private String serverMode;

	@Resource FbAccountScanService fbAccountScanService;
	@Resource String nodeId;
	
	@Bean(name = "threadManager", initMethod = "startManager", destroyMethod = "stopManager")
	@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
	@Primary
	public ThreadManager threadManager() {
//		log.info("threadmanager.configfiles: " + threadConfigFiles.get(0));
		ThreadManager threadManager = new ThreadManager(threadConfigFiles);
		threadManager.setServerMode(serverMode);
		return threadManager;
	}

	@Resource ThreadManager threadManager;
//	Map<String /* fbGroupId */, String /* fbAccId|timeMillisPut */> listFbGroupIdScanningPost = hazelcastClient.getMap(Constants.HzKey.PREFIX+"listFbGroupIdScanningPost");

	@PostConstruct
	private void createProcessScanPostsByFbAccountScan() {
		ThreadConfigs threadConfigs = new ThreadConfigs();

		log.info("nodeId: {}", nodeId);
		List<FbAccountScan> listAllFbAccountActive = fbAccountScanService.getListAccAbleScanPost(nodeId);
		log.debug("listAllFbAccountActive.size() {}", listAllFbAccountActive.size());

		for (FbAccountScan fbAccountScan : listAllFbAccountActive) {
			String threadId = "ProcessScanPostsByFbAccountScan-" + fbAccountScan.getFbAccountId();
			String threadName = "ProcessScanPostsByFbAccountScan-" + fbAccountScan.getFbAccountId();
			String className = "vn.yotel.jobsearch247.scan_posts.thread.ProcessScanPostsByFbAccountScan";
			boolean autoStart = true;
			int delayTime = 30;

			JSONObject params = new JSONObject();
			params.put("fbAccountId", fbAccountScan.getFbAccountId());
			params.put("fbUserName", fbAccountScan.getFbUserName());
			params.put("fbPassword", fbAccountScan.getFbPassword());

			int order = 1;
			boolean enabled = true;

			ThreadConfig threadConfig = new ThreadConfig();
			threadConfig.setId(threadId);
			threadConfig.setName(threadName);
			threadConfig.setClassName(className);
			threadConfig.setAutoStart(autoStart);
			threadConfig.setDelayTime(delayTime);
			threadConfig.setOrder(order);
			threadConfig.setEnabled(enabled);
			threadConfig.setParams(params);
			threadConfigs.getThreads().add(threadConfig);
		}

		threadManager.processThreadConfigs(threadConfigs);
	}
}
