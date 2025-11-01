package org.reynolds.uniaffordables.modules.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BuyNow {
    private UUID userID;
    private UUID productID;
    private int quantity;
    private Map<String, BigDecimal> addons = new HashMap<>();
}
