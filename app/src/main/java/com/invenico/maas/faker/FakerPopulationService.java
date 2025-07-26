package com.invenico.maas.faker;

import com.github.javafaker.Faker;
import com.invenico.maas.members.enums.Gender;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.enums.ServiceProviderType;
import com.invenico.maas.members.model.Address;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.ServiceProvider;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.repository.PlanRepository;
import com.invenico.maas.members.repository.ServiceProviderRepository;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.repository.GroupRepository;
import com.invenico.maas.usermanager.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
public class FakerPopulationService {

    private final Faker faker = new Faker();
    private final AtomicLong sequence = new AtomicLong(1);


    @Autowired
    private MemberRepository memberRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private ServiceProviderRepository serviceProviderRepo;
    @Autowired
    private PlanRepository planRepo;
    @Autowired
    private GroupRepository groupRepo;

    @Autowired
    private EntityManager em;

    public void generateFullDataset() {
        int batchSize = 1_000;

        List<Member> members = new ArrayList<>();
        List<User> users = new ArrayList<>();
        List<ServiceProvider> providers = serviceProviderRepo.findAll(PageRequest.of(0, 10)).getContent();

        Plan plan = planRepo.findById(1L).orElse(null);
        Group group = groupRepo.findByName(SystemGroups.MEMBER.name()).orElse(null);
        log.info("Generating {} members", members.size());
        for (int i = 1; i <= 1_000_000; i++) {
            ServiceProvider provider = providers.get(faker.random().nextInt(providers.size()));
            Member head = memberRepo.save(createMember(true, null, provider, plan));
            members.add(head);

            User user = userRepo.save(createUserForMember(head, provider, group));
            users.add(user);

            log.info("Generated {}", i);
            int dependentsCount = faker.random().nextInt(1, 4); // avg household
            for (int j = 0; j < dependentsCount; j++) {
                Member dependent = memberRepo.save(createMember(false, head, provider, plan));
                members.add(dependent);
            }
            log.info("Dependents Generated {}", i);

            if (i % batchSize == 0) {
                log.info("Persisting first batch of {} members", members.size());
                persist(members, users);
                members.clear();
                users.clear();
                log.info("Persisted completed");
            }
        }
        persist(members, users);
    }

    private void persist(List<Member> members, List<User> users) {
        memberRepo.saveAll(members);
        log.info("Persisted {} members", members.size());
        userRepo.saveAll(users);
        log.info("saved user {}", users.size());
    }

    private Member createMember(boolean isHead, Member householdHead, ServiceProvider provider, Plan plan) {
        LocalDate dob = faker.date().birthday().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Member m = new Member();
        String prefix = LocalDate.of(2020, 1, 1).format(DateTimeFormatter.ofPattern("yyyy"));
        String memberNumber = String.format("%s%08d", prefix, sequence.getAndIncrement());
        m.setMemberNumber(memberNumber);
        m.setIdNumber(faker.idNumber().valid());
        m.setFirstName(faker.name().firstName());
        m.setSurname(faker.name().lastName());
        m.setDob(dob);
        m.setGender(faker.options().option(Gender.MALE, Gender.FEMALE));
        m.setRelationship(isHead ? Relationship.SELF : Relationship.CHILD);
        m.setHouseholdHead(householdHead);
        m.setPhysicalAddress(fakeAddress());
        m.setMobileNumber(faker.phoneNumber().cellPhone());
        m.setEmail(faker.internet().emailAddress());
        m.setJoinDate(LocalDate.now().minusDays(faker.number().numberBetween(30, 1000)));
        m.setStatus(MemberStatus.ACTIVE);
        m.setServiceProvider(provider);
        m.setPlan(plan);
        return m;
    }

    private User createUserForMember(Member member, ServiceProvider provider, Group group) {
        User u = new User();
        u.setFirstName(member.getFirstName());
        u.setLastName(member.getSurname());
        u.setUsername(member.getMemberNumber());
        u.setPassword(faker.internet().password());
        u.setEmail(member.getEmail());
        u.setEnabled(true);
        u.setVerified(true);
        u.setAccountNonLocked(true);
        u.setServiceProviderId(provider.getId());
        u.setMemberId(member.getId());
        u.setGroup(group);
        return u;
    }

    private Address fakeAddress() {
        return Address.builder()
                .street(faker.address().streetAddress())
                .suburb(faker.address().citySuffix())
                .city(faker.address().city())
                .build();
    }

    private List<ServiceProvider> createServiceProviders() {
        return IntStream.range(0, 5).mapToObj(i -> {
            ServiceProvider sp = new ServiceProvider();
            sp.setName(faker.company().name());
            sp.setSpeciality(faker.job().field());
            sp.setEmail(faker.internet().emailAddress());
            sp.setMobileNumber(faker.phoneNumber().cellPhone().substring(0, 7));
            sp.setTelephoneNumber(faker.phoneNumber().phoneNumber().substring(0, 10));
            sp.setServiceProviderType(faker.options().option(ServiceProviderType.values()));
            sp.setAHFozNumber("SP-" + i);
            sp.setPhysicalAddress(fakeAddress());
            sp.setPostalAddress(fakeAddress());
            return sp;
        }).collect(Collectors.toList());
    }


    private String generateMemberNumber() {
        em.createNativeQuery("INSERT INTO member_seq VALUES ()")
                .executeUpdate();
        final Long seq = (Long) em
                .createNativeQuery("SELECT LAST_INSERT_ID()")
                .getSingleResult();
        String prefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        return String.format("%s%06d", prefix, seq);
    }

}
