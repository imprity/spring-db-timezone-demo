package com.template;

import java.sql.Connection;
import java.sql.ResultSet;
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

import javax.sql.DataSource;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@SpringBootApplication
public class TemplateApplication {
    // 저장할 시각, 이 기계의 timezone기준 2020년 1월 1일 0시
    private static final LocalDateTime timeToSave = LocalDateTime.of(2020, Month.JANUARY, 1, 0, 0);

    // // 저장할 시각, 이 기계의 timezone기준 2020년 12월 31일 23시 59분
    // private static final LocalDateTime timeToSave = LocalDateTime.of(2020, Month.DECEMBER, 31, 23, 59);

    private static ZoneId AUCKLAND = ZoneId.of("Pacific/Auckland"); // 뉴질랜드 오클랜드
    private static ZoneId KOLKATA = ZoneId.of("Asia/Kolkata");  // 인도 콜카타
    private static ZoneId HONOLULU = ZoneId.of("Pacific/Honolulu"); // 하와이 호놀룰루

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

    // MySql/MariaDB 에서만 동작
    private static void setDbTimeZone(JdbcClient client, ZoneId zoneId) {
        client.sql("SET time_zone = '%s'".formatted(getZoneOffset(zoneId))).update();
    }

    private static LocalDateTime localDateTimeToUTC(LocalDateTime ldt) {
        ZonedDateTime ldtZoned = ldt.atZone(ZoneId.systemDefault());

        ZonedDateTime utcZoned = ldtZoned.withZoneSameInstant(ZoneId.of("UTC"));

        return utcZoned.toLocalDateTime();
    }

    private static void logEntity(TimeEntity entity, String name) {
        System.out.println("================================");
        System.out.println(name);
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
    public static class PrintTimes implements ApplicationRunner {
        private final DataSource dataSource;

        public void run(ApplicationArguments args) throws Exception {
            System.out.println("================================");
            System.out.println("TABLE SCHEMA");
            logTableSchema(dataSource);
            System.out.println("================================");

            setServerTimeZone(AUCKLAND);

            System.out.println("================================");
            System.out.println("TIME TO SAVE (Auckland): " + timeToSave);
            System.out.println("TIME TO SAVE (UTC)     : " + localDateTimeToUTC(timeToSave));
            System.out.println("================================");
        }

        private void logTableSchema(DataSource dataSource) throws Exception {
            try (Connection conn = dataSource.getConnection()) {
                ResultSet rs = conn.getMetaData().getColumns(null, null, "times", null);
                while (rs.next()) {
                    System.out.printf("%-20s %s%n",
                        rs.getString("COLUMN_NAME"),
                        rs.getString("TYPE_NAME"));
                }
            }
        }
    }

    @Component
    @RequiredArgsConstructor
    @Order(2)
    public static class SenarioOne implements ApplicationRunner {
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
            System.out.println("============");
            System.out.println("SCENARIO 1");
            System.out.println("============");

            JdbcClient client = JdbcClient.create(template);

            // 1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
            setServerTimeZone(AUCKLAND);
            setDbTimeZone(client, KOLKATA);

            TimeEntity entity = TimeEntity.create(timeToSave);

            entity = timeRepo.saveAndFlush(entity);

            // 2. 뉴질랜드 서버가 인도 DB를 읽습니다.
            em.clear();
            entity = timeRepo.findById(entity.getId()).get();
            logEntity(entity, "SERVER: auckland, DB: kolkata");

            // 3. 서버를 하와이 호놀룰루로 옮깁니다.
            setServerTimeZone(HONOLULU);

            // 4. DB를 다시 읽습니다.
            em.clear();
            entity = timeRepo.findById(entity.getId()).get();
            logEntity(entity, "SERVER: honolulu, DB: kolkata");
        }
    }

    @Component
    @RequiredArgsConstructor
    @Order(3)
    public static class SenarioTwo implements ApplicationRunner {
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
            System.out.println("============");
            System.out.println("SCENARIO 2");
            System.out.println("============");

            JdbcClient client = JdbcClient.create(template);

            // 1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
            setServerTimeZone(AUCKLAND);
            setDbTimeZone(client, KOLKATA);

            TimeEntity entity = TimeEntity.create(timeToSave);

            entity = timeRepo.saveAndFlush(entity);

            // 2. 뉴질랜드 서버가 인도 DB를 읽습니다.
            em.clear();
            entity = timeRepo.findById(entity.getId()).get();
            logEntity(entity, "SERVER: auckland, DB: kolkata");

            // 3. DB를 하와이 호놀룰루로 옮깁니다.
            setDbTimeZone(client, HONOLULU);

            // 4. DB를 다시 읽습니다.
            em.clear();
            entity = timeRepo.findById(entity.getId()).get();
            logEntity(entity, "SERVER: auckland, DB: honolulu");
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(TemplateApplication.class, args);
    }
}
