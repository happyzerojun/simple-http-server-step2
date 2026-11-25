<div align="center">
  <img width="160" height="160" alt="서버 캐릭터 2단계" src="images/logo.png" />
  <h1>simple-http-server step2</h1>
  <p><strong>단일 스레드 연결 처리</strong></p>
  <p>클라이언트 연결마다 스레드를 만들어 "hello java" 페이지를 응답하는 HTTP 서버입니다.<br/>
  Java 소켓으로 HTTP 서버를 단계별로 구현하는 수업 과제의 2단계입니다.<br/>
  📅 <b>개발 기간</b> : 2026.10.15</p>
</div>

## 구현 내용

- `SimpleHttpServer`가 `ServerSocket`(기본 포트 8080)으로 연결을 받고, 연결마다 `HttpRequestHandler` 스레드를 시작합니다.
- `HttpRequestHandler`가 요청 헤더를 빈 줄까지 읽고 `HTTP/1.0 200 OK` 응답과 `<h1>hello java</h1>` 본문을 보냅니다.
- `Content-Length`는 UTF-8 바이트 수로 계산하고, 소켓과 스트림은 try-with-resources로 닫습니다.
- 생성자에서 음수 포트, null 소켓, 닫힌 소켓을 `IllegalArgumentException`·`NullPointerException`으로 막습니다.

## 화면

서버를 띄우고 브라우저에서 확인한 결과입니다.

| / 요청: hello java 응답 |
|---|
| <img alt="/ 요청: hello java 응답" src="images/screen-root.png" /> |

## Tech Stacks

| 구분 | 기술 스택 |
|---|---|
| **Backend** | ![Java](https://img.shields.io/badge/Java_21-007396?style=flat&logo=openjdk&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white) ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat&logo=junit5&logoColor=white) ![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=flat) ![Logback](https://img.shields.io/badge/Logback-1D1D1D?style=flat) |

## 디렉터리 구조

`src/main/java/com/nhnacademy/` 아래입니다.

| 경로 | 내용 |
|---|---|
| `App.java` | 서버 시작 |
| `http/SimpleHttpServer.java` | 연결 수락, 스레드 생성 |
| `http/HttpRequestHandler.java` | 요청 읽기, 응답 쓰기 |

테스트는 `src/test/java`에 있습니다. `SimpleHttpServerConstructorTest`, `SimpleHttpServerTest`.

## 실행 방법

Java 21과 Maven이 필요합니다.

```bash
mvn test
```

`App` 클래스의 `main`을 실행하면 서버가 8080 포트에서 시작합니다.
