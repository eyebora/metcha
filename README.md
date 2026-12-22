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
- 웹 입력 검증은 InDto의 record 컴포넌트에 Bean Validation 애너테이션으로 하고, 컨트롤러 파라미터에 `@Valid`를 붙입니다. 서비스가 반드시 지켜야 할 조건은 InSvo의 compact 생성자에서 확인합니다.
- 기본값과 정규화는 compact 생성자에서 처리합니다. 컬렉션은 `List.copyOf()`로 복사해 불변으로 만듭니다.
- GET 요청은 InDto를 애너테이션 없이 받습니다. 쿼리 파라미터가 필드에 바인딩되고, Swagger에도 필드별 파라미터로 표시됩니다(`springdoc.default-flat-param-object`). POST/PUT 요청은 `@RequestBody`로 받습니다.
- 엔티티나 도메인 객체를 응답으로 그대로 돌려주지 않습니다.
- PATCH처럼 "값을 보내지 않음"과 "null을 보냄"을 구분해야 하는 요청은 예외입니다. 이런 경우는 따로 설계합니다.

```java
@InDto
public record GreetingInDto(@Size(max = 50) String name) {

	GreetingInSvo toSvo() {
		return new GreetingInSvo(name);
	}
}

@OutDto
public record GreetingOutDtoV1(String message) {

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

- Entity는 `{리소스}Entity` 이름의 일반 클래스로 만듭니다. JPA가 기본 생성자, 필드 변경, 프록시 상속을 쓰기 때문에 record로는 만들 수 없습니다.
  - `protected` 기본 생성자(JPA 전용)와 필수 값을 받는 public 생성자를 둡니다.
  - setter 대신 의미가 드러나는 변경 메서드(예: `rename(...)`)를 씁니다. getter는 필요한 것만 직접 씁니다. Lombok은 쓰지 않습니다.
  - `equals`는 id로 비교하고, `hashCode`는 클래스 기준 상수를 돌려줍니다.
  - 임베디드 값 타입(`@Embeddable`)은 record로 만들어도 됩니다.
- DAO는 `{리소스}Dao` 이름으로 `JpaRepository`를 상속한 인터페이스입니다. 구현은 Spring Data가 만듭니다.
- Entity와 DAO는 ServiceImpl 안에서만 다룹니다. Entity를 OutSvo로 바꾸는 일도 ServiceImpl에서 합니다. 트랜잭션(`@Transactional`)은 ServiceImpl 메서드에 붙입니다.

### 규칙 검사

`ArchitectureTests`(ArchUnit)가 아래 규칙을 검사합니다. 어기면 `npm test`가 실패합니다.

- 모델 애너테이션이 붙은 타입은 record이고, 이름이 애너테이션과 맞아야 합니다. 이름이 `InDto`/`OutDto`/`InSvo`/`OutSvo`로 끝나는 타입에는 해당 애너테이션을 붙여야 합니다.
- SVO는 DTO와 웹 계층(`org.springframework.web`, `jakarta.servlet`)에 의존하지 않습니다.
- `*Service`, `*ServiceImpl`은 DTO에 의존하지 않습니다.
- `@ApiController` 핸들러의 파라미터와 반환값 중 프로젝트 타입은 각각 `@InDto`, `@OutDto`여야 합니다.
- `*Service`는 인터페이스이고, 메서드는 `@InSvo`를 받고 `@OutSvo`를 돌려줍니다.
- `*ServiceImpl`은 `@Service`를 붙이고, `Impl`을 뺀 이름의 인터페이스를 구현합니다.
- `@Entity`는 이름이 `*Entity`여야 하고, `*Entity`에는 `@Entity`를 붙입니다.
- `*Dao`는 Spring Data `Repository`를 상속한 인터페이스이고, `*ServiceImpl`만 사용합니다.
- 컨트롤러와 DTO·SVO는 Entity, `jakarta.persistence`, Spring Data에 의존하지 않습니다.
