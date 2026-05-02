package ImageEX.ImageModel;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class ImageModelApplication {

	

	public static void main(String[] args) {
		SpringApplication.run(ImageModelApplication.class, args);
	}

// 	@Bean
// public CommandLineRunner testMongo(ImageRepository repo) {
//     return args -> {
//         Image img = new Image();
//         img.setName("test");
//         img.setUrl("dummy");

//         repo.save(img);
//         System.out.println("✅ Mongo Connected & Saved");
//     };
//}

// @Value("${spring.data.mongodb.database}")
// private String dbName;

// @PostConstruct
// public void check() {
//     System.out.println("MONGO DB = " + dbName);
// }

  @Value("${spring.data.mongodb.database:NOT_FOUND}")
    private String dbName;

    @PostConstruct
    public void check() {
        System.out.println("🔥 MONGO DB = " + dbName);
    }

}
