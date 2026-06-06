package com.example.demo.product;

import com.example.demo.product.dto.ExternalVendorInfo;
import com.example.demo.product.dto.PageResponse;
import com.example.demo.product.dto.ProductDetailsResponse;
import com.example.demo.product.dto.ProductRequest;
import com.example.demo.product.dto.ProductResponse;
import lombok.Data;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final RestTemplate restTemplate;

    public ProductService(ProductRepository productRepository, RestTemplate restTemplate) {
        this.productRepository = productRepository;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getQuantity());
        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return ProductResponse.fromEntity(findProduct(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProducts(Pageable pageable) {
        Page<ProductResponse> products = productRepository.findAll(pageable).map(ProductResponse::fromEntity);
        return new PageResponse<>(
                products.getContent(),
                products.getNumber() + 1,
                products.getSize(),
                products.getTotalElements(),
                products.getTotalPages(),
                products.isFirst(),
                products.isLast(),
                products.getNumberOfElements()
        );
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProduct(id);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProduct(id);
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public ProductDetailsResponse getProductDetails(Long id) {
        ProductResponse product = getProduct(id);
        ExternalVendorInfo externalInfo = fetchExternalVendorInfo(id);
        return new ProductDetailsResponse(product, externalInfo);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new com.example.demo.product.exception.ResourceNotFoundException("Product not found: " + id));
    }

    private ExternalVendorInfo fetchExternalVendorInfo(Long id) {
        String url = "https://jsonplaceholder.typicode.com/users/{id}";
        Long externalId = Math.min(Math.max(1L, id), 10L);
        ExternalVendorResponse response = restTemplate.getForObject(url, ExternalVendorResponse.class, externalId);
        if (response == null) {
            return new ExternalVendorInfo();
        }
        return new ExternalVendorInfo(
                response.getId(),
                response.getName(),
                response.getEmail(),
                response.getPhone(),
                response.getCompany() != null ? response.getCompany().getName() : null);
    }

    @Data
    private static class ExternalVendorResponse {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private Company company;

        @Data
        private static class Company {
            private String name;
        }
    }
}
