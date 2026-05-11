//package vn.yotel.jobdata.core.util;
//
//import com.google.common.cache.*;
//import com.google.common.util.concurrent.RateLimiter;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicInteger;
//
//
//public class ApiRateLimitter {
//
//	private static Logger LOG = LoggerFactory.getLogger(ApiRateLimitter.class);
//	boolean dequeue = true;
//	RateLimiter rateLimiter = null;
//	int maxSize = 0;
//	public Cache<String, AtomicInteger> sizeByKeyCache = CacheBuilder
//			.newBuilder()
//			.maximumSize(100)
//			.expireAfterWrite(1, TimeUnit.DAYS)
//			.removalListener(new RemovalListener<String, AtomicInteger>() {
//				@Override
//				public void onRemoval(RemovalNotification<String, AtomicInteger> notification) {
//					if (notification.getCause() == RemovalCause.EXPIRED) {
//						LOG.info("Removing cache key: {} with value: {}", notification.getKey(),notification.getValue().get());
//					}
//				}
//			})
//			.build();
//
//	public ApiRateLimitter(int tps, int maxSize) {
//		this.rateLimiter = RateLimiter.create(tps);
//		this.maxSize = maxSize;
//	}
//
//	public void resetTps(int tps) {
//		this.rateLimiter = RateLimiter.create(tps);
//	}
//
//	public synchronized int getCurrentKeySize(String key) {
//		AtomicInteger keyValue = sizeByKeyCache.getIfPresent(key);
//		return (keyValue == null) ? 0 : keyValue.get();
//	}
//
//	public synchronized ApiRateLimitter setCurrentKeySize(String key, Integer size) {
//		AtomicInteger keyValue = sizeByKeyCache.getIfPresent(key);
//		if (keyValue != null) {
//			keyValue.set(size);
//		} else {
//			keyValue = new AtomicInteger(size);
//		}
//		sizeByKeyCache.put(key, keyValue);
//		return this;
//	}
//
//	public synchronized boolean tryAcquire(String key) {
//		boolean passTpsCheck = this.rateLimiter.tryAcquire();
//		boolean passMaxSizeCheck = false;
//		if (passTpsCheck) {
//			AtomicInteger keyValue = sizeByKeyCache.getIfPresent(key);
//			if (keyValue != null) {
//				int currentValue = keyValue.getAndIncrement();
//				passMaxSizeCheck = (currentValue < this.maxSize);
//				LOG.debug("{}", currentValue);
//			} else {
//				passMaxSizeCheck = true;
//				keyValue = new AtomicInteger(1);
//			}
//			sizeByKeyCache.put(key, keyValue);
//		}
//		return (passTpsCheck && passMaxSizeCheck);
//	}
//
//	@Override
//	public String toString() {
//		return "ApiRateLimitter [rateLimiter=" + rateLimiter + ", maxSize=" + maxSize + ", sizeByKeyCache="
//				+ sizeByKeyCache + "]";
//	}
//
//	public boolean isDequeue() {
//		return dequeue;
//	}
//
//	public void setDequeue(boolean dequeue) {
//		this.dequeue = dequeue;
//	}
//
//}
