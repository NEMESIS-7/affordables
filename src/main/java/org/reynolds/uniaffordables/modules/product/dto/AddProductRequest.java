package org.reynolds.uniaffordables.modules.product.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.product.enums.Category;
import org.reynolds.uniaffordables.modules.product.enums.DeliveryType;
import org.reynolds.uniaffordables.modules.product.enums.PaymentMethod;
import org.reynolds.uniaffordables.modules.product.enums.SubCategory;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddProductRequest {
    private UUID sellerId;
    private String productName;
    private String productDescription;
    private int productQuantity;
    private BigDecimal productPrice;
    private String productSKU;
    private Category category;
    private SubCategory subcategory;
    private Map<String, BigDecimal> addOns;
    private PaymentMethod paymentMethod;
    private DeliveryType deliveryType;
}
