package org.reynolds.uniaffordables.modules.product.service;

import org.reynolds.uniaffordables.modules.product.dto.*;
import org.reynolds.uniaffordables.modules.product.exceptions.InvalidDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

public interface IProductService {
    Page<ProductDTO> getAllProducts(Pageable pageable);
    Optional<ProductDTO> getProductById(UUID productId);

    ProductDTO addProduct(AddProductRequest request, MultipartFile[] image) throws IOException;

    void updateProduct(ProductDTO product) throws IOException;
    void deleteProduct(UUID productId);
    Page<ProductDTO> getProductsByCategory(String category, Pageable pageable);

    Page<ProductDTO> getBySubcategory(String subcategory, Pageable pageable);

    Page<ProductDTO> getProductsBySeller(UUID sellerId, Pageable pageable);

    ProductDTO updateProductDetails(UpdateProductDetails request) throws InvalidDetails;

    ProductDTO updateProductMedia(UpdateProductMedia request) throws IOException;

    ProductDTO updateProduct(UpdateProduct request, MultipartFile[] productMedia) throws IOException;
}
