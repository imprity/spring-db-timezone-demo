# JPA와 DB간의 timezone 문제 DEMO

## 이에 대한 해석및 보고는 ANALYSIS.md에 있습니다.

이 프로그램은 DB와 서버가 각각 다른 지역에 위치해 있을 때 나타나는 timezone문제를 보여주기 위한 데모 입니다.

이 프로그램은 다음 두 시나리오를 재현 합니다.

## 시나리오 1

1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
2. 뉴질랜드 서버가 인도 DB를 읽습니다.
3. 서버를 하와이 호놀룰루로 옮깁니다.
4. DB를 다시 읽습니다.

## 시나리오 2

1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
2. 뉴질랜드 서버가 인도 DB를 읽습니다.
3. DB를 하와이 호놀룰루로 옮깁니다.
4. DB를 다시 읽습니다.

## 프로그램 실행 방법

이 프로그램은 Docker와 DockerCompose에 의존합니다.

[docker 설치 방법](https://docs.docker.com/engine/install/)
[docker compose 설치 방법](https://docs.docker.com/compose/install/)

일단은 이 명령어를 이용해 docker상에서 MySQL과 MariaDB를 돌려야 합니다.
```
docker compose up -d
```

위 시나리오를 MySql상에서 돌리고 싶다면 이 명령어를 입력하세요.
```
gradlew bootRun --args="--spring.profiles.active=mysql"
```

위 시나리오를 MariaDB상에서 돌리고 싶다면 이 명령어를 입력하세요.
```
gradlew bootRun --args="--spring.profiles.active=mariadb"
```

(위 명령어는 windows를 기준으로 작성되었습니다)

## 프로그램 실행 결과

### MySQL

```
================================
TABLE SCHEMA
t_local_date         DATE
t_local_time         TIME
t_offset_time        TIME
t_year               INT
id                   BIGINT
t_instant            DATETIME
t_local_date_time    DATETIME
t_offset_date_time   DATETIME
t_zoned_date_time    DATETIME
t_month_day          VARBINARY
t_year_month         VARBINARY
================================
================================
TIME TO SAVE (Auckland): 2020-01-01T00:00
TIME TO SAVE (UTC)     : 2019-12-31T11:00
================================
============
SCENARIO 1
============
================================
SERVER: auckland, DB: kolkata
================================
Instant:        2019-12-31T11:00:00Z
LocalDate:      2019-12-31
LocalTime:      00:00
LocalDateTime:  2020-01-01T00:00
OffsetTime:     11:00Z
OffsetDateTime: 2019-12-31T11:00Z
ZonedDateTime:  2019-12-31T11:00Z
Year:           2020
YearMonth:      2020-01
MonthDay:       --01-01
================================
================================
SERVER: honolulu, DB: kolkata
================================
Instant:        2019-12-31T11:00:00Z
LocalDate:      2019-12-30
LocalTime:      02:00
LocalDateTime:  2019-12-31T01:00
OffsetTime:     13:00Z
OffsetDateTime: 2019-12-31T11:00Z
ZonedDateTime:  2019-12-31T11:00Z
Year:           2020
YearMonth:      2020-01
MonthDay:       --01-01
================================
============
SCENARIO 2
============
================================
SERVER: auckland, DB: kolkata
================================
Instant:        2019-12-31T11:00:00Z
LocalDate:      2019-12-31
LocalTime:      00:00
LocalDateTime:  2020-01-01T00:00
OffsetTime:     11:00Z
OffsetDateTime: 2019-12-31T11:00Z
ZonedDateTime:  2019-12-31T11:00Z
Year:           2020
YearMonth:      2020-01
MonthDay:       --01-01
================================
================================
SERVER: auckland, DB: honolulu
================================
Instant:        2019-12-31T11:00:00Z
LocalDate:      2019-12-31
LocalTime:      00:00
LocalDateTime:  2020-01-01T00:00
OffsetTime:     11:00Z
OffsetDateTime: 2019-12-31T11:00Z
ZonedDateTime:  2019-12-31T11:00Z
Year:           2020
YearMonth:      2020-01
MonthDay:       --01-01
================================
```

### MariaDB
```
================================
TABLE SCHEMA
t_local_date         DATE
t_local_time         TIME
t_offset_time        TIME
t_year               INT
id                   BIGINT
t_instant            DATETIME
t_local_date_time    DATETIME
t_offset_date_time   DATETIME
t_zoned_date_time    DATETIME
t_month_day          VARBINARY
t_year_month         VARBINARY
================================
================================
TIME TO SAVE (Auckland): 2020-01-01T00:00
TIME TO SAVE (UTC)     : 2019-12-31T11:00
================================
============
SCENARIO 1
============
================================
SERVER: auckland, DB: kolkata
================================
Instant:        2019-12-31T11:00:00Z
LocalDate:      2020-01-01
LocalTime:      00:00
LocalDateTime:  2020-01-01T00:00
OffsetTime:     11:00Z
OffsetDateTime: 2019-12-31T11:00Z
ZonedDateTime:  2019-12-31T11:00Z
Year:           2020
YearMonth:      2020-01
MonthDay:       --01-01
================================
================================
SERVER: honolulu, DB: kolkata
================================
Instant:        2019-12-31T11:00:00Z
LocalDate:      2020-01-01
LocalTime:      00:00
LocalDateTime:  2020-01-01T00:00
OffsetTime:     13:00Z
OffsetDateTime: 2019-12-31T11:00Z
ZonedDateTime:  2019-12-31T11:00Z
Year:           2020
YearMonth:      2020-01
MonthDay:       --01-01
================================
============
SCENARIO 2
============
================================
SERVER: auckland, DB: kolkata
================================
Instant:        2019-12-31T11:00:00Z
LocalDate:      2020-01-01
LocalTime:      00:00
LocalDateTime:  2020-01-01T00:00
OffsetTime:     11:00Z
OffsetDateTime: 2019-12-31T11:00Z
ZonedDateTime:  2019-12-31T11:00Z
Year:           2020
YearMonth:      2020-01
MonthDay:       --01-01
================================
================================
SERVER: auckland, DB: honolulu
================================
Instant:        2019-12-31T11:00:00Z
LocalDate:      2020-01-01
LocalTime:      00:00
LocalDateTime:  2020-01-01T00:00
OffsetTime:     11:00Z
OffsetDateTime: 2019-12-31T11:00Z
ZonedDateTime:  2019-12-31T11:00Z
Year:           2020
YearMonth:      2020-01
MonthDay:       --01-01
================================
```
