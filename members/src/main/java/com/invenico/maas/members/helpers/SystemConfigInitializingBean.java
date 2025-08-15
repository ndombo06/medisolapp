package com.invenico.maas.members.helpers;

import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.Parameters;
import com.invenico.maas.members.model.SystemConfigs;
import com.invenico.maas.members.repository.SystemConfigsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SystemConfigInitializingBean implements InitializingBean {

    private final SystemConfigsRepository systemConfigsRepository;

    @Override
    public void afterPropertiesSet() {
        for (final Parameters param : Parameters.values()) {
            systemConfigsRepository.findByParameter(param)
                    .orElseGet(() -> {
                        SystemConfigs config = new SystemConfigs();
                        config.setParameter(param);
                        config.setValue(getDefaultValue(param));
                        log.info("Initializing system config: {} = {}", param, config.getValue());
                        return systemConfigsRepository.save(config);
                    });
        }
    }

    private String getDefaultValue(final Parameters parameter) {
        return switch (parameter) {
            case SME_SUBSCRIPTION_CURRENCY,
                 MEMBER_REGISTRATION_CURRENCY,
                 SME_REGISTRATION_CURRENCY -> Currency.USD.name();

            case SME_SUBSCRIPTION_FEE, SME_REGISTRATION_FEE -> "10";
            case MEMBER_REGISTRATION_FEE -> "1";
        };
    }
}