package org.reynolds.uniaffordables.modules.product.web;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.reynolds.uniaffordables.modules.config.JWTService;
import org.reynolds.uniaffordables.modules.product.dto.*;
import org.reynolds.uniaffordables.modules.product.exceptions.ProductNotFound;
import org.reynolds.uniaffordables.modules.product.exceptions.SellerNotFound;
import org.reynolds.uniaffordables.modules.product.service.ProductService;
import org.reynolds.uniaffordables.modules.user.enums.Roles;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.reynolds.uniaffordables.modules.user.repository.SellersRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/product")
public class ProductController {
    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final HttpServletRequest request;
    private final JWTService jwtService;
    private final SellersRepository sellersRepository;

    public ProductController(ProductService productService,
                             ObjectMapper objectMapper,
                             HttpServletRequest request,
                             JWTService jwtService,
                             SellersRepository sellersRepository) {
        this.productService = productService;
        this.objectMapper = objectMapper;
        this.request = request;
        this.jwtService = jwtService;
        this.sellersRepository = sellersRepository;
    }

    @PostMapping("/addProduct")
    public ResponseEntity<?> addProduct(
            @RequestPart("product") String addProductRequest,
            @RequestPart("media") MultipartFile[] productImage

    ) {
        UUID sellerID = null;
        try {
            String authHeader = request.getHeader("Authorization");
            String jwtToken = authHeader.substring(7);

            sellerID = jwtService.extractSellerId(jwtToken);

            Sellers seller = sellersRepository.findById(sellerID)
                    .orElseThrow(() -> new SellerNotFound("Seller not found"));

            UUID sellerId = seller.getSellerId();

            Roles userRole = Enum.valueOf(Roles.class, jwtService.extractRole(jwtToken));

            if (userRole == Roles.BUYER) {
                return new ResponseEntity<>("Only sellers can add products", HttpStatus.UNAUTHORIZED);
            }
            AddProductRequest request = objectMapper.readValue(addProductRequest, AddProductRequest.class);
            request.setSellerId(sellerId);
            return new ResponseEntity<>(productService.addProduct(request, productImage), HttpStatus.OK);
        } catch (Exception e) {
            log.error("failed to add a new product for seller with ID {}", sellerID, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @GetMapping("/allProducts")
    public ResponseEntity<?> getAllProducts(Pageable pageable) {
        try{
            Page<ProductDTO> products = productService.getAllProducts(pageable);
            return ResponseEntity.ok(products);
        }catch (Exception e){
            log.error("failed to fetch products.", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<?> getAllProductsBySeller(@PathVariable UUID sellerId, Pageable pageable) {
        try{
            UUID sellerID = jwtService.getSellerId(request);
            Page<ProductDTO> sellerProducts = productService.getProductsBySeller(sellerID, pageable);
            return new ResponseEntity<>(sellerProducts, HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getCategory/{category}")
    public ResponseEntity<?> getByCategory(@PathVariable String category, Pageable pageable) {
        try{
            Page<ProductDTO> products = productService.getProductsByCategory(category, pageable);
            return new ResponseEntity<>(products, HttpStatus.OK);
        }catch (Exception e) {
            log.error("failed to fetch product with category {}", category, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("an error occurred.");
        }
    }

    @GetMapping("/get-subcategory/{subcategory}")
    public ResponseEntity<?> getBySubcategory(@PathVariable String subcategory, Pageable pageable) {
        try{
            return new ResponseEntity<>(productService.getBySubcategory(subcategory, pageable), HttpStatus.OK);
        }catch (Exception e) {
            log.error("failed to fetch product with subcategory {}", subcategory, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("an error occurred.");
        }
    }


    @DeleteMapping("/remove-product/{productId}")
    public ResponseEntity<?> removeProduct(@PathVariable UUID productId) {
        try {
            productService.deleteProduct(productId);
        } catch (ProductNotFound e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>("Product removed successfully", HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateProduct(
            @RequestPart("product")String updateDetails,
            @RequestPart("media")MultipartFile[] files
    )  {
        try{
            UpdateProduct update = new ObjectMapper().readValue(updateDetails, UpdateProduct.class);
            return new ResponseEntity<>(productService.updateProduct(update, files), HttpStatus.OK);
        }catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/get-product/{productId}")
    public ResponseEntity<?> getProduct(@PathVariable UUID productId) {
        try {
            Optional<ProductDTO> product = productService.getProductById(productId);
            if (product.isPresent()) {
                return new ResponseEntity<>(product.get(), HttpStatus.OK);
            }
            return new ResponseEntity<>("Product not found", HttpStatus.NOT_FOUND);
        }
        catch (Exception e) {
            log.error("failed to fetch product with ID {}" , productId, e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/update-details")
    public ResponseEntity<?> updateProductDetails(@RequestBody UpdateProductDetails request){
        try{
            if (request.getField().equalsIgnoreCase("addons")){
                Map<String, BigDecimal> addons = objectMapper.convertValue(request.getValue(),
                        new TypeReference<>() {});
                request.setValue(addons);
            }
            return new ResponseEntity<>(productService.updateProductDetails(request), HttpStatus.OK);
        }catch (Exception e){
            log.error("failed to update product details for {}", request.getProductId(), e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/update-media")
    public ResponseEntity<?> updateProductMedia(
            @RequestPart("productId")String productId,
            @RequestPart("media")MultipartFile[] media
    ){
        try{
            UUID product = UUID.fromString(productId);
            UpdateProductMedia updateProductMedia = new UpdateProductMedia();
            updateProductMedia.setProductId(product);
            updateProductMedia.setMedia(media);
            return new ResponseEntity<>(productService.updateProductMedia(updateProductMedia), HttpStatus.OK);
        }catch (Exception e) {
            log.error("failed to update media for product {}", productId, e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
