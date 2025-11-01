package org.reynolds.uniaffordables.modules.product.dto;

import lombok.Getter;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.product.enums.Category;
import org.reynolds.uniaffordables.modules.product.enums.SubCategory;
import org.reynolds.uniaffordables.modules.product.models.Product;
import org.reynolds.uniaffordables.modules.review.dto.ReviewDTO;
import org.reynolds.uniaffordables.modules.user.dto.SellerDTO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class ProductDTO {
    private UUID productId;
    private String productName;
    private SellerDTO seller;
    private String productDescription;
    private BigDecimal productPrice;
    private List<String> media = new ArrayList<>();
    private int productQuantity; //todo change to amount in stock
    private Category category;
    private SubCategory subcategory;
    private Map<String, BigDecimal> addons;
    private List<ReviewDTO> reviews;
    private int amountInStock;

    public ProductDTO(UUID productId,
                      String productName,
                      String productDescription,
                      BigDecimal productPrice,
                      int productQuantity,
                      List<String> media,
                      Map<String, BigDecimal> addons,
                      Category category,
                      SubCategory subcategory,
                      SellerDTO seller) {
        this.productId = productId;
        this.productName = productName;
        this.productDescription = productDescription;
        this.productPrice = productPrice;
        this.productQuantity = productQuantity;
        this.category = category;
        this.subcategory = subcategory;
        this.seller = seller;
        this.media = media;
        this.addons = addons;
    }

    public ProductDTO(UUID productId,
                      String productName,
                      String productDescription,
                      BigDecimal productPrice,
                      int amountInStock,
                      List<String> media,
                      Map<String, BigDecimal> adOnsPrices,
                      Category category,
                      SubCategory subcategory){
        this.productId = productId;
        this.productName = productName;
        this.productDescription = productDescription;
        this.productPrice = productPrice;
        this.amountInStock = amountInStock;
        this.media = media;
        this.addons = adOnsPrices;
        this.category = category;
        this.subcategory = subcategory;
    }

    public static ProductDTO mapToDTO(Product product) {
        SellerDTO sellerDTO = new SellerDTO(
                product.getSeller().getSellerId(),
                product.getSeller().getBusinessName(),
                product.getSeller().getOwnerName()
        );

//        List<ReviewDTO> reviews = product.getReviews().stream()
//                .map(review -> new ReviewDTO(
//                        review.getReviewID(),
//                        review.getTitle(),
//                        review.getComment(),
//                        review.getRating()
//                )).toList();

        return new ProductDTO(
                product.getProductId(),
                product.getProductName(),
                product.getProductDescription(),
                product.getProductPrice(),
                product.getAmountInStock(),
                product.getMedia(),
                product.getAdOnsPrices(),
                product.getCategory(),
                product.getSubcategory(),
                sellerDTO
        );
    }

    public static Product mapToProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setProductId(productDTO.getProductId());

        product.setProductName(productDTO.getProductName());
        product.setAmountInStock(productDTO.getProductQuantity());
        product.setProductDescription(productDTO.getProductDescription());
        product.setProductPrice(productDTO.getProductPrice());
        product.setCategory(productDTO.getCategory());
        return product;
    }
}
