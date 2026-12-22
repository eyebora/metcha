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
	GreetingV1 greetV1() { ... }

	@GetMapping(version = "2")
	GreetingV2 greetV2() { ... }
}
```

- `version = "1.1+"`처럼 쓰면 해당 버전 이상에 모두 대응합니다.
- 지원하는 버전 목록은 `application.yaml`의 `spring.mvc.apiversion.supported`에 있습니다. 목록에 없는 버전으로 요청하면 400을 돌려줍니다.
- 새 버전을 추가하려면 `supported`에 버전을 넣고 `ApiDocsConfig`에 문서 그룹을 추가합니다.

API 문서는 http://localhost:8080/swagger-ui.html 에서 볼 수 있고, 버전별(v1, v2)로 나뉘어 있습니다.
