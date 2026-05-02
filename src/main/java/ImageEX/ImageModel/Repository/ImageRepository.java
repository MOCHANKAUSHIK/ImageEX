package ImageEX.ImageModel.Repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import ImageEX.ImageModel.Model.Image;

public interface ImageRepository extends MongoRepository<Image, String> {}