package com.invenico.maas.members.repository.config;

import com.invenico.maas.members.repository.projections.MemberProjection;
import com.invenico.maas.members.repository.projections.MemberProjectionMixin;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer customizer() {
        return builder -> builder.mixIn(MemberProjection.class, MemberProjectionMixin.class);
    }
}
