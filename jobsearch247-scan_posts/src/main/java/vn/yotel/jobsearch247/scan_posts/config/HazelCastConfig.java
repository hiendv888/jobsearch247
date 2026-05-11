package vn.yotel.jobsearch247.scan_posts.config;


import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.client.config.ClientConnectionStrategyConfig;
import com.hazelcast.core.HazelcastInstance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableAsync
@EnableScheduling
@EnableAspectJAutoProxy(proxyTargetClass = true)
@ComponentScan(basePackages = {"vn.yotel", "vn.yotel.jobsearch247.core"})
@ImportResource(value = {"classpath:applicationContext-webembedded.xml"})
@Profile("FootballGame")
public class HazelCastConfig {
    @Value("${hazelcast.group_name}")
    private String groupName;

    @Value("${hazelcast.group_password}")
    private String groupPassword;

    @Value("#{'${hazelcast.address}'.split(',')}")
    protected String[] address;

    @Bean(name = "hazelcast_groupName")
    public String getGroupName () {
        return groupName;
    }

    @Bean(name = "hazelcast_groupPassword")
    public String getGroupPassword () {
        return groupPassword;
    }

    @Bean(name = "hazelcast_address")
    public String[] getAddress () {
        return address;
    }

//    @Bean(name = "hazelcastClient")
//    public HazelcastInstance hazelcastClient() {
//        ClientConfig clientConfig = new ClientConfig();
//        clientConfig.getGroupConfig().setName(groupName).setPassword(groupPassword);
//        clientConfig.getNetworkConfig().addAddress(address);
//        clientConfig.getNetworkConfig().setConnectionTimeout(10000);
//        clientConfig.getNetworkConfig().setConnectionAttemptLimit(0);
//        clientConfig.getNetworkConfig().setConnectionAttemptPeriod(50000);
//        clientConfig.getConnectionStrategyConfig().setReconnectMode(ClientConnectionStrategyConfig.ReconnectMode.ON);
//        HazelcastInstance client = HazelcastClient.newHazelcastClient(clientConfig);
//        return client;
//    }
//
//    @Bean(name = "groupName")
//    public String groupName() {
//    	return groupName;
//    }
//    @Bean(name = "groupPassword")
//    public String groupPassword() {
//    	return groupPassword;
//    }
//    @Bean(name = "address")
//    public String[] address() {
//        return address;
//    }

}
