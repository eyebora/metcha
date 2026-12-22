# metcha

Spring Boot 4.1과 React로 만드는 API 개발 프레임워크. 사용법과 규칙의 자세한 설명은 README.md에 있다.

## 구성

- `metcha-api/`: Spring Boot 4.1, Java 25, Gradle(Kotlin DSL). 패키지 `io.github.eyebora.metcha.api`
- `metcha-web/`: React, TypeScript, Vite. 개발 서버가 `/api`를 8080으로 프록시한다.
- 루트 `package.json`: npm 워크스페이스(`metcha-web`)와 실행 스크립트

## 명령어 (루트에서)

- `npm install`: 웹 의존성까지 설치
- `npm run dev`: API(8080)와 웹(5173)을 함께 실행. 각각은 `dev:api`, `dev:web`
- `npm test`: API 테스트 (`metcha-api/gradlew test`)
- `npm run build`: API와 웹 빌드
- `npm run lint`: 웹 lint (oxlint)

작업을 마치기 전에 `npm test`와 `npm run build`를 통과시킨다.

## API 버전 관리

- Spring Boot 4 내장 API 버전 관리를 쓴다. 버전은 URL 경로 `/api/v{version}/...`로 지정한다.
- 컨트롤러에는 `@RestController` 대신 `@ApiController("/리소스")`를 붙인다. `/api/v{version}` 접두사가 자동으로 붙는다.
- 핸들러마다 `@GetMapping(version = "1")`처럼 버전을 적는다. `"1.1+"`는 해당 버전 이상을 뜻한다.
- 새 버전을 추가할 때는 두 곳을 함께 고친다.
  - `application.yaml`의 `spring.mvc.apiversion.supported`
  - `support/version/ApiDocsConfig`의 Swagger 그룹
- 컨트롤러 클래스와 핸들러 메서드는 package-private으로 둔다.

## 계층 구조

- Controller → Service(인터페이스) → ServiceImpl. 흐름은 `InDto.toSvo()` → `Service(InSvo)` → `OutSvo` → `OutDto.from(OutSvo)`.
- `GreetingService`는 public 인터페이스, `GreetingServiceImpl`은 `@Service`를 붙인 package-private 클래스.
- API 버전은 웹 계층에서만 다룬다. 버전이 달라도 Service와 SVO는 같은 것을 쓰고, 차이는 OutDto에서만 낸다.
- 현재 시각은 `Clock` 빈으로 얻는다(`Instant.now(clock)`). 테스트에서는 `Clock.fixed`를 쓴다.

## 모델 타입 (DTO·SVO)

- 컨트롤러 요청 `{리소스}InDto`(`@InDto`), 응답 `{리소스}OutDto`(`@OutDto`), 서비스 입력 `{리소스}InSvo`(`@InSvo`), 결과 `{리소스}OutSvo`(`@OutSvo`).
- 모두 `record`로 만들고 해당 애너테이션(`support.model`)을 붙인다. VO 클래스나 Lombok은 쓰지 않는다.
- DTO는 한 버전 전용이면 끝에 `V{버전}`을 붙인다(`GreetingOutDtoV2`). 여러 버전이 쓰면 붙이지 않는다. SVO에는 버전을 붙이지 않는다.
- 기능 패키지(예: `greeting`)에 파일 하나씩 둔다.
- 변환은 웹 계층에서: `InDto.toSvo()`, `OutDto.from(OutSvo)`. SVO와 Service는 DTO를 import하지 않는다.
- 웹 입력 검증은 InDto 컴포넌트의 Bean Validation 애너테이션과 컨트롤러 파라미터의 `@Valid`로 한다. 서비스 불변 조건은 InSvo compact 생성자에서 확인한다.
- 기본값과 정규화는 compact 생성자에서 한다. 컬렉션은 `List.copyOf()` 등으로 불변으로 만든다.
- GET은 InDto를 애너테이션 없이 받는다(쿼리 파라미터 바인딩). `@ModelAttribute`나 `@ParameterObject`는 붙이지 않는다. Swagger 표시는 `springdoc.default-flat-param-object`가 맡는다. POST/PUT은 `@RequestBody`.
- 엔티티나 도메인 객체를 그대로 응답하지 않는다.
- PATCH처럼 "필드 누락"과 "null"을 구분해야 하면 record로 처리하지 말고 사용자와 방식을 먼저 정한다.
- 위 규칙의 대부분은 `ArchitectureTests`(ArchUnit)가 검사한다. 규칙을 바꾸면 이 테스트와 README도 함께 고친다. 테스트를 통과시키려고 규칙을 느슨하게 만들지 않는다.

## 코드 스타일

- Java: 탭 들여쓰기(Spring 스타일). Javadoc과 주석은 한국어로 짧게 쓴다.
- 새 엔드포인트에는 MockMvc 테스트를, 새 ServiceImpl에는 단위 테스트를 함께 추가한다. 버전별 응답 차이와 검증 실패(400)를 확인한다.
- 커밋 작성자는 GitHub noreply 주소(저장소 로컬 git 설정)를 쓴다.
