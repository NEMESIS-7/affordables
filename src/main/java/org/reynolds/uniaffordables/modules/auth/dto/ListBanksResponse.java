package org.reynolds.uniaffordables.modules.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ListBanksResponse {
    private boolean status;
    private String message;
    private List<Data> data;


    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Data {
        private String name;
        private String slug;
        private String code;
        private String longcode;
        private String gateway;
        private boolean pay_with_bank;
        private boolean active;
        private boolean is_deleted;
        private String country;
        private String currency;
        private String type;
        private String id;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
