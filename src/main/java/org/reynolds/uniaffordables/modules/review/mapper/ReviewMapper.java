package org.reynolds.uniaffordables.modules.review.mapper;

import org.mapstruct.Mapper;
import org.reynolds.uniaffordables.modules.review.dto.ReviewDTO;
import org.reynolds.uniaffordables.modules.review.models.Reviews;

@Mapper(componentModel = "spring")
public interface ReviewMapper {
    ReviewDTO entityToDto(Reviews review);

    Reviews dtoToEntity(ReviewDTO dto);
}
