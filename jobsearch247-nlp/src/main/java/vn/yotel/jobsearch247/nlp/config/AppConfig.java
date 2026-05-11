package vn.yotel.jobsearch247.nlp.config;


import javax.sql.DataSource;

import org.apache.commons.dbcp2.BasicDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import edu.stanford.nlp.ie.crf.CRFClassifier;
import vn.yotel.commons.context.AppContext;
import vn.yotel.commons.util.PasswordUtil;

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

    @Value("${ner.model.file.path}")
    private String modelFilePath;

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


//    @Resource
//    ApmClientInfo apmClientInfo;
//
//    @Development
//    @PostConstruct
//    public void setApmClientInfo () {
//        apmClientInfo.setHostIP("10.10.20.230");
//        apmClientInfo.setNodeId("Node_Dev");
//        apmClientInfo.setAppId("jobsearch247-nlp");
//        apmClientInfo.setPassword("Yt8pdUrVCTXAT/bABzBeSDIUnlx0ETai");
//    }
    
//    @Bean (name = "cRFClassifier")
//    public CRFClassifier<CoreMap> getCRFClassifier() {
//        return new CRFClassifier<>();
//    }
//    
    
    @Bean(name = "cRFClassifierModel")
	@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
	public CRFClassifier cRFClassModel() {
		return null;
	}
    
    @Bean(name = "modelFilePath")
	public String modelFilePath() {
		return modelFilePath;
	}
    
    @Bean(name = "cRFClassifierModelNotifier")
	@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
	public Object cRFClassifierModelNotifier() {
		return new Object();
	}
    
}
