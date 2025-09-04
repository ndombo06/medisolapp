package com.invenico.maas.members.impl;

import com.invenico.maas.members.clients.RegisterSubscriberReq;
import com.invenico.maas.members.clients.WalletServiceClient;
import com.invenico.maas.members.mappers.WalletMapper;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private static final String SOURCE_SYSTEM = "CHEF";

    @Value("${payment-gateway.registration.api-key}")
    private String apiKey;

    private final WalletServiceClient walletServiceClient;

    private final WalletMapper walletMapper;

    @Async
    @Override
    public void register(final Member member) {
        try {
            if (member.getMobileNumber() == null) {
                return;
            }

            log.info("Register wallet account for member : {}", member.getMemberNumber());
            final RegisterSubscriberReq registerSubscriberReq = walletMapper.map(member);
            registerSubscriberReq.setSource(SOURCE_SYSTEM);

            //walletServiceClient.register(registerSubscriberReq, apiKey);

            log.info("Register wallet account for member : {} completed", member.getMemberNumber());
        } catch (Exception e) {
            log.error("Error creating subscriber account {}", e.getMessage());
        }
    }
}
