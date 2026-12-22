# metcha

Spring Boot 4.1과 React로 만드는 API 개발 프레임워크입니다.

| 모듈 | 내용 | 빌드 |
| --- | --- | --- |
| `metcha-api` | Spring Boot 4.1, Java 25 | Gradle (Kotlin DSL) |
| `metcha-web` | React, TypeScript, Vite | npm |

## 필요한 환경

- Node.js 24 이상
- JDK 17 이상(Gradle 실행용). 빌드에 쓰는 JDK 25가 없으면 Gradle toolchain이 자동으로 내려받습니다.

## 실행

```bash
npm install          # 루트에서 한 번. metcha-web 의존성까지 설치됩니다.

npm run dev          # API와 웹을 함께 실행
npm run dev:api      # API만 실행 (http://localhost:8080)
npm run dev:web      # 웹만 실행 (http://localhost:5173)
```

개발 서버에서는 웹의 `/api` 요청이 API 서버(8080)로 전달됩니다.

## 프로파일과 DB

| 프로파일 | DB | 접속 정보 |
| --- | --- | --- |
| `local` (기본) | H2 메모리, PostgreSQL 호환 모드 | `application-local.yaml`. 서버를 끄면 데이터가 사라집니다. |
| `dev` | PostgreSQL | 환경 변수 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |
| `prod` | PostgreSQL | 환경 변수 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |

```bash
npm run dev:api        # local
SPRING_PROFILES_ACTIVE=dev DB_URL=jdbc:postgresql://localhost:5432/metcha \
  DB_USERNAME=metcha DB_PASSWORD=... npm run dev:api
```

- local에서는 H2 콘솔(http://localhost:8080/h2-console)을 쓸 수 있습니다. JDBC URL은 `application-local.yaml`의 `url`입니다.
- 스키마는 Flyway가 만듭니다. 파일은 `metcha-api/src/main/resources/db/migration`에 있고, Hibernate는 Entity와 스키마가 맞는지만 검사합니다(`ddl-auto: validate`).
- 테이블을 바꿀 때는 새 파일 `V{번호}__{설명}.sql`을 추가합니다. 이미 적용된 마이그레이션 파일은 고치지 않습니다.
- SQL은 H2(PostgreSQL 모드)와 PostgreSQL에서 모두 동작하게 씁니다.

| 스크립트 | 하는 일 |
| --- | --- |
| `npm run build` | API(`gradlew build`)와 웹을 모두 빌드 |
| `npm run build:api` / `build:web` | 하나만 빌드 |
| `npm test` | API 테스트 |
| `npm run lint` | 웹 lint (oxlint) |

## API 버전 관리

Spring Boot 4에 들어 있는 API 버전 관리 기능을 씁니다. 버전은 URL 경로로 지정합니다.

```
GET /api/v1/greetings
GET /api/v2/greetings
```

컨트롤러에 `@ApiController`를 붙이면 경로 앞에 `/api/v{version}`이 자동으로 붙습니다. 핸들러마다 `version`으로 버전을 정합니다.

```java
@ApiController("/greetings")
class GreetingController {

	@GetMapping(version = "1")
	GreetingOutDtoV1 greetV1(@Valid GreetingInDto in) { ... }

	@GetMapping(version = "2")
	GreetingOutDtoV2 greetV2(@Valid GreetingInDto in) { ... }
}
```

- `version = "1.1+"`처럼 쓰면 해당 버전 이상에 모두 대응합니다.
- 지원하는 버전 목록은 `application.yaml`의 `spring.mvc.apiversion.supported`에 있습니다. 목록에 없는 버전으로 요청하면 400을 돌려줍니다.
- 새 버전을 추가하려면 `supported`에 버전을 넣고 `ApiDocsConfig`에 문서 그룹을 추가합니다.

API 문서는 http://localhost:8080/swagger-ui.html 에서 볼 수 있고, 버전별(v1, v2)로 나뉘어 있습니다.

## 계층 구조와 DTO·SVO 규칙

```
요청 ─▶ Controller ─ InDto.toSvo() ─▶ Service(InSvo) ─▶ OutSvo ─ OutDto.from() ─▶ 응답
                                        └ ServiceImpl ─▶ Dao ─▶ Entity
```

- Controller는 `InDto`를 받아 `InSvo`로 바꾼 뒤 Service를 호출하고, 돌려받은 `OutSvo`로 `OutDto`를 만들어 응답합니다.
- Service는 인터페이스(`GreetingService`)로 만들고, 구현체(`GreetingServiceImpl`)에 `@Service`를 붙입니다. 구현체는 package-private으로 둡니다.
- API 버전은 웹 계층에서만 다룹니다. v1과 v2는 같은 Service와 SVO를 쓰고, 버전마다 다른 부분은 OutDto에서만 처리합니다.

### 모델 타입

모델 타입은 모두 `record`로 만들고, 종류에 맞는 애너테이션(`support.model` 패키지)을 붙입니다.

| 구분 | 애너테이션 | 이름 | 예 |
| --- | --- | --- | --- |
| 컨트롤러 요청 | `@InDto` | `{리소스}InDto` | `GreetingInDto` |
| 컨트롤러 응답 | `@OutDto` | `{리소스}OutDto` | `GreetingOutDto` |
| 서비스 입력 | `@InSvo` | `{리소스}InSvo` | `GreetingInSvo` |
| 서비스 결과 | `@OutSvo` | `{리소스}OutSvo` | `GreetingOutSvo` |

- DTO는 특정 버전 전용이면 끝에 `V{버전}`을 붙입니다(`GreetingOutDtoV2`). 여러 버전이 같이 쓰면 붙이지 않습니다. SVO에는 버전을 붙이지 않습니다.
- 모델 타입은 기능 패키지(예: `greeting`)에 파일 하나씩 둡니다. Lombok은 쓰지 않습니다.
- 변환은 웹 계층에서 합니다. `InDto.toSvo()`와 `OutDto.from(OutSvo)`처럼 만들고, SVO는 DTO를 몰라야 합니다.
- 모든 필드에 `@Field(Term.X)`를 붙입니다. 한글명, 길이, 형식 등은 표준 용어 사전에서 옵니다(아래 "필드 메타 정보").
- 웹 입력 검증은 `@Field` 메타 정보로 합니다. 컨트롤러 파라미터에 `@Valid`만 붙이고, `@Size`나 `@NotBlank`는 쓰지 않습니다. 서비스가 반드시 지켜야 할 조건은 InSvo의 compact 생성자에서 확인합니다.
- 기본값과 정규화는 compact 생성자에서 처리합니다. 컬렉션은 `List.copyOf()`로 복사해 불변으로 만듭니다.
- GET 요청은 InDto를 애너테이션 없이 받습니다. 쿼리 파라미터가 필드에 바인딩되고, Swagger에도 필드별 파라미터로 표시됩니다(`springdoc.default-flat-param-object`). POST/PUT 요청은 `@RequestBody`로 받습니다.
- 엔티티나 도메인 객체를 응답으로 그대로 돌려주지 않습니다.
- PATCH처럼 "값을 보내지 않음"과 "null을 보냄"을 구분해야 하는 요청은 예외입니다. 이런 경우는 따로 설계합니다.

```java
@InDto
public record GreetingInDto(@Field(Term.PERSON_NAME) String name) {

	GreetingInSvo toSvo() {
		return new GreetingInSvo(name);
	}
}

@OutDto
public record GreetingOutDtoV1(@Field(Term.GREETING_MESSAGE) String message) {

	static GreetingOutDtoV1 from(GreetingOutSvo out) {
		return new GreetingOutDtoV1(out.message());
	}
}

@ApiController("/greetings")
class GreetingController {

	@GetMapping(version = "1")
	GreetingOutDtoV1 greetV1(@Valid GreetingInDto in) {
		return GreetingOutDtoV1.from(greetingService.greet(in.toSvo()));
	}
}
```

### Entity와 DAO

PK는 모두 UUIDv7입니다. 앞부분이 생성 시각이라 시간 순으로 정렬되므로, 무작위 UUID(v4)와 달리 인덱스에 순서대로 쌓입니다. id는 저장할 때 애플리케이션(Hibernate `@UuidGenerator`)이 만들고, DB 컬럼 타입은 `uuid`입니다.

### 감사 컬럼과 논리 삭제

모든 테이블은 `BaseEntity`의 감사 컬럼 6개를 가집니다.

| 동작 | 사용자 id | 시각 | 채우는 곳 |
| --- | --- | --- | --- |
| 등록 | `created_by` | `created_at` | Spring Data Auditing |
| 변경 | `updated_by` | `updated_at` | Spring Data Auditing (등록 때도 같은 값) |
| 삭제 | `deleted_by` | `deleted_at` | `SoftDeleteListener` |

- 사용자 id는 `varchar(100)`이고, 시각은 `Clock` 빈 기준의 `timestamp with time zone`입니다.
- 아직 인증이 없어서 사용자 id는 항상 `system`입니다. 인증을 붙이면 `JpaAuditingConfig`의 `AuditorAware` 빈만 바꾸면 됩니다.
- 삭제는 논리 삭제입니다. `entity.delete()`를 부르면 트랜잭션이 끝날 때 `deleted_by`, `deleted_at`이 채워집니다. DAO의 `delete*` 메서드는 쓰지 않습니다.
- 각 Entity에 `@SQLRestriction(BaseEntity.NOT_DELETED)`를 붙입니다. 그러면 DAO의 조회와 count에서 삭제된 행이 자동으로 빠집니다.

```java
@Entity
@Table(name = "greeting")
@SQLRestriction(BaseEntity.NOT_DELETED)
public class GreetingEntity extends BaseEntity { ... }
```

```sql
create table greeting (
    id         uuid primary key,
    ...                                   -- 업무 컬럼
    created_by varchar(100)             not null,
    created_at timestamp with time zone not null,
    updated_by varchar(100)             not null,
    updated_at timestamp with time zone not null,
    deleted_by varchar(100),
    deleted_at timestamp with time zone
);
```

- Entity는 `{리소스}Entity` 이름의 일반 클래스로 만듭니다. JPA가 기본 생성자, 필드 변경, 프록시 상속을 쓰기 때문에 record로는 만들 수 없습니다.
  - `protected` 기본 생성자(JPA 전용)와 필수 값을 받는 public 생성자를 둡니다.
  - setter 대신 의미가 드러나는 변경 메서드(예: `rename(...)`)를 씁니다. getter는 필요한 것만 직접 씁니다. Lombok은 쓰지 않습니다.
  - 모든 Entity는 `BaseEntity`(`support.persistence`)를 상속하고 `@SQLRestriction(BaseEntity.NOT_DELETED)`를 붙입니다. PK `id`, 감사 컬럼, `equals`, `hashCode`는 `BaseEntity`에 있으므로 Entity에서 따로 만들지 않습니다.
  - 임베디드 값 타입(`@Embeddable`)은 record로 만들어도 됩니다.
- Entity 필드에도 `@Field(Term.X, required)`를 붙입니다. DTO와 같은 표준 용어 사전을 씁니다.
  - 길이, 자릿수, 필수 여부는 용어와 `@Field`에만 적습니다. `@Column`에는 `length`, `precision`, `scale`, `nullable`을 쓰지 않습니다. 이 값들은 Hibernate가 DDL을 만들 때만 쓰고 스키마 검사(`validate`)에서는 보지 않으므로, 적어도 DB와 맞는지 보장해 주지 않기 때문입니다.
  - `@Column`은 컬럼 이름(`name`)이나 `updatable`, `insertable` 같은 매핑 정보가 필요할 때만 씁니다.
  - `EntityTermSchemaTests`가 모든 Entity 필드의 용어와 Flyway가 만든 실제 DB 컬럼을 비교합니다. 정확히 같아야 합니다.

    | 용어 종류 | DB 컬럼 |
    | --- | --- |
    | `text`, `code` | `varchar(용어 길이)` |
    | `date`(Java `String`) | `varchar(형식 길이)`. Java `LocalDate`면 `date` |
    | `number(p, s)` | `numeric(p, s)`. (19,0)은 `bigint`, (10,0)은 `integer`, (5,0)은 `smallint`도 됩니다. |
    | `dateTime` | `timestamp with time zone` |
    | `uuid` | `uuid` |
    | `bool` | `boolean` |
    | `required = true` | `not null`. 아니면 null 허용 |
  - `BaseEntity`의 id와 감사 컬럼도 시스템 용어(`ID`, `CREATED_BY`, `CREATED_AT` 등)를 씁니다.
- DAO는 `{리소스}Dao` 이름으로 `JpaRepository`를 상속한 인터페이스입니다. 구현은 Spring Data가 만듭니다.
- Entity와 DAO는 ServiceImpl 안에서만 다룹니다. Entity를 OutSvo로 바꾸는 일도 ServiceImpl에서 합니다. 트랜잭션(`@Transactional`)은 ServiceImpl 메서드에 붙입니다.

### 필드 메타 정보

DTO·SVO 필드의 한글명, 길이, 형식, 마스킹 등은 **표준 용어 사전**(`term/Term.java`)에 한 번만 정의합니다. 필드에서는 용어를 참조만 합니다.

```java
// term/Term.java
PERSON_NAME(text("이름", 50).mask(MaskType.NAME).example("홍길동")),
PHONE_NUMBER(text("전화번호", 13).pattern("^\\d{2,3}-\\d{3,4}-\\d{4}$").mask(MaskType.PHONE)),
BIRTH_DATE(date("생년월일", "yyyyMMdd").mask(MaskType.ALL)),
AMOUNT(number("금액", 15, 2)),

// DTO·SVO
public record CustomerInDto(
		@Field(value = Term.PERSON_NAME, required = true) String name,
		@Field(value = Term.PHONE_NUMBER, since = "2") String phone) { ... }
```

| 항목 | 정의하는 곳 | 내용 |
| --- | --- | --- |
| 한글명 | 용어 | 오류 메시지, Swagger 제목, 메타 API 라벨 |
| 종류 | 용어 | `text`, `code`, `number`, `date`, `dateTime`, `bool` |
| 길이 | 용어 | **바이트** 수. 인코딩은 `metcha.meta.charset` |
| 숫자 자릿수 | 용어 | `number(이름, 전체 자릿수, 소수 자릿수)` |
| 형식, 정규식 | 용어 | `date(이름, "yyyyMMdd")`, `.pattern(...)` |
| 마스킹 | 용어 | `.mask(NAME / PHONE / RRN / ACCOUNT / CARD / EMAIL / ALL)` |
| 공통코드 그룹 | 용어 | `code(이름, 길이, "그룹")`. 값 검사는 공통코드 기능이 생기면 붙입니다. |
| 암호화 대상 | 용어 | `.encrypt()`. 지금은 표시만 하며, 메타 API에는 내보내지 않습니다. |
| 설명, 예시 | 용어 | `.description(...)`, `.example(...)` |
| 필수 | 필드 | `@Field(required = true)`. InDto에서 검사합니다. |
| 도입 버전 | 필드 | `@Field(since = "2")`. 문서와 메타 API에만 표시합니다. |

#### 길이와 인코딩

길이는 `application.yaml`의 `metcha.meta.charset`(UTF-8, MS949, EUC-KR, 기본 UTF-8)으로 센 바이트 수입니다.

| 인코딩 | 한글 1자 | 길이 6에 들어가는 한글 | 길이 50에 들어가는 한글 |
| --- | --- | --- | --- |
| UTF-8 | 3바이트 | 2자 | 16자 |
| MS949 | 2바이트 | 3자 | 25자 |
| EUC-KR | 2바이트 | 3자 | 25자 |

- EUC-KR은 완성형 한글 2,350자만 표현합니다. `똠` 같은 글자는 "표현할 수 없는 문자" 오류가 납니다. MS949는 한글 11,172자를 모두 표현합니다.
- DB 컬럼(`varchar(n)`)은 문자 수 기준이므로 용어의 바이트 길이 이상으로 잡으면 됩니다.

#### 메타 정보를 쓰는 곳

- **입력 검증**: `@Valid InDto`이면 필수, 인코딩, 길이, 정규식, 날짜 형식, 숫자 자릿수를 검사합니다. 실패하면 400과 함께 필드별 오류를 돌려줍니다.
  ```json
  { "status": 400, "detail": "입력값이 올바르지 않습니다.",
    "errors": [ { "field": "name", "message": "이름은 50바이트(UTF-8) 이하여야 합니다. 현재 51바이트입니다." } ] }
  ```
- **Swagger 문서**: 한글명(title), 설명(바이트 길이, 자릿수, 형식, 도입 버전), `maxLength`, `pattern`, 예시, 필수 여부가 자동으로 들어갑니다.
- **개인정보 마스킹**: 마스킹 대상 필드가 있는 record는 `toString()`에서 `Masker.toString(this)`를 돌려줍니다. 로그에 `GreetingInDto[name=홍*동]`처럼 찍힙니다.
- **메타 API**: 웹 화면이 라벨, 필수 여부, 입력 길이 제한을 가져다 씁니다. 모든 API 버전에서 같은 응답을 줍니다.

  | 경로 | 내용 |
  | --- | --- |
  | `GET /api/v1/meta/terms` | 표준 용어 목록 |
  | `GET /api/v1/meta/models` | DTO(InDto, OutDto) 목록과 필드 |
  | `GET /api/v1/meta/models/{이름}` | DTO 하나. 예: `GreetingInDto` |

  SVO는 내부 모델이라 내보내지 않습니다. 응답의 `charset`으로 웹에서도 같은 방식으로 바이트를 셀 수 있습니다.

### 규칙 검사

`ArchitectureTests`(ArchUnit)가 아래 규칙을 검사합니다. 어기면 `npm test`가 실패합니다.

- 모델 애너테이션이 붙은 타입은 record이고, 이름이 애너테이션과 맞아야 합니다. 이름이 `InDto`/`OutDto`/`InSvo`/`OutSvo`로 끝나는 타입에는 해당 애너테이션을 붙여야 합니다.
- SVO는 DTO와 웹 계층(`org.springframework.web`, `jakarta.servlet`)에 의존하지 않습니다.
- `*Service`, `*ServiceImpl`은 DTO에 의존하지 않습니다.
- `@ApiController` 핸들러의 파라미터와 반환값 중 프로젝트 타입은 각각 `@InDto`, `@OutDto`여야 합니다.
- `*Service`는 인터페이스이고, 메서드는 `@InSvo`를 받고 `@OutSvo`를 돌려줍니다.
- `*ServiceImpl`은 `@Service`를 붙이고, `Impl`을 뺀 이름의 인터페이스를 구현합니다.
- `@Entity`는 이름이 `*Entity`이고 `BaseEntity`를 상속해야 합니다. `*Entity`에는 `@Entity`를 붙입니다(`@MappedSuperclass` 제외).
- 모든 `@Entity`에는 `@SQLRestriction(BaseEntity.NOT_DELETED)`를 붙여야 합니다.
- Entity(`@MappedSuperclass` 포함)의 모든 컬럼 필드에는 `@Field`가 있어야 하고, `@Column`에 `length`, `precision`, `scale`, `nullable`을 쓰지 않습니다.
- `*Dao`는 Spring Data `Repository`를 상속한 인터페이스이고, `*ServiceImpl`만 사용합니다.
- DAO의 `delete*` 메서드를 호출하지 않습니다(물리 삭제 금지).
- 컨트롤러와 DTO·SVO는 Entity, `jakarta.persistence`, Spring Data에 의존하지 않습니다.
- DTO·SVO의 모든 필드에는 `@Field`가 있어야 합니다(프레임워크 `support` 패키지 제외).
- DTO·SVO는 `jakarta.validation.constraints`(`@Size`, `@NotBlank` 등)를 쓰지 않습니다.
- 마스킹 대상 필드가 있는 DTO·SVO는 `toString()`에서 `Masker.toString(this)`를 호출합니다.
