package org.reynolds.uniaffordables.modules.product.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.reynolds.uniaffordables.modules.config.CloudinaryService;
import org.reynolds.uniaffordables.modules.product.dto.*;
import org.reynolds.uniaffordables.modules.product.enums.Category;
import org.reynolds.uniaffordables.modules.product.enums.DeliveryType;
import org.reynolds.uniaffordables.modules.product.enums.PaymentMethod;
import org.reynolds.uniaffordables.modules.product.enums.SubCategory;
import org.reynolds.uniaffordables.modules.product.exceptions.InvalidDetails;
import org.reynolds.uniaffordables.modules.product.exceptions.ProductNotFound;
import org.reynolds.uniaffordables.modules.product.models.Product;
import org.reynolds.uniaffordables.modules.product.repo.ProductRepository;
import org.reynolds.uniaffordables.modules.review.dto.ReviewDTO;
import org.reynolds.uniaffordables.modules.review.repo.ReviewRepository;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.reynolds.uniaffordables.modules.user.repository.SellersRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductService implements IProductService{
    private final ProductRepository productRepository;
    private final SellersRepository sellersRepository;
    private final CloudinaryService cloudinaryService;
    private final ObjectMapper objectMapper;
    private final ReviewRepository reviewRepository;

    public ProductService(ProductRepository productRepository,
                          SellersRepository sellersRepository,
                          CloudinaryService cloudinaryService,
                          ObjectMapper objectMapper,
                          ReviewRepository reviewRepository) {
        this.productRepository = productRepository;
        this.sellersRepository = sellersRepository;
        this.cloudinaryService = cloudinaryService;
        this.objectMapper = objectMapper;
        this.reviewRepository = reviewRepository;
    }


    @Override
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        return productRepository
                .getAllProducts(pageable);
    }

    @Override
    public Optional<ProductDTO> getProductById(UUID productId) {
        ProductDTO productDTO = productRepository.findByProductId(productId)
                .orElseThrow(() -> new ProductNotFound("Product with ID: " + productId + " not found."));
        List<ReviewDTO> productReviews = reviewRepository.findReviewDTOsByProductId(productId);
        productDTO.setReviews(productReviews);
        return Optional.of(productDTO);
    }

    @Override
    public ProductDTO addProduct(AddProductRequest request, MultipartFile[] productFiles) throws IOException {
        return addProduct(request, productRepository, productFiles);
    }


    @Override
    public void updateProduct(ProductDTO product) {
        Product prodToUpdate = productRepository.findById(product.getProductId())
                .orElseThrow(() -> new ProductNotFound("Product not found"));
        if (prodToUpdate != null) {
            prodToUpdate.setProductName(product.getProductName());
            prodToUpdate.setProductDescription(product.getProductDescription());
            prodToUpdate.setProductPrice(product.getProductPrice());
            productRepository.save(prodToUpdate);
        }
    }

    @Override
    public void deleteProduct(UUID productId) {
        Optional<Product> prodToDelete = productRepository.findById(productId);
        if (prodToDelete.isPresent()) {
            Product prod = prodToDelete.get();
            prod.setAvailable(false);
            productRepository.save(prod);
        } else {
            throw new ProductNotFound("The product does not exist");
        }
    }

    @Override
    public Page<ProductDTO> getProductsByCategory(String category, Pageable pageable) {
        Category categoryEnum = Category.valueOf(category.toUpperCase());
        return productRepository
                .findByCategory(categoryEnum, pageable)
                .map(ProductDTO::mapToDTO);
    }

    public Page<ProductDTO> getBySubcategory(String subcategory, Pageable pageable) {
        SubCategory subcategoryEnum = SubCategory.valueOf(subcategory.toUpperCase());
        return productRepository
                .findBySubcategory(subcategoryEnum, pageable)
                .map(ProductDTO::mapToDTO);
    }


    public Page<ProductDTO> getProductsBySeller(UUID sellerId, Pageable pageable) {
        return productRepository
                .findBySellerId(sellerId, pageable);
    }

    private ProductDTO addProduct(AddProductRequest request,
                                  ProductRepository productRepository, MultipartFile[] productFiles) throws IOException {
        Sellers user = sellersRepository.findById(request.getSellerId()).
                orElseThrow(() -> new UserNotFoundException("User not found"));

        List<String> productMedia = new ArrayList<>();

        for (MultipartFile file : productFiles) {
            String prodFile = cloudinaryService.uploadFile(file);
            productMedia.add(prodFile);
        }

        Product product = new Product();
        product.setSeller(user);
        product.setProductName(request.getProductName());
        product.setProductDescription(request.getProductDescription());
        product.setProductPrice(request.getProductPrice());
        product.setCategory(request.getCategory());
        product.setProductCreationDate(Timestamp.from(Instant.now()));
        product.setAmountInStock(request.getProductQuantity() == 0 ? 1 : request.getProductQuantity());
        product.setCategory(request.getCategory());
        product.setSubcategory(request.getSubcategory());
        product.setMedia(productMedia);
        product.setProductPrice(request.getProductPrice());
        product.setSubcategory(request.getSubcategory());
        product.setAdOnsPrices(request.getAddOns());
        product.setPaymentMethod(request.getPaymentMethod());
        product.setDeliveryType(request.getDeliveryType());
        product.setAvailable(true);
        productRepository.save(product);

        return ProductDTO.mapToDTO(product);
    }

    public ProductDTO updateProductDetails(UpdateProductDetails request) throws InvalidDetails {
        UUID productId = request.getProductId();

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFound("Product not found"));

        switch (request.getField().toLowerCase().trim()) {
            case "productname":
                product.setProductName(request.getValue().toString());
                productRepository.save(product);
                break;

            case "productdescription":
                product.setProductDescription(request.getValue().toString());
                productRepository.save(product);
                break;

            case "productprice":
                product.setProductPrice(BigDecimal.valueOf(Double.parseDouble(request.getValue().toString())));
                productRepository.save(product);
                break;

            case "category":
                product.setCategory(objectMapper.convertValue(request.getValue().toString(), Category.class));
                productRepository.save(product);
                break;

            case "subcategory":
                product.setSubcategory(objectMapper.convertValue(request.getValue().toString(), SubCategory.class));
                productRepository.save(product);
                break;

            case "addons":
                product.setAdOnsPrices(objectMapper.convertValue(request.getValue(), new TypeReference<>() {
                }));
                productRepository.save(product);
                break;
            case "paymentmethod":
                product.setPaymentMethod(objectMapper.convertValue(request.getValue().toString(), PaymentMethod.class));
                productRepository.save(product);
                break;

            case "deliverytype":
                product.setDeliveryType(objectMapper.convertValue(request.getValue().toString(), DeliveryType.class));
                productRepository.save(product);
                break;

            default:
                throw new InvalidDetails("Invalid entry");
        }
        return ProductDTO.mapToDTO(product);
    }

    public ProductDTO updateProductMedia(UpdateProductMedia update) throws IOException {
        Product product = productRepository.findById(update.getProductId())
                .orElseThrow(() -> new ProductNotFound("Product not found"));
        MultipartFile[] media = update.getMedia();
        List<String> productMedia = new ArrayList<>();
        for (MultipartFile file : media) {
            String prodFile = cloudinaryService.uploadFile(file);
            productMedia.add(prodFile);
        }
        product.setMedia(productMedia);
        productRepository.save(product);
        return ProductDTO.mapToDTO(product);
    }

    public ProductDTO updateProduct(UpdateProduct request, MultipartFile[] productFiles) throws IOException {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ProductNotFound("Product not found"));
        product.setProductName(request.productName());
        product.setProductDescription(request.productDescription());
        product.setProductPrice(request.productPrice());
        product.setCategory(request.category());
        product.setSubcategory(request.subcategory());
        product.setAdOnsPrices(request.addons());
        product.setPaymentMethod(request.paymentMethod());
        product.setDeliveryType(request.deliveryType());
        product.setProductPrice(request.productPrice());
        product.setAmountInStock(request.amountInStock());

        List<String> productMedia = updateProductMedia(productFiles);
        product.setMedia(productMedia);
        productRepository.save(product);

        return ProductDTO.mapToDTO(product);
    }

    private List<String> updateProductMedia(MultipartFile[] files) throws IOException {
        List<String> newProductMedia = new ArrayList<>();
        for (MultipartFile file : files) {
            String prodFile = cloudinaryService.uploadFile(file);
            newProductMedia.add(prodFile);
        }
        return newProductMedia;
    }
}
