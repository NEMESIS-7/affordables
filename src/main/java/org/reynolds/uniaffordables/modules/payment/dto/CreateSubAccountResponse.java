package org.reynolds.uniaffordables.modules.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CreateSubAccountResponse {
    private boolean status;
    private String message;
    private Data data;

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public static class Data {
        private String business_name;
        private String account_number;
        private BigDecimal percentage_charge;
        private String Settlement_bank;
        private String currency;
        private int integration;
        private String domain;
        private String account_name;
        private String product;
        private int managed_by_integration;
        private String subaccount_code;
        private boolean is_verified;
        private String settlement_schedule;
        private String settlement_method;
        private boolean active;
        private boolean migrate;
        private Long id;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;


        public String getBusiness_name() {
            return business_name;
        }

        public void setBusiness_name(String business_name) {
            this.business_name = business_name;
        }

        public String getAccount_number() {
            return account_number;
        }

        public void setAccount_number(String account_number) {
            this.account_number = account_number;
        }

        public BigDecimal getPercentage_charge() {
            return percentage_charge;
        }

        public void setPercentage_charge(BigDecimal percentage_charge) {
            this.percentage_charge = percentage_charge;
        }

        public String getSettlement_bank() {
            return Settlement_bank;
        }

        public void setSettlement_bank(String settlement_bank) {
            Settlement_bank = settlement_bank;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public int getIntegration() {
            return integration;
        }

        public void setIntegration(int integration) {
            this.integration = integration;
        }

        public String getDomain() {
            return domain;
        }

        public void setDomain(String domain) {
            this.domain = domain;
        }

        public String getAccount_name() {
            return account_name;
        }

        public void setAccount_name(String account_name) {
            this.account_name = account_name;
        }

        public String getProduct() {
            return product;
        }

        public void setProduct(String product) {
            this.product = product;
        }

        public int getManaged_by_integration() {
            return managed_by_integration;
        }

        public void setManaged_by_integration(int managed_by_integration) {
            this.managed_by_integration = managed_by_integration;
        }

        public String getSubaccount_code() {
            return subaccount_code;
        }

        public void setSubaccount_code(String subaccount_code) {
            this.subaccount_code = subaccount_code;
        }

        public boolean isIs_verified() {
            return is_verified;
        }

        public void setIs_verified(boolean is_verified) {
            this.is_verified = is_verified;
        }

        public String getSettlement_schedule() {
            return settlement_schedule;
        }

        public void setSettlement_schedule(String settlement_schedule) {
            this.settlement_schedule = settlement_schedule;
        }

        public String getSettlement_method() {
            return settlement_method;
        }

        public void setSettlement_method(String settlement_method) {
            this.settlement_method = settlement_method;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public boolean isMigrate() {
            return migrate;
        }

        public void setMigrate(boolean migrate) {
            this.migrate = migrate;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }
}
