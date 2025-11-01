package org.reynolds.uniaffordables.modules.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.product.enums.Category;
import org.reynolds.uniaffordables.modules.product.enums.DeliveryType;
import org.reynolds.uniaffordables.modules.product.enums.PaymentMethod;
import org.reynolds.uniaffordables.modules.product.enums.SubCategory;
import org.reynolds.uniaffordables.modules.review.models.Reviews;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private UUID productId;
    private String productName;
    private BigDecimal productPrice;
    private Category category;
    private SubCategory subcategory;
    private Integer amountInStock;
    private Map<String, BigDecimal> adOnsPrices;
    private List<String> media;
    private SellerResponse seller;
    private String productDescription;
    private Object promoCodes;
    private Integer amountSold;
    private PaymentMethod paymentMethod;
    private DeliveryType deliveryType;
    private Timestamp productCreationDate;
    private Timestamp productUpdateDate;
    private List<Reviews> reviews;
}