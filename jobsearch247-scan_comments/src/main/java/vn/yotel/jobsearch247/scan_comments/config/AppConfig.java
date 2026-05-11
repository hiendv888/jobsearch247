package vn.yotel.jobsearch247.scan_comments.config;


import com.google.common.base.Strings;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.SneakyThrows;
import org.apache.commons.dbcp2.BasicDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.yotel.commons.annotation.Development;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.model.ApmClientInfo;
import vn.yotel.commons.util.PasswordUtil;
import vn.yotel.jobsearch247.scan_comments.AppParamsScanCmt;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.sql.DataSource;
import java.io.File;
import java.io.FileNotFoundException;
import java.net.InetAddress;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableAsync
@EnableScheduling
@EnableAspectJAutoProxy(proxyTargetClass = true)
@ComponentScan(basePackages = {"vn.yotel"})
@ImportResource(value = {"classpath:applicationContext-webembedded.xml"})
@Profile("FootballGame")
public class AppConfig {
    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);

    /**
     * JDBC properties
     */
    @Value("${jdbc.driverClassName}")
    private String jdbcDriverClassName;

    @Value("${jdbc.url}")
    private String jdbcUrl;

    @Value("${jdbc.username}")
    private String jdbcUsername;

    @Value("${jdbc.password}")
    private String jdbcPassword;

    @Value("${jndi.datasource}")
    private String jndiDatasource;

    @Value("${jdbc.max-total-connection}")
    private int jdbcMaxTotalConnection;

    @Value("${jdbc.max-idle-connection}")
    private int jdbcMaxIdleConnection;

    @Value("${jdbc.max-init-connection}")
    private int jdbcInitConnection;

    @Value("${serialPort.pattern}")
    private String serialPortPatternStr;

    @Value("${timeout.signal.quality}")
    private String timeoutSignalQualityValue;

    @Value("${gatewayWs.urlRest}")
    private String gatewayWsRestUrl;


    @Bean
    public DataSource dataSource() {
        BasicDataSource basicDataSource = new BasicDataSource();
        basicDataSource.setDriverClassName(this.jdbcDriverClassName);
        basicDataSource.setUrl(this.jdbcUrl);
        basicDataSource.setUsername(PasswordUtil.decryptPropertyValue(this.jdbcUsername));
        basicDataSource.setPassword(PasswordUtil.decryptPropertyValue(this.jdbcPassword));
        basicDataSource.setInitialSize(this.jdbcInitConnection);
        basicDataSource.setMaxIdle(this.jdbcMaxIdleConnection);
        basicDataSource.setMaxTotal(this.jdbcMaxTotalConnection);
        return basicDataSource;
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
    @Primary
    public AppContext appContext() {
        return new AppContext();
    }

    @Bean
    @Primary
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Resource
    ApmClientInfo apmClientInfo;

    @Development
    @PostConstruct
    public void setApmClientInfo () {
        apmClientInfo.setHostIP("10.10.20.230");
        apmClientInfo.setNodeId("Node_Dev");
        apmClientInfo.setAppId("jobsearch247-scan_comments");
        apmClientInfo.setPassword("Yt8pdUrVCTXAT/bABzBeSDIUnlx0ETai");
    }

    @Bean(name = "limitContentAlertTelegramCache")
    @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
    public Cache<String, String> limitContentAlertTelegramCache() {
        Cache<String, String> limitContentAlertTelegramCache = CacheBuilder
                .newBuilder()
                .maximumSize(20000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .build();
        return limitContentAlertTelegramCache;
    }

    @Bean(name = "offerFilterRecruiterCandidateForCmtQueue")
    public Queue<Long /* id of FbComment */> offerFilterRecruiterCandidateForCmtQueue() {
        return new ConcurrentLinkedQueue();
    }

    @Bean (name = "offerScanCommentQueue")
    public Queue<Long /* fbPostId */> offerScanCommentQueue() {
        return new ConcurrentLinkedQueue();
    }

    @Bean (name = "offerScanCommentQueuePriority")
    public Queue<Long /* fbPostId */> offerScanCommentQueuePriority() {
        return new ConcurrentLinkedQueue();
    }

    @Bean (name = "mapQueueScanComment")
    public Map<String /* fbAccountScanId */, Queue<String /* fbGroupId */>> mapQueueScanComment() {
        Map<String, Queue<String>> map = new HashMap<>();
        return map;
    }

    @Bean (name = "listKeywordRecruit")
    @Scope (ConfigurableBeanFactory.SCOPE_SINGLETON)
    public List<String /* keyword */> listKeywordRecruit() {
        return new ArrayList<>();
    }

    @Bean (name = "listKeywordBlacklist")
    @Scope (ConfigurableBeanFactory.SCOPE_SINGLETON)
    public List<String /* keyword */> listKeywordBlacklist() {
        return new ArrayList<>();
    }

//    @SneakyThrows
//    @Bean (name = "nodeId")
//    public String nodeId() {
////        InetAddress ip = InetAddress.getLocalHost();
//        String nodeId;
//        String OS = System.getProperty("os.name").toLowerCase();
//        if ((OS.indexOf("win") >= 0)) {
//            nodeId = "20.230_sc";
//        } else {
//            nodeId = "134";
////            nodeId = "20.230_sc";
//        }
//        return nodeId;
//    }

    @SneakyThrows
//    @Bean (name = "nodeId")
    public String nodeIdDev() {
        InetAddress ip = InetAddress.getLocalHost();
        String nodeId = "Dev";
        System.out.println("NodeId dev: " + nodeId);
        return nodeId;
    }

    //    @Production
    public static class NodeIdProd {
        @Bean(name = "nodeId")
        @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
        public String nodeId() throws Exception {
            try {
                String pathFile = System.getProperty("catalina.base") + "/nodeId.txt";
                File myObj = new File(pathFile);
                Scanner myReader = new Scanner(myObj);
                String data = "";
                try {
                    data = myReader.nextLine();
                } catch (Exception ex) {
                    data = "";
                }
                myReader.close();
                if (Strings.isNullOrEmpty(data)) {
                }
                System.out.println("NodeId prod: " + data);
                return data;
            } catch (FileNotFoundException e) {
                throw e;
            }
        }
    }

    @Bean (name = "configCommentScansInterval")
    public Integer configCommentScansInterval() {
        return new Integer(0);
    }

    @Bean (name = "mapGroup_ConfigScan")
    public Map<String /* group cfg */, Object> mapGroup_ConfigScan() {
        return new HashMap<>();
    }

    @Bean(name = "linkCommentReplyExistCache")
    public Cache<String, Integer> linkCommentReplyExistCache() {
        Cache<String, Integer> cache = CacheBuilder
                .newBuilder()
                .maximumSize(200000)
                .expireAfterWrite(2, TimeUnit.DAYS)
                .build();
        return cache;
    }

    @Bean (name = "mapAcc_GroupCfgScan")
    public Map<String /* fbAccountId */, Object> mapAcc_GroupCfgScan() {
        return new HashMap<>();
    }

    @Bean(name = "mapStrSpecial_strStandard")
    public Map<String , String> mapStrSpecial_strStandard() {
        return new HashMap<>();
    }

    @Bean(name = "listLoggedByCookies")
    @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
    public List<String> listLoggedByCookies() {
        return new ArrayList<>();
    }

    public static class LoadConfigFile {
        @Bean(name = "configFromFile")
        @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
        public Map<String, String> configFromFile() throws Exception {
            Map<String, String> configMap = new HashMap<>();
            try {
                String pathFile = System.getProperty("catalina.base") + "/config.txt";
                File myObj = new File(pathFile);
                Scanner myReader = new Scanner(myObj);
                String data = "";
                try {
//                    while (!Strings.isNullOrEmpty(data = myReader.nextLine())) {
                    while (myReader.hasNext()) {
                        data = myReader.nextLine();
                        if (data.startsWith("#")) {
                            continue;
                        }
                        if (data.contains("=")) {
                            String[] dataSplit = data.split("=");
                            configMap.put(dataSplit[0].trim(), dataSplit[1].trim());
                        }
                    }
                } catch (Exception ex) {
                    logger.error("{}", ex);
                }
                myReader.close();
            } catch (FileNotFoundException e) {
                throw e;
            }
            return configMap;
        }
    }
}
