package org.reynolds.uniaffordables.modules.user.mappers;

import org.mapstruct.Mapper;
import org.reynolds.uniaffordables.modules.user.dto.SellerDTO;
import org.reynolds.uniaffordables.modules.user.models.Sellers;

@Mapper(componentModel = "spring")
public interface SellerMapper {
    SellerDTO entityToDto(Sellers seller);

    Sellers dtoToEntity(SellerDTO sellerDTO);
}
