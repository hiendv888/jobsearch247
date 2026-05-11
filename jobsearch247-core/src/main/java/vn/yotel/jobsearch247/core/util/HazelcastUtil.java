package vn.yotel.jobsearch247.core.util;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.HazelcastClientNotActiveException;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import vn.yotel.jobsearch247.core.Constants;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
public class HazelcastUtil {

	@Value("${hazelcast.group_name}")
	static String groupName;

	@Value("${hazelcast.group_password}")
	static String groupPassword;

	@Value("#{'${hazelcast.address}'.split(',')}")
	static String[] address;

	public static IMap<String , IMap<Long, Long>> requestFbLimitCacheMap = null;

	private static HazelcastInstance _hazelcastClient = null;

	@SneakyThrows
	public synchronized static HazelcastInstance hazelcastClient() {
		boolean isFirstOfWhile = true;
		do {
			if (_hazelcastClient == null) {
				_hazelcastClient = createHazelcastClient();
			}
			try {
				if (_hazelcastClient != null && _hazelcastClient.getLifecycleService().isRunning()) {
					Queue offerScanCommentQueue = _hazelcastClient.getQueue(Constants.HzKey.PREFIX + "offerScanCommentQueue");
					offerScanCommentQueue.size();
					log.debug("return hazelcast client");
					return _hazelcastClient;
				}
			} catch (Throwable t) {
				if (!isFirstOfWhile) {
					log.error("{}", t);
				}
			}
			if (!isFirstOfWhile || _hazelcastClient == null) {
				log.error("get hazelcastClient fail!");
				Thread.sleep(5000);
			}
			_hazelcastClient = null;
			isFirstOfWhile = false;
		} while (true);
	}

	synchronized static HazelcastInstance createHazelcastClient() {
		HazelcastInstance hazelcastClient = null;
		try {
			log.info("Begin create hazelcast instance!");

//				String groupName = (String) AppContext.getBean("hazelcast_groupName");
//				String groupPassword = (String) AppContext.getBean("hazelcast_groupPassword");
//				String[] address = (String[]) AppContext.getBean("hazelcast_address");

			String groupName = "simbox";
			String groupPassword = "sb!@#456";
			String[] address = {"210.211.99.47:1234", "210.211.99.48:1234"};


			/*String groupName = "jobsearch247";
			String groupPassword = "jobsearch!@#456";
			String[] address = {"10.10.1.234:1200"};*/

			ClientConfig clientConfig = new ClientConfig();
			clientConfig.getGroupConfig().setName(groupName).setPassword(groupPassword);
			clientConfig.getNetworkConfig().addAddress(address);
			hazelcastClient = HazelcastClient.newHazelcastClient(clientConfig);
			log.info("Create hazelcast instance success!");
		} catch (Exception e) {
			log.error("hazelcastClient install error {}", e);
		}
		return hazelcastClient;
	}

	public synchronized static HazelcastInstance recreateHazelcastClient() {
		// check client => get a queue then get size
		// shutdown if need
		// recreate
		try {
			if(_hazelcastClient != null) {
				_hazelcastClient.shutdown();
				_hazelcastClient = null;
				log.info("Shutdown hazelcast");
			}
			log.info("call recreateHazelcastClient");
			hazelcastClient();
		} catch (Exception e) {
			log.error("exception recreatehazelcast {}", e);
		}
		return _hazelcastClient;
	}

//	public static Integer getCurrentCacheSizeByAcc(String fbAccountId) {
//		try {
//			IMap<Long, Long> map = requestFbLimitCacheMap.get(fbAccountId);
//			if (map == null) {
//				map = _hazelcastClient.getMap(fbAccountId);
//				requestFbLimitCacheMap.put(fbAccountId, map);
//			}
//			return map.size();
//		} catch (HazelcastClientNotActiveException | HazelcastException e) {
//			_hazelcastClient = recreateHazelcastClient();
//			IMap<Long, Long> map = _hazelcastClient.getMap(fbAccountId);
//			requestFbLimitCacheMap.put(fbAccountId, map);
//			return map.size();
//		} catch (Throwable t) {
//			return null;
//		}
//	}


//	public static Queue getQueue(String queueName) {
//		try {
//			if (_hazelcastClient == null) {
//				_hazelcastClient = recreateHazelcastClient();
//			}
//
//			Queue queue = _hazelcastClient.getQueue(queueName);
//			return queue;
//		} catch (HazelcastClientNotActiveException | HazelcastException e) {
//			_hazelcastClient = recreateHazelcastClient();
//			Queue queue = _hazelcastClient.getQueue(queueName);
//			return queue;
//		}
//	}

//	public static IMap getMap(String mapName) {
//		try {
//			if (_hazelcastClient == null) {
//				_hazelcastClient = recreateHazelcastClient();
//			}
//
//			IMap map = _hazelcastClient.getMap(mapName);
//			return map;
//		} catch (HazelcastClientNotActiveException | HazelcastException e) {
//			_hazelcastClient = recreateHazelcastClient();
//			IMap map = _hazelcastClient.getMap(mapName);
//			return map;
//		}
//	}

//	public static List getList(String listName) {
//		try {
//			if (_hazelcastClient == null) {
//				_hazelcastClient = recreateHazelcastClient();
//			}
//
//			List list = _hazelcastClient.getList(listName);
//			return list;
//		} catch (HazelcastClientNotActiveException | HazelcastException e) {
//			_hazelcastClient = recreateHazelcastClient();
//			List list = _hazelcastClient.getList(listName);
//			return list;
//		}
//	}

	public static String generateRandomPassword(int len) {
		String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijk"
				+"lmnopqrstuvwxyz!@#$%&";
		Random rnd = new Random();
		StringBuilder sb = new StringBuilder(len);
		for (int i = 0; i < len; i++)
			sb.append(chars.charAt(rnd.nextInt(chars.length())));
		return sb.toString();
	}

}
