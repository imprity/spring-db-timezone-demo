package com.template;

import jakarta.persistence.*;
import lombok.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@SpringBootApplication
public class TemplateApplication {
    // 저장할 시각, 이 기계의 timezone기준 2020년 1월 1일 0시
    private static final LocalDateTime timeToSave = LocalDateTime.of(2020, Month.JANUARY, 1, 0, 0);

    @Entity
    @Table(name = "times")
    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    public static class TimeEntity {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column()
        private Long id;

        // UTC 1970-01-01T00:00:00Z로 부터 몇초 가 지났는지 저장하는 객체 (nano second도 저장)
        private Instant tInstant;

        // Time Zone 정보 없이 몇년 몇월 몇일인지 저장하는 객체
        private LocalDate tLocalDate;
        // Time Zone 정보 없이 시각을 저장하는 객체
        private LocalTime tLocalTime;
        // Time Zone 정보 없이 몇년 몇월 몇일 시각을 저장하는 객체
        private LocalDateTime tLocalDateTime;

        // 시각과 UTC로 부터 얼마나 더하고 빼야하는지 저장하는 객체
        private OffsetTime tOffsetTime;
        // 몇년 몇월 몇일 시각과  UTC로 부터 얼마나 더하고 빼야하는지 저장하는 객체
        private OffsetDateTime tOffsetDateTime;

        // 몇년 몇월 몇일 시각과 TimeZone 정보를 저장하는 객체
        private ZonedDateTime tZonedDateTime;

        // Time Zone 정보 없이 몇년인지 저장하는 객체
        private Year tYear;
        // Time Zone 정보 없이 몇년 몇월인지 저장하는 객체
        private YearMonth tYearMonth;
        // Time Zone 정보 없이 몇월 몇일인지 저장하는 객체
        private MonthDay tMonthDay;

        public static TimeEntity create(LocalDateTime time) {
            TimeEntity entity = new TimeEntity();

            Instant instant = time.atZone(ZoneId.systemDefault()).toInstant();
            
            Clock clockNow = Clock.fixed(instant, ZoneId.systemDefault());

            entity.tInstant = instant;

            entity.tLocalDate = LocalDate.now(clockNow);
            entity.tLocalTime = LocalTime.now(clockNow);
            entity.tLocalDateTime = LocalDateTime.now(clockNow);

            entity.tOffsetTime = OffsetTime.now(clockNow);
            entity.tOffsetDateTime = OffsetDateTime.now(clockNow);

            entity.tZonedDateTime = ZonedDateTime.now(clockNow);

            entity.tYear = Year.now(clockNow);
            entity.tYearMonth = YearMonth.now(clockNow);
            entity.tMonthDay = MonthDay.now(clockNow);
            
            return entity;
        }
    }

    private static String getZoneOffset(ZoneId zoneId) {
        return zoneId.getRules().getOffset(Instant.now()).toString();
    }

    private static void setServerTimeZone(ZoneId zoneId) {
        TimeZone.setDefault(TimeZone.getTimeZone(zoneId));
    }

    // MySql에서만 동작
    private static void setDbTimeZone(JdbcClient client, ZoneId zoneId) {
        client.sql("SET time_zone = '%s'".formatted(getZoneOffset(zoneId))).update();
    }

    private static void logEntity(TimeEntity entity) {
        System.out.println("================================");
        System.out.println("Instant:        " + entity.getTInstant());
        System.out.println("LocalDate:      " + entity.getTLocalDate());
        System.out.println("LocalTime:      " + entity.getTLocalTime());
        System.out.println("LocalDateTime:  " + entity.getTLocalDateTime());
        System.out.println("OffsetTime:     " + entity.getTOffsetTime());
        System.out.println("OffsetDateTime: " + entity.getTOffsetDateTime());
        System.out.println("ZonedDateTime:  " + entity.getTZonedDateTime());
        System.out.println("Year:           " + entity.getTYear());
        System.out.println("YearMonth:      " + entity.getTYearMonth());
        System.out.println("MonthDay:       " + entity.getTMonthDay());
        System.out.println("================================");
    }

    @Component
    @RequiredArgsConstructor
    @Order(1)
    public class SenarioOne implements ApplicationRunner {
        // 시나리오 1
        //
        // 1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
        // 2. 뉴질랜드 서버가 인도 DB를 읽습니다.
        // 3. 서버를 하와이 호놀룰루로 옮깁니다.
        // 4. DB를 다시 읽습니다.

        private final JdbcTemplate template;

        private final TimeRepo timeRepo;

        @PersistenceContext
        private EntityManager em;

        @Transactional
        public void run(ApplicationArguments args) throws Exception {
            ZoneId auckland = ZoneId.of("Pacific/Auckland");
            ZoneId kolkata = ZoneId.of("Asia/Kolkata");
            ZoneId honolulu = ZoneId.of("Pacific/Honolulu");

            JdbcClient client = JdbcClient.create(template);

            // 1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
            setServerTimeZone(auckland);
            setDbTimeZone(client, kolkata);

            TimeEntity entity = TimeEntity.create(timeToSave);

            entity = timeRepo.saveAndFlush(entity);

            // 2. 뉴질랜드 서버가 인도 DB를 읽습니다.
            em.clear();
            entity = timeRepo.findById(entity.getId()).get();
            logEntity(entity);

            // 3. 서버를 하와이 호놀룰루로 옮깁니다.
            setServerTimeZone(honolulu);

            // 4. DB를 다시 읽습니다.
            em.clear();
            entity = timeRepo.findById(entity.getId()).get();
            logEntity(entity);
        }
    }

    @Component
    @RequiredArgsConstructor
    @Order(2)
    public class SenarioTwo implements ApplicationRunner {
        // 시나리오 2
        //
        // 1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
        // 2. 뉴질랜드 서버가 인도 DB를 읽습니다.
        // 3. DB를 하와이 호놀룰루로 옮깁니다.
        // 4. DB를 다시 읽습니다.

        private final JdbcTemplate template;

        private final TimeRepo timeRepo;

        @PersistenceContext
        private EntityManager em;

        @Transactional
        public void run(ApplicationArguments args) throws Exception {
            ZoneId auckland = ZoneId.of("Pacific/Auckland");
            ZoneId kolkata = ZoneId.of("Asia/Kolkata");
            ZoneId honolulu = ZoneId.of("Pacific/Honolulu");

            JdbcClient client = JdbcClient.create(template);

            // 1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
            setServerTimeZone(auckland);
            setDbTimeZone(client, kolkata);

            TimeEntity entity = TimeEntity.create(timeToSave);

            entity = timeRepo.saveAndFlush(entity);

            // 2. 뉴질랜드 서버가 인도 DB를 읽습니다.
            em.clear();
            entity = timeRepo.findById(entity.getId()).get();
            logEntity(entity);

            // 3. DB를 하와이 호놀룰루로 옮깁니다.
            setDbTimeZone(client, honolulu);

            // 4. DB를 다시 읽습니다.
            em.clear();
            entity = timeRepo.findById(entity.getId()).get();
            logEntity(entity);
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(TemplateApplication.class, args);
    }
}
