package org.reynolds.uniaffordables.modules.cart.dto;

import java.util.UUID;

public interface SellerProjection {
    UUID getSellerId();
    String getBusinessName();
    String getOwnerName();
    String getStatus();
    String getAddress();
    String getCity();
    String getRegion();
}