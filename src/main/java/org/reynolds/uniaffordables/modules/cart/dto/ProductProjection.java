package org.reynolds.uniaffordables.modules.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ProductProjection {
    UUID getProductId();
    String getProductName();
    BigDecimal getProductPrice();
    String getCategory();
    String getSubcategory();
    int getAmountInStock();
    Map<String, BigDecimal> getAdOnsPrices();
    List<String> getMedia();
    SellerProjection getSeller();
    String getProductDescription();
    String getPromoCodes();
    int getAmountSold();
    String getPaymentMethod();
    String getDeliveryType();
    LocalDateTime getProductCreationDate();
    LocalDateTime getProductUpdateDate();
}
