package com.luvanthanh.chatbotAI_service.client;

import com.luvanthanh.chatbotAI_service.dto.ProductCatalogResponse;
import com.luvanthanh.chatbotAI_service.dto.ProductSearchRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "product-service")
public interface ProductCatalogClient {
    @GetMapping("/products")
    ProductCatalogResponse getProducts();

    @PostMapping("/products/search")
    ProductCatalogResponse searchProducts(@RequestBody ProductSearchRequest request);
}
