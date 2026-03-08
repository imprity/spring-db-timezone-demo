# Timezone을 고려해야 하는가 안해야 하는가?

제가 저번 회의 때 `LocalDateTime대신에 ZonedDateTime을 쓰자`라고 한 제안했는데 말을 잘 못한 거 같습니다.

제가 정말로 하고 싶었던 말은

    이번 프로젝트에서는 Timezone을 고려해 보자

입니다. 왜냐하면 TimeZone을 고려하더라도 LocalDateTime을 쓸 일이 있으니까요.

저는 처음에는 이번 프로젝트 만큼은 Timezone을 고려해서 꼭 짜고 싶었습니다. 그리고 저는 Timezone을 처음 부터 고려하지 않으면 프로젝트 중반에 추가하는 것이 어려울 거라 생각했습니다.

하지만 제가 이 데모를 작성하면서 내린 결론은 

    지금 해도 좋고 안해도 좋다

입니다.

제가 생각한 것 보다 Timezone을 프로젝트 중반에 추가하는 것이 생각외로 간단 할 거 같습니다.

*이걸 굳이 해야하나*에대한 대답은...

이번 프로젝트의 목적을 벗어나는 거 같기도 하지만,

또 꼭 한번쯤은 같이 고려하면 좋을 사항이라고 생각 합니다. 모든 사람들이 같은 곳에 살고 컴퓨터가 항상 같은 나라에 있지는 않으니까요.

## Timezone을 고려 *안*했을 때 장점

1. DB, 서버, 클라이언트 모두 한국에 있다면 잘 작동한다.
2. 모든게 간단해진다.
3. 이 문서를 읽을 필요가 없다.

## Timezone을 고려 *안*했을 때 단점

1. DB, 서버, 클라이언트 모두 한국에 *있어야* 잘 작동한다.
2. 나중에 해외 확장이 어려워 진다.

## Timezone을 고려 했을 때 장점

1. DB, 서버, 클라이언트가 각각 다른 지역에 있어도 잘 작동한다.

## Timezone을 고려 했을 때 단점

1. 생각할게 많아지고 은근 복잡해진다.

# Timezone을 고려하는 방법

만약 저희가 Timezone을 고려하게 된다면 제 생각에 전략은 딱 하나 밖에 없는 거 같습니다.

1. DB에 저장할 때 시각은 무조건 UTC 기준 `Instant`로 저장한다.
2. DTO로 시간을 받을 때는 `ZonedDateTime`으로 받는다. (클라이언트가 timezone을 알려준다)
3. 응답은 항상 UTC `ZonedDateTime`로 내려준다. 변환은 프론트엔드의 책임이다.

## 전략 1번

    DB에 저장할 때 시각은 무조건 UTC 기준 `Instant`로 저장한다.

MySQL과 MariaDB가 시간을 표현하는 방법은 아래와 같습니다

|Data Type|	“Zero” Value| Example Value|
|-|-|-|
|DATE|	'0000-00-00'| '2020-01-01'|
|TIME|	'00:00:00'| '00:00:00'|
|DATETIME|	'0000-00-00 00:00:00'|'2020-01-01 00:00:00'|
|TIMESTAMP|	'0000-00-00 00:00:00'|'2020-01-01 00:00:00'|
|YEAR|	0000|2020|

이중에서 Timezone을 저장하는 타입은 *단 하나도* 없습니다. (TIMESTAMP 빼고?, 더 자세한 내용은 MySQL TIMESTAMP vs DATETIME 참고)

그렇기 때문에 저희는 그냥 Timezone정보를 저장하는 것을 포기하고 UTC로 통일하여 저장하여야 합니다.

## 전략 2번

    DTO로 시간을 받을 때는 `ZonedDateTime`으로 받는다. (클라이언트가 timezone을 알려준다)

예를 들어 클라이언트가 자신의 현재 시간이 오후 3시 라고 알려줍니다.

하지만 이 정보 만으로는 클라이언트의 UTC 시각 정보를 알 수 없습니다. 왜냐하면 *어디* 오후 3시 인지를 알 수 없으니까요.

호주의 오후 3시와 한국의 오후 3시는 다르지 않습니까?

그렇기 때문에 저희는 클라이언트한테 이게 어디 3시 인지도 알려달라고 부탁해야 합니다.

## 전략 3번

    응답은 항상 UTC `ZonedDateTime`로 내려준다. 변환은 프론트엔드의 책임이다.

저희가 예를 들어 UTC 5시를 저장했다고 칩시다. 하지만 클라이언트 한테 다시 돌려줄 때는 클라이언트가 어디 사는지 모릅니다.

그렇기 때문에 저희는 항상 `UTC기준 5시 입니다` 하고 답변해줘야 합니다. 그럼 클라이언트가 그 시각을 보고 자신한테 맞는 Timezone시각으로 변경할 것입니다.

# 시나리오 해석

우리가 이 프로그램을 통해 시뮬레이션한 시나리오와 그 의미를 살펴보겠습니다.

일단 첫번째 시나리오를 살펴봅시다.

1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
2. 뉴질랜드 서버가 인도 DB를 읽습니다.
3. 서버를 하와이 호놀룰루로 옮깁니다.
4. DB를 다시 읽습니다.

그리고 두번째 시나리오를 살펴봅시다.

1. 뉴질랜드의 오클랜드 서버가 2020년 1월 1일 0시를 인도 콜카타에 있는 DB에 저장합니다.
2. 뉴질랜드 서버가 인도 DB를 읽습니다.
3. DB를 하와이 호놀룰루로 옮깁니다.
4. DB를 다시 읽습니다.

위 두 상황에서 저희가 저장 할려는 시각은
```
TIME TO SAVE (Auckland): 2020-01-01T00:00
TIME TO SAVE (UTC)     : 2019-12-31T11:00
```
입니다.

그리고 위 시나리오 둘다 저희는 다음과 같은 entity를 저장할려고 했습니다.

``` java
    public static class TimeEntity {

        ...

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
```

이를 위해 JPA는 이 테이블을 생성했습니다.
```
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
```

시나리오 1을 정리한 테이블입니다.

| TYPE           | SERVER: auckland, DB: kolkata | SERVER: honolulu, DB: kolkata |   |
|----------------|-------------------------------|-------------------------------|---|
| Instant        | 2019-12-31T11:00:00Z          | 2019-12-31T11:00:00Z          | ✅ |
| LocalDate      | 2019-12-31                    | 2019-12-30                    | ❌ |
| LocalTime      | 00:00                         | 02:00                         | ❌ |
| LocalDateTime  | 2020-01-01T00:00              | 2019-12-31T01:00              | ❌ |
| OffsetTime     | 11:00Z                        | 13:00Z                        | ❌ |
| OffsetDateTime | 2019-12-31T11:00Z             | 2019-12-31T11:00Z             | ✅ |
| ZonedDateTime  | 2019-12-31T11:00Z             | 2019-12-31T11:00Z             | ✅ |
| Year           | 2020                          | 2020                          | ✅ |
| YearMonth      | 2020-01                       | 2020-01                       | ✅ |
| MonthDay       | --01-01                       | --01-01                       | ✅ |

시나리오 2를 정리한 테이블입니다.

| TYPE           | SERVER: auckland, DB: kolkata | SERVER: auckland, DB: honolulu |   |
|----------------|-------------------------------|--------------------------------|---|
| Instant        | 2019-12-31T11:00:00Z          | 2019-12-31T11:00:00Z           | ✅ |
| LocalDate      | 2019-12-31                    | 2019-12-31                     | ✅ |
| LocalTime      | 00:00                         | 00:00                          | ✅ |
| LocalDateTime  | 2020-01-01T00:00              | 2020-01-01T00:00               | ✅ |
| OffsetTime     | 11:00Z                        | 11:00Z                         | ✅ |
| OffsetDateTime | 2019-12-31T11:00Z             | 2019-12-31T11:00Z              | ✅ |
| ZonedDateTime  | 2019-12-31T11:00Z             | 2019-12-31T11:00Z              | ✅ |
| Year           | 2020                          | 2020                           | ✅ |
| YearMonth      | 2020-01                       | 2020-01                        | ✅ |
| MonthDay       | --01-01                       | --01-01                        | ✅ |

## 시나리오 1이 문제가 생기는 이유

시나리오 1이 문제가 생기는 이유는 다음과 같습니다

### 저장할 때 (서버: 오클랜드)

```
오클랜드 시각 2020-01-01T00:00을 LocalDateTime으로 만듭니다.
Hibernate가 이것을 DB에 보낼 때, JVM timezone(오클랜드, UTC+13)을 기준으로 DATETIME 값을 생성합니다.
DB에 2020-01-01 00:00:00이 저장됩니다. (timezone 정보 없이, 있는 그대로)
```

### 읽을 때 (서버: 호놀룰루)

```
DB에서 2020-01-01 00:00:00을 읽어옵니다.
하지만 이제 JVM timezone은 호놀룰루(UTC-10)입니다.
Hibernate는 이 값을 호놀룰루 기준으로 해석하여 LocalDateTime으로 변환합니다.
결과: 2019-12-31T01:00 — 원래 값과 완전히 달라집니다.
```

핵심은 LocalDateTime 자체에는 아무 문제가 없다는 것입니다. 문제는 Hibernate(JDBC)가 DB와 통신할 때 JVM timezone을 기준으로 변환을 수행하기 때문에, JVM timezone이 바뀌면 같은 DB 값이 다르게 해석되는 것입니다.
반면 Instant는 애초에 UTC 기준의 절대 시각이므로 JVM timezone이 무엇이든 같은 값을 반환합니다.

## 시나리오 2가 문제가 *안*생기는 이유

그럼 의문이 들수 도 있습니다.

    어, 근데 왜 시나리오 2는 멀쩡히 잘 돌아가지?

그 이유는 JPA가 TIMESTAMP를 사용하지 않았기 때문입니다.

DATETIME은 TIMESTAMP와 달리 값을 있는 그대로 저장하기 때문에 DB가 어디에 있든 같은 값이 나옵니다. 자세한 내용은 아래 TIMESTAMP vs DATETIME 섹션을 참고하세요

# MySQL TIMESTAMP vs DATETIME

MySQL에서 `TIMESTAMP`와 `DATETIME`은 겉보기에 같은 형식(`'0000-00-00 00:00:00'`)이지만 내부 동작이 완전히 다릅니다.

## DATETIME

- 입력한 값을 **그대로** 저장합니다.
- `'2020-01-01 00:00:00'`을 넣으면 `'2020-01-01 00:00:00'`이 저장됩니다.
- DB 세션의 timezone이 바뀌어도 읽을 때 같은 값이 나옵니다.
- timezone에 대해 아무것도 모릅니다. 단순한 문자열 저장과 비슷합니다.

## TIMESTAMP

- 저장할 때: 현재 DB 세션의 timezone 기준으로 **UTC로 변환**하여 저장합니다.
- 읽을 때: 저장된 UTC 값을 현재 DB 세션의 timezone 기준으로 **다시 변환**하여 반환합니다.

예를 들어:

```sql
-- 세션 timezone이 Asia/Seoul (UTC+9) 일 때
INSERT INTO test (ts_col) VALUES ('2020-01-01 00:00:00');
-- 내부적으로 2019-12-31 15:00:00 UTC로 저장됨

SELECT ts_col FROM test;
-- 결과: '2020-01-01 00:00:00' (UTC+9로 다시 변환)

-- 이제 세션 timezone을 바꾸면
SET time_zone = 'Pacific/Honolulu'; -- UTC-10

SELECT ts_col FROM test;
-- 결과: '2019-12-31 05:00:00' (같은 순간이지만 하와이 시각으로 표시)
```

## 왜 이것이 위험한가?

시나리오 2에서 DB를 이전할 때 모든 값이 ✅인 이유는 `DATETIME` 컬럼만 사용했기 때문입니다. 만약 `TIMESTAMP`를 사용했다면 DB 서버의 기본 timezone 설정이 바뀌면서 저장된 값의 해석이 달라질 수 있습니다.

반면 `TIMESTAMP`에는 장점도 있습니다. 세션 timezone에 따라 자동 변환해 주므로 어찌 보면 timezone-aware한 타입입니다. 하지만 이 "자동 변환"이 예측하기 어려운 버그의 원인이 되는 경우가 많기 때문에, **UTC `Instant`를 `DATETIME`에 저장하는 것이 가장 안전한 전략**입니다.

# 마무리

일단 여기까지 읽어주셔서 감사합니다.

제가 서문에서 말씀 드렸듯이 나중에 추가해도 괜찮을거 같습니다.

하지만... 넘 복잡하다 싶으면 굳이 추가안해도 괜찮을거 같습니다 :D