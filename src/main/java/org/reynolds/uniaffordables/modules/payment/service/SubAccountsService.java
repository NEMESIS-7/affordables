package org.reynolds.uniaffordables.modules.payment.service;

import io.github.cdimascio.dotenv.Dotenv;
import org.reynolds.uniaffordables.modules.payment.dto.CreateSubAccountResponse;
import org.reynolds.uniaffordables.modules.payment.dto.SubAccountDTO;
import org.reynolds.uniaffordables.modules.payment.models.SubAccount;
import org.reynolds.uniaffordables.modules.payment.repository.SubAccountRepository;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.reynolds.uniaffordables.modules.user.repository.SellersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.NoSuchElementException;

@Service
public class SubAccountsService {
    private final RestTemplate restTemplate;
    private final SellersRepository sellersRepository;
    private final SubAccountRepository subAccountRepository;


    @Autowired
    public SubAccountsService(RestTemplate restTemplate,
                              SellersRepository sellersRepository,
                              SubAccountRepository subAccountRepository) {
        this.restTemplate = restTemplate;
        this.sellersRepository = sellersRepository;
        this.subAccountRepository = subAccountRepository;
    }

    Dotenv dotenv = Dotenv.configure().load();
    private final String uri = "https://api.paystack.co/subaccount";
    private final String secretKey = dotenv.get("PAYSTACK_SECRET");


    public CreateSubAccountResponse createSubAccount(SubAccountDTO subAccountDTO) {
        Sellers seller = sellersRepository.findById(subAccountDTO.getSellerId())
                .orElseThrow(() -> new NoSuchElementException("No such seller"));

        SubAccount subAccount = new SubAccount();
        subAccount.setBusinessName(seller.getBusinessName());
        subAccount.setSettlementBank(subAccountDTO.getSettlementBank());
        subAccount.setAccountNumber(subAccountDTO.getAccountNumber());
        subAccount.setPercentageCharge(30);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + secretKey);
        headers.set("Content-Type", "application/json");

        HttpEntity<SubAccount> request = new HttpEntity<>(subAccount, headers);
        ResponseEntity<CreateSubAccountResponse> response = restTemplate.postForEntity(uri, request, CreateSubAccountResponse.class);

        String subAccountCode = response.getBody().getData().getSubaccount_code();
        subAccount.setSubAccountCode(subAccountCode);

        subAccount.setProvider(response.getBody().getData().getSettlement_bank());
        subAccount.setSellerId(seller.getSellerId());
        subAccountRepository.saveAndFlush(subAccount);

        return response.getBody();
    }
}

