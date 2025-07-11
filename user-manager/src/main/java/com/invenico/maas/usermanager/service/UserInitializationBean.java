package com.invenico.maas.usermanager.service;

import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.repository.GroupRepository;
import com.invenico.maas.usermanager.repository.UserPermissionRepository;
import com.invenico.maas.usermanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class UserInitializationBean implements InitializingBean {

    private final UserRepository userRepository;

    private final GroupRepository groupRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void afterPropertiesSet() {

        log.info("Initializing UserInitializationBean : {}", passwordEncoder.encode("1234"));

        val group = groupRepository.findByName(SystemGroups.SUPER_ADMIN.name())
                .orElseGet(() -> {
                    log.info("##### Creating ADMIN group");
                    val adminGroup = Group.builder().name(SystemGroups.SUPER_ADMIN.name()).build();
                    return groupRepository.save(adminGroup);
                });

        userRepository.findByUsername("admin")
                .orElseGet(() -> {
                    log.info("##### Creating admin user");

                    val admin = User.builder()
                            .username("admin")
                            .email("chizhandesheldon689@gmail.com")
                            .firstName("Simba")
                            .lastName("Chizhande")
                            .group(group)
                            .enabled(true)
                            .password(passwordEncoder.encode("Admin@345#"))
                            .build();

                    return userRepository.save(admin);
                });



    }
}
