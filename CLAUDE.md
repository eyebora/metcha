# metcha

Spring Boot 4.1과 React로 만드는 API 개발 프레임워크. 사용법과 규칙의 자세한 설명은 README.md에 있다.

## 구성

- `metcha-api/`: Spring Boot 4.1, Java 25, Gradle(Kotlin DSL), Spring Data JPA, Flyway. 패키지 `io.github.eyebora.metcha.api`
- `metcha-web/`: React, TypeScript, Vite. 개발 서버가 `/api`를 8080으로 프록시한다.
- 루트 `package.json`: npm 워크스페이스(`metcha-web`)와 실행 스크립트

## 명령어 (루트에서)

- `npm install`: 웹 의존성까지 설치
- `npm run dev`: API(8080)와 웹(5173)을 함께 실행. 각각은 `dev:api`, `dev:web`
- `npm test`: API 테스트 (`metcha-api/gradlew test`)
- `npm run build`: API와 웹 빌드
- `npm run lint`: 웹 lint (oxlint)

작업을 마치기 전에 `npm test`와 `npm run build`를 통과시킨다.

## 프로파일과 DB

- `local`(기본): H2 메모리, PostgreSQL 호환 모드. `dev`, `prod`: PostgreSQL. 접속 정보는 환경 변수 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`로만 받는다. 저장소가 공개이므로 접속 정보나 비밀번호를 파일에 쓰지 않는다.
- 스키마는 Flyway(`src/main/resources/db/migration/V{번호}__{설명}.sql`)로만 바꾼다. `ddl-auto`는 `validate`로 둔다.
- 이미 커밋된 마이그레이션 파일은 고치지 않는다. 변경은 새 버전 파일로 추가한다.
- SQL은 H2(PostgreSQL 모드)와 PostgreSQL에서 모두 동작해야 한다. 한쪽 전용 문법을 쓰지 않는다.
- 테스트는 local 프로파일(H2)로 돈다. 이 PC에는 PostgreSQL과 Docker가 없다.

## API 버전 관리

- Spring Boot 4 내장 API 버전 관리를 쓴다. 버전은 URL 경로 `/api/v{version}/...`로 지정한다.
- 컨트롤러에는 `@RestController` 대신 `@ApiController("/리소스")`를 붙인다. `/api/v{version}` 접두사가 자동으로 붙는다.
- 핸들러마다 `@GetMapping(version = "1")`처럼 버전을 적는다. `"1.1+"`는 해당 버전 이상을 뜻한다.
- 새 버전을 추가할 때는 두 곳을 함께 고친다.
  - `application.yaml`의 `spring.mvc.apiversion.supported`
  - `support/version/ApiDocsConfig`의 Swagger 그룹
- 컨트롤러 클래스와 핸들러 메서드는 package-private으로 둔다.

## 필드 메타 정보 (표준 용어)

- DTO·SVO의 모든 record 컴포넌트에 `@Field(Term.X)`를 붙인다. 필수는 `required = true`, 새 버전에서 생긴 필드는 `since = "2"`.
- 한글명, 길이, 종류, 자릿수, 형식, 정규식, 마스킹, 공통코드, 암호화, 설명, 예시는 `term/Term.java`에만 정의한다. 필드마다 따로 적지 않는다.
- 맞는 용어가 없으면 `Term`에 새 용어를 추가한다. 비슷한 용어가 이미 있으면 그것을 쓴다. 용어 이름은 영문 대문자 스네이크 케이스, 한글명은 사용자에게 보일 말로 쓴다.
- 길이는 바이트 수다. `metcha.meta.charset`(UTF-8 기본, MS949, EUC-KR)으로 센다. UTF-8 한글 3바이트, MS949·EUC-KR 한글 2바이트. DB 컬럼 `varchar(n)`은 용어 길이 이상으로 잡는다.
- 마스킹 대상 필드(`mask != NONE`)가 있는 record는 `toString()`을 `return Masker.toString(this);`로 바꾼다.
- 메타 API(`/api/v{n}/meta/terms`, `/meta/models`, `/meta/models/{name}`)는 DTO와 용어만 내보낸다. SVO와 암호화 여부는 내보내지 않는다.
- 입력 검증 실패는 `ApiExceptionHandler`가 Problem Detail(400) + `errors[{field, message}]`로 응답한다.

## 계층 구조

- Controller → Service(인터페이스) → ServiceImpl. 흐름은 `InDto.toSvo()` → `Service(InSvo)` → `OutSvo` → `OutDto.from(OutSvo)`.
- `GreetingService`는 public 인터페이스, `GreetingServiceImpl`은 `@Service`를 붙인 package-private 클래스.
- API 버전은 웹 계층에서만 다룬다. 버전이 달라도 Service와 SVO는 같은 것을 쓰고, 차이는 OutDto에서만 낸다.
- Entity와 Dao는 ServiceImpl 안에서만 쓴다. Entity → OutSvo 변환도 ServiceImpl에서 한다. `@Transactional`은 ServiceImpl 메서드에 붙인다.
- 현재 시각은 `Clock` 빈으로 얻는다(`Instant.now(clock)`). 테스트에서는 `Clock.fixed`를 쓴다.

## 모델 타입 (DTO·SVO)

- 컨트롤러 요청 `{리소스}InDto`(`@InDto`), 응답 `{리소스}OutDto`(`@OutDto`), 서비스 입력 `{리소스}InSvo`(`@InSvo`), 결과 `{리소스}OutSvo`(`@OutSvo`).
- 모두 `record`로 만들고 해당 애너테이션(`support.model`)을 붙인다. VO 클래스나 Lombok은 쓰지 않는다.
- DTO는 한 버전 전용이면 끝에 `V{버전}`을 붙인다(`GreetingOutDtoV2`). 여러 버전이 쓰면 붙이지 않는다. SVO에는 버전을 붙이지 않는다.
- 기능 패키지(예: `greeting`)에 파일 하나씩 둔다.
- 변환은 웹 계층에서: `InDto.toSvo()`, `OutDto.from(OutSvo)`. SVO와 Service는 DTO를 import하지 않는다.
- 웹 입력 검증은 `@Field` 메타 정보로 한다. 컨트롤러 파라미터에 `@Valid`만 붙인다. `@Size`, `@NotBlank` 등 `jakarta.validation.constraints`는 DTO·SVO에 쓰지 않는다. 서비스 불변 조건은 InSvo compact 생성자에서 확인한다.
- 기본값과 정규화는 compact 생성자에서 한다. 컬렉션은 `List.copyOf()` 등으로 불변으로 만든다.
- GET은 InDto를 애너테이션 없이 받는다(쿼리 파라미터 바인딩). `@ModelAttribute`나 `@ParameterObject`는 붙이지 않는다. Swagger 표시는 `springdoc.default-flat-param-object`가 맡는다. POST/PUT은 `@RequestBody`.
- 엔티티나 도메인 객체를 그대로 응답하지 않는다.
- PATCH처럼 "필드 누락"과 "null"을 구분해야 하면 record로 처리하지 말고 사용자와 방식을 먼저 정한다.
- 위 규칙의 대부분은 `ArchitectureTests`(ArchUnit)가 검사한다. 규칙을 바꾸면 이 테스트와 README도 함께 고친다. 테스트를 통과시키려고 규칙을 느슨하게 만들지 않는다.

## Entity와 DAO

- Entity: `{리소스}Entity`, `@Entity`를 붙인 일반 클래스(record 불가). `BaseEntity`를 반드시 상속한다. `protected` 기본 생성자, 필수 값 생성자, 필요한 getter만. setter 대신 의미 있는 변경 메서드. Lombok 금지.
- 모든 `@Entity`에 `@SQLRestriction(BaseEntity.NOT_DELETED)`를 붙인다.
- 감사 컬럼(`created_by/at`, `updated_by/at`, `deleted_by/at`)은 `BaseEntity`에 있다. Entity에서 직접 채우지 않는다. 사용자 id는 `JpaAuditingConfig`의 `AuditorAware`(지금은 고정값 `system`), 시각은 `Clock` 빈에서 온다.
- 삭제는 논리 삭제만 한다: `entity.delete()`. DAO의 `delete*`, `deleteAll*`, 벌크 `delete` 쿼리는 쓰지 않는다.
- 새 테이블 DDL에는 감사 컬럼 6개를 넣는다(용어 `CREATED_BY` 등과 일치)(`created_*`, `updated_*`는 not null, `deleted_*`는 null 허용). 사용자 id는 `varchar(100)`, 시각은 `timestamp with time zone`.
- PK는 `BaseEntity`의 UUIDv7 `id`(`@UuidGenerator(style = VERSION_7)`)다. Entity에 `@Id`, `equals`, `hashCode`를 따로 두지 않는다. DDL 컬럼은 `id uuid primary key`, FK도 `uuid`. DB 쪽 기본값(`gen_random_uuid()` 등)은 쓰지 않는다.
- Entity 필드에도 `@Field(Term.X, required = …)`를 붙인다(DTO와 같은 사전). `@Column`에는 `length`, `precision`, `scale`, `nullable`을 쓰지 않는다. `@Column`은 `name`, `updatable`, `insertable`이 필요할 때만.
- Flyway DDL은 용어와 정확히 같게 쓴다: text/code `varchar(길이)`, number `numeric(p,s)`(19,0=bigint, 10,0=integer 허용), dateTime `timestamp with time zone`, uuid `uuid`, `required = true` ↔ `not null`. `EntityTermSchemaTests`가 검사한다.
- `@Embeddable` 값 타입은 record로 만들어도 된다.
- DAO: `{리소스}Dao extends JpaRepository<{리소스}Entity, UUID>` 인터페이스. 복잡한 쿼리는 `@Query`로 쓴다.
- Entity 필드를 바꾸면 Flyway 마이그레이션도 함께 추가한다.

## 코드 스타일

- Java: 탭 들여쓰기(Spring 스타일). Javadoc과 주석은 한국어로 짧게 쓴다.
- 새 엔드포인트에는 MockMvc 테스트를, 새 ServiceImpl에는 `@DataJpaTest` + `@Import({ServiceImpl, JpaAuditingConfig, 고정 Clock})` 테스트를 함께 추가한다. 버전별 응답 차이와 검증 실패(400)를 확인한다.
- 커밋 작성자는 GitHub noreply 주소(저장소 로컬 git 설정)를 쓴다.
