package ImageEX.ImageModel.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
//port com.mongodb.client.MongoDatabase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;


@Configuration
public class MongoConfig {

    private final String uri;

    public MongoConfig(@Value("${MONGO_URI}") String uri) {
        this.uri = uri;
    }

    @Bean
    public MongoClient mongoClient() {
        return MongoClients.create(uri);
    }

    @Bean
    public MongoTemplate mongoTemplate(MongoClient mongoClient) {
        return new MongoTemplate(mongoClient, "mochanDB");
    }
}
