package com.example.eventflow.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.eventflow.model.Coupon;
import com.example.eventflow.model.Event;
import com.example.eventflow.model.Participant;
import com.example.eventflow.model.Registration;
import com.example.eventflow.repository.CouponRepository;
import com.example.eventflow.repository.EventRepository;
import com.example.eventflow.repository.RegistrationRepository;

/**
 * Initialize database with sample data
 * This runs automatically when the application starts
 */
@Component
public class DataInitializer implements CommandLineRunner {

        private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

        private final EventRepository eventRepository;
        private final CouponRepository couponRepository;
        private final RegistrationRepository registrationRepository;

        public DataInitializer(EventRepository eventRepository,
                        CouponRepository couponRepository,
                        RegistrationRepository registrationRepository) {
                this.eventRepository = eventRepository;
                this.couponRepository = couponRepository;
                this.registrationRepository = registrationRepository;
        }

        @Override
        public void run(String... args) {
                log.info("🚀 Initializing sample data...");

                // ============================================
                // STEP 1: Create Sample Events
                // ============================================

                // Event 1: Annual Tech Conference
                Event event1 = Event.builder()
                                .name("Annual Tech Conference 2025")
                                .eventDate(LocalDate.of(2025, 12, 15))
                                .eventTime(LocalTime.of(9, 0))
                                .location("Silicon Valley Convention Center")
                                .type("Conference")
                                .budget(5625000.0)
                                .status("Upcoming")
                                .attendees(500)
                                .description("A major technology conference featuring industry leaders and innovators.")
                                .contactEmail("tech@conference.com")
                                .build();

                event1.addParticipant(Participant.builder().name("John Doe").role("Speaker").build());
                event1.addParticipant(Participant.builder().name("Jane Smith").role("Organizer").build());
                event1.addParticipant(Participant.builder().name("Mike Johnson").role("Sponsor").build());

                // Event 2: Summer Music Festival
                Event event2 = Event.builder()
                                .name("Summer Music Festival")
                                .eventDate(LocalDate.of(2025, 11, 20))
                                .eventTime(LocalTime.of(17, 0))
                                .location("Central Park Amphitheater")
                                .type("Concert")
                                .budget(9000000.0)
                                .status("In Progress")
                                .attendees(2000)
                                .description("An outdoor music festival featuring multiple artists and food vendors.")
                                .contactEmail("info@musicfest.com")
                                .build();

                event2.addParticipant(Participant.builder().name("Sarah Williams").role("Artist").build());
                event2.addParticipant(Participant.builder().name("Tom Brown").role("Manager").build());

                // Event 3: Corporate Leadership Workshop
                Event event3 = Event.builder()
                                .name("Corporate Leadership Workshop")
                                .eventDate(LocalDate.of(2025, 12, 10))
                                .eventTime(LocalTime.of(10, 0))
                                .location("Downtown Business Center")
                                .type("Workshop")
                                .budget(1125000.0)
                                .status("Upcoming")
                                .attendees(50)
                                .description("Professional development workshop for executives and managers.")
                                .contactEmail("contact@leadership.com")
                                .build();

                event3.addParticipant(Participant.builder().name("Emily Davis").role("Facilitator").build());
                event3.addParticipant(Participant.builder().name("Robert Wilson").role("Coordinator").build());

                // Event 4: James & Emma Wedding
                Event event4 = Event.builder()
                                .name("James & Emma Wedding")
                                .eventDate(LocalDate.of(2025, 10, 30))
                                .eventTime(LocalTime.of(16, 0))
                                .location("Seaside Resort & Spa")
                                .type("Wedding")
                                .budget(6375000.0)
                                .status("Completed")
                                .attendees(200)
                                .description("Beautiful beachfront wedding ceremony and reception.")
                                .contactEmail("james.emma@wedding.com")
                                .build();

                event4.addParticipant(Participant.builder().name("James Anderson").role("Groom").build());
                event4.addParticipant(Participant.builder().name("Emma Taylor").role("Bride").build());

                // Event 5: Product Launch Event
                Event event5 = Event.builder()
                                .name("Product Launch Event")
                                .eventDate(LocalDate.of(2025, 11, 25))
                                .eventTime(LocalTime.of(14, 0))
                                .location("Innovation Hub")
                                .type("Corporate")
                                .budget(3375000.0)
                                .status("Upcoming")
                                .attendees(150)
                                .description("Launch event for the new product line with demos and presentations.")
                                .contactEmail("launch@company.com")
                                .build();

                event5.addParticipant(Participant.builder().name("Alex Martinez").role("Product Manager").build());
                event5.addParticipant(Participant.builder().name("Lisa Chen").role("Marketing Director").build());

                // Event 6: Charity Gala Dinner
                Event event6 = Event.builder()
                                .name("Charity Gala Dinner")
                                .eventDate(LocalDate.of(2025, 10, 15))
                                .eventTime(LocalTime.of(19, 0))
                                .location("Grand Hotel Ballroom")
                                .type("Other")
                                .budget(4875000.0)
                                .status("Completed")
                                .attendees(300)
                                .description("Annual charity fundraising gala with dinner and auction.")
                                .contactEmail("contact@charitygala.org")
                                .build();

                event6.addParticipant(Participant.builder().name("David Lee").role("Organizer").build());
                event6.addParticipant(Participant.builder().name("Maria Garcia").role("Volunteer").build());

                // Save all events
                eventRepository.save(event1);
                eventRepository.save(event2);
                eventRepository.save(event3);
                eventRepository.save(event4);
                eventRepository.save(event5);
                eventRepository.save(event6);

                log.info("✅ Sample events created: {}", eventRepository.count());

                // ============================================
                // STEP 2: Create Sample Coupons
                // ============================================

                Coupon coupon1 = new Coupon();
                coupon1.setCode("WELCOME10");
                coupon1.setDiscountType("PERCENTAGE");
                coupon1.setDiscountValue(new BigDecimal("10"));
                coupon1.setMinAmount(new BigDecimal("1000"));
                coupon1.setMaxDiscount(new BigDecimal("500"));
                coupon1.setUsageLimit(100);
                coupon1.setUsedCount(0);
                coupon1.setActive(true);

                Coupon coupon2 = new Coupon();
                coupon2.setCode("FLAT500");
                coupon2.setDiscountType("FIXED");
                coupon2.setDiscountValue(new BigDecimal("500"));
                coupon2.setMinAmount(new BigDecimal("2000"));
                coupon2.setUsageLimit(50);
                coupon2.setUsedCount(0);
                coupon2.setActive(true);

                Coupon coupon3 = new Coupon();
                coupon3.setCode("NEWYEAR25");
                coupon3.setDiscountType("PERCENTAGE");
                coupon3.setDiscountValue(new BigDecimal("25"));
                coupon3.setMinAmount(new BigDecimal("5000"));
                coupon3.setMaxDiscount(new BigDecimal("2000"));
                coupon3.setUsageLimit(20);
                coupon3.setUsedCount(0);
                coupon3.setActive(true);

                couponRepository.save(coupon1);
                couponRepository.save(coupon2);
                couponRepository.save(coupon3);

                log.info("✅ Sample coupons created: WELCOME10, FLAT500, NEWYEAR25");

                // ============================================
                // STEP 3: Create Sample Registrations
                // ============================================

                // Registrations for Event 1 (Tech Conference)
                Registration reg1 = new Registration(event1, "Amit Kumar", "amit.k@example.com");
                reg1.setAttended(true);
                registrationRepository.save(reg1);

                Registration reg2 = new Registration(event1, "Priya Sharma", "priya.s@example.com");
                reg2.setAttended(true);
                registrationRepository.save(reg2);

                Registration reg3 = new Registration(event1, "Rahul Verma", "rahul.v@example.com");
                reg3.setAttended(false);
                registrationRepository.save(reg3);

                // Registrations for Event 2 (Music Festival)
                Registration reg4 = new Registration(event2, "Sneha Patel", "sneha.p@example.com");
                reg4.setAttended(true);
                registrationRepository.save(reg4);

                Registration reg5 = new Registration(event2, "Vikram Singh", "vikram.s@example.com");
                reg5.setAttended(true);
                registrationRepository.save(reg5);

                // Registrations for Event 3 (Workshop)
                Registration reg6 = new Registration(event3, "Anjali Mehta", "anjali.m@example.com");
                reg6.setAttended(false);
                registrationRepository.save(reg6);

                // Registrations for Event 4 (Wedding - Completed)
                Registration reg7 = new Registration(event4, "Rohan Desai", "rohan.d@example.com");
                reg7.setAttended(true);
                registrationRepository.save(reg7);

                Registration reg8 = new Registration(event4, "Kavita Joshi", "kavita.j@example.com");
                reg8.setAttended(true);
                registrationRepository.save(reg8);

                // Registrations for Event 5 (Product Launch)
                Registration reg9 = new Registration(event5, "Arjun Reddy", "arjun.r@example.com");
                reg9.setAttended(false);
                registrationRepository.save(reg9);

                Registration reg10 = new Registration(event5, "Neha Gupta", "neha.g@example.com");
                reg10.setAttended(false);
                registrationRepository.save(reg10);

                log.info("✅ Sample registrations created: {}", registrationRepository.count());

                // ============================================
                // Summary
                // ============================================
                log.info("========================================");
                log.info("📊 Database Initialization Complete!");
                log.info("========================================");
                log.info("Total Events: {}", eventRepository.count());
                log.info("Total Coupons: {}", couponRepository.count());
                log.info("Total Registrations: {}", registrationRepository.count());
                log.info("========================================");
        }
}