package com.citybus.config;

import com.citybus.entity.*;
import com.citybus.repository.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Configuration
public class DataSeeder {

    @Bean
    ApplicationRunner seedData(UserRepository userRepository,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder,
                               BusRouteRepository busRouteRepository,
                               BusStopRepository busStopRepository,
                               StopSearchIndexRepository stopSearchIndexRepository,
                               SystemSettingRepository systemSettingRepository,
                               ReservationRepository reservationRepository,
                               WorkflowDefinitionRepository definitionRepository,
                               WorkflowNodeRepository nodeRepository,
                               WorkflowInstanceRepository instanceRepository,
                               WorkflowTaskRepository taskRepository,
                               NotificationTemplateRepository templateRepository) {
        return args -> {
            if (roleRepository.count() == 0) {
                for (RoleType type : RoleType.values()) {
                    Role role = new Role();
                    role.setCode(type);
                    role.setDescription(type.name().toLowerCase());
                    roleRepository.save(role);
                }
            }
            if (userRepository.count() == 0) {
                createUser("passenger1", "Passenger One", RoleType.PASSENGER, userRepository, roleRepository, passwordEncoder);
                createUser("dispatcher1", "Dispatcher One", RoleType.DISPATCHER, userRepository, roleRepository, passwordEncoder);
                createUser("admin1", "Admin One", RoleType.ADMIN, userRepository, roleRepository, passwordEncoder);
            }
            if (busRouteRepository.count() == 0) {
                BusRoute route1 = createRoute("101", "Downtown Loop", 0.9, busRouteRepository);
                BusRoute route2 = createRoute("202", "Airport Express", 0.8, busRouteRepository);
                BusStop stop1 = createStop(route1, "Central Station", "central station", "central,station", "zhongxinchezhan", "zzcz", 0.85,
                        busStopRepository, stopSearchIndexRepository);
                createStop(route1, "Museum Avenue", "museum avenue", "museum", "bowuguan", "bwg", 0.7,
                        busStopRepository, stopSearchIndexRepository);
                BusStop stop3 = createStop(route2, "Airport T1", "airport t1", "airport", "jichangt1", "jct1", 0.95,
                        busStopRepository, stopSearchIndexRepository);
                User passenger = userRepository.findByUsername("passenger1").orElseThrow();
                Reservation reservation = new Reservation();
                reservation.setUser(passenger);
                reservation.setRoute(route1);
                reservation.setStop(stop1);
                reservation.setStartTime(OffsetDateTime.now().plusMinutes(30));
                reservation.setStatus(ReservationStatus.CONFIRMED);
                reservation.setCreatedAt(OffsetDateTime.now());
                reservationRepository.save(reservation);
            }
            if (systemSettingRepository.findByKeyName("search.weight.frequency").isEmpty()) {
                SystemSetting frequency = new SystemSetting();
                frequency.setKeyName("search.weight.frequency");
                frequency.setValue("0.6");
                frequency.setUpdatedAt(OffsetDateTime.now());
                frequency.setUpdatedBy("system");
                systemSettingRepository.save(frequency);
                SystemSetting popularity = new SystemSetting();
                popularity.setKeyName("search.weight.popularity");
                popularity.setValue("0.4");
                popularity.setUpdatedAt(OffsetDateTime.now());
                popularity.setUpdatedBy("system");
                systemSettingRepository.save(popularity);
            }
            if (templateRepository.count() == 0) {
                NotificationTemplate template = new NotificationTemplate();
                template.setName("ReservationSuccess");
                template.setCategory("RESERVATION");
                template.setSubject("Reservation confirmed");
                template.setBody("Your reservation has been confirmed.");
                template.setUpdatedAt(OffsetDateTime.now());
                templateRepository.save(template);
            }
            if (definitionRepository.count() == 0) {
                WorkflowDefinition definition = new WorkflowDefinition();
                definition.setName("RouteChange");
                definition.setVersion("1.0");
                definition.setActive(true);
                definition.setMetadata("{\"startNode\":\"review\"}");
                definition.setCreatedAt(OffsetDateTime.now());
                definitionRepository.save(definition);

                WorkflowNode review = new WorkflowNode();
                review.setDefinition(definition);
                review.setNodeKey("review");
                review.setNodeType("APPROVAL");
                review.setOrderIndex(1);
                review.setConfigJson("{\"next\":[\"final\"],\"assigneeRole\":\"DISPATCHER\"}");
                nodeRepository.save(review);

                WorkflowNode finalNode = new WorkflowNode();
                finalNode.setDefinition(definition);
                finalNode.setNodeKey("final");
                finalNode.setNodeType("APPROVAL");
                finalNode.setOrderIndex(2);
                finalNode.setConfigJson("{\"assigneeRole\":\"ADMIN\"}");
                nodeRepository.save(finalNode);

                WorkflowInstance instance = new WorkflowInstance();
                instance.setDefinition(definition);
                instance.setStatus(WorkflowInstanceStatus.RUNNING);
                instance.setStartedBy("dispatcher1");
                instance.setStartedAt(OffsetDateTime.now());
                instance.setTraceId("seed-" + System.currentTimeMillis());
                instanceRepository.save(instance);

                WorkflowTask task = new WorkflowTask();
                task.setInstance(instance);
                task.setNode(review);
                task.setAssigneeRole("DISPATCHER");
                task.setStatus(WorkflowTaskStatus.PENDING);
                task.setDueAt(OffsetDateTime.now().plusHours(12));
                task.setEscalated(false);
                taskRepository.save(task);
            }
        };
    }

    private void createUser(String username, String displayName, RoleType roleType,
                            UserRepository userRepository,
                            RoleRepository roleRepository,
                            PasswordEncoder passwordEncoder) {
        User user = new User();
        user.setUsername(username);
        user.setDisplayName(displayName);
        user.setPassword(passwordEncoder.encode("Password123!"));
        user.setStatus("ACTIVE");
        user.setTimezone("UTC");
        user.setCreatedAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());
        Role role = roleRepository.findByCode(roleType).orElseThrow();
        user.setRoles(Set.of(role));
        userRepository.save(user);
    }

    private BusRoute createRoute(String number, String name, double frequency, BusRouteRepository repository) {
        BusRoute route = new BusRoute();
        route.setRouteNumber(number);
        route.setDisplayName(name);
        route.setFrequencyScore(frequency);
        route.setStatus("ACTIVE");
        route.setUpdatedAt(OffsetDateTime.now());
        return repository.save(route);
    }

    private BusStop createStop(BusRoute route, String name, String normalized, String keywords,
                               String pinyinFull, String pinyinInitials, double popularity,
                               BusStopRepository stopRepository,
                               StopSearchIndexRepository indexRepository) {
        BusStop stop = new BusStop();
        stop.setRoute(route);
        stop.setDisplayName(name);
        stop.setNormalizedName(normalized);
        stop.setKeywordAliases(keywords);
        stop.setPinyinFull(pinyinFull);
        stop.setPinyinInitials(pinyinInitials);
        stop.setPopularityScore(popularity);
        stopRepository.save(stop);
        StopSearchIndex index = new StopSearchIndex();
        index.setStop(stop);
        index.setSearchToken(name.toLowerCase());
        index.setTokenType("NAME");
        index.setWeight(1.0);
        indexRepository.save(index);
        return stop;
    }
}
