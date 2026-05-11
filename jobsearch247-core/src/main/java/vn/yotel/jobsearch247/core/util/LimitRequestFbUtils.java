package vn.yotel.jobsearch247.core.util;

import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.IMap;
import lombok.extern.slf4j.Slf4j;
import vn.yotel.jobsearch247.core.Constants;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
public class LimitRequestFbUtils {
    HazelcastInstance hazelcastClient;
    Map<String , IMap<Long, Long>> requestFbLimitMap = new HashMap<>();
//    public boolean tryOfferRequestFbForAccount(String fbAccountId, Integer limitRequestOneHour, Long minSecondBetweenRequests, Long millisIntervalSleepsToNextRequest) {
//        if (hazelcastClient == null) {
//            hazelcastClient = HazelcastUtil.recreateHazelcastClient();
//        }
//
//        if (requestFbLimitCacheMap == null) {
//            requestFbLimitCacheMap = new HashMap<>();
//        }
//        IMap<Long, Long> map = requestFbLimitCacheMap.get(fbAccountId);
//        if (map == null) {
//            map = hazelcastClient.getMap(Constants.HzKey.PREFIX + fbAccountId);
//            requestFbLimitCacheMap.put(fbAccountId, map);
//        }
//
//        if (map.size() < limitRequestOneHour) {
//            Long currentTimeMillis = System.currentTimeMillis();
//            if (map.size() > 0) {
//                Long lastTimeMillis = Collections.max(map.values());
//                while (map.get(currentTimeMillis) != null
//                        || ( currentTimeMillis - lastTimeMillis < minSecondBetweenRequests * 1000 )
//                ) {
//                    try {
////						log.debug("{} waiting to next request", fbAccountId);
//                        Thread.sleep(millisIntervalSleepsToNextRequest);
//                        if (map.size() >= limitRequestOneHour) {
//                            log.debug("{} limit request {}/{}", fbAccountId, map.size(), limitRequestOneHour);
//                            return false;
//                        }
//                        if (map.size() == 0) {
//                            break;
//                        }
//                        currentTimeMillis = System.currentTimeMillis();
//                        lastTimeMillis = Collections.max(map.values());
//                    } catch (InterruptedException e) {
//                        e.printStackTrace();
//                    }
//                }
//            }
//            map.putIfAbsent(currentTimeMillis, currentTimeMillis, 1, TimeUnit.HOURS);
//            Long valueInCache = map.get(currentTimeMillis);
//            if (valueInCache != null) {
//                return true;
//            }
//        } else {
//            log.debug("{} limit request {}/{}", fbAccountId, map.size(), limitRequestOneHour);
//        }
//
//        return false;
//    }
}
