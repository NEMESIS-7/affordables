package org.reynolds.uniaffordables.modules.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.user.enums.SellerStatus;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerResponse {
    private UUID sellerId;
    private String businessName;
    private List<Object> sellerReviews;
    private String ownerName;
    private Map<String, String> userReferences;
    private String sellerIdCard;
    private SellerStatus status;
    private String address;
    private String city;
    private String region;
}
