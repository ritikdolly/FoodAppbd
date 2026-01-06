package com.rsd.foodapp.serviceImpl;

import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.model.GridFSUploadOptions;
import com.rsd.foodapp.model.FoodEntity;
import com.rsd.foodapp.repository.FoodRepository;
import com.rsd.foodapp.request.FoodRequest;
import com.rsd.foodapp.response.FoodResponse;
import com.rsd.foodapp.service.FoodService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


@Service
public class FoodServiceImpl implements FoodService {

    @Autowired
    private FoodRepository foodRepository;

    private GridFSBucket gridFSBucket;


    private String uploadFile(MultipartFile file) {
        try {
            GridFSUploadOptions options = new GridFSUploadOptions()
                    .metadata(new org.bson.Document("fileType", file.getContentType()));

            ObjectId fileId = gridFSBucket.uploadFromStream(
                    file.getOriginalFilename(),
                    file.getInputStream(),
                    options
            );

            // Return file ID as string (this is what you store in FoodEntity)
            return fileId.toString();

        } catch (IOException e) {
            throw new RuntimeException("File upload failed", e);
        }
    }


    @Override
    public FoodResponse addFood(FoodRequest request, MultipartFile file) {
        FoodEntity newFoodEntity=convertToEntity(request);
        String imageUrl=uploadFile(file);
        newFoodEntity.setImageUrl(imageUrl);
         newFoodEntity=foodRepository.save(newFoodEntity);
        return covertToResponse(newFoodEntity);
    }

    private FoodEntity convertToEntity(FoodRequest requeust){
        return FoodEntity.builder()
                .name(requeust.getName())
                .description(requeust.getDescription())
                .category(requeust.getCategory())
                .price(requeust.getPrice())
                .build();
    }

    private FoodResponse covertToResponse(FoodEntity entity) {
        return FoodResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .category(entity.getCategory())
                .price(entity.getPrice())
                .imageUrl(entity.getImageUrl())
                .build();
    }
}
