package com.rsd.foodapp.service;

import com.rsd.foodapp.request.FoodRequest;
import com.rsd.foodapp.response.FoodResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FoodService {

    FoodResponse addFood(FoodRequest request, MultipartFile file);
}
