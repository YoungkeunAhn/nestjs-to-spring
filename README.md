# nestjs-to-spring

NestJS 개발자가 Spring을 공부하면서 헷갈린 것을 **질문 하나, 테스트 하나**로 남기는 저장소입니다.
코드를 다 읽을 필요 없이, 아래 표에서 궁금한 질문의 테스트만 열어 보면 됩니다.

## 질문과 답

| # | 질문 | 확인한 답 | 테스트 |
|---|---|---|---|
| 1 | 테이블 이름을 왜 `users`로 지었나? | `user`는 PostgreSQL 예약어라 `create table user`가 구문 오류로 실패한다 | [Q1](src/test/java/com/example/study/Q1ReservedWordTest.java) |
| 2 | `UserRepository`에 구현이 없는데 왜 동작하나? | Spring이 실행 중에 프록시를 만든다. 메서드 이름에 오타가 있으면 호출 전에 실패한다 | [Q2](src/test/java/com/example/study/Q2EmptyRepositoryTest.java) |
| 3 | `readOnly = true` 클래스에서 쓰기 메서드의 `@Transactional`을 빼먹으면? | **예외 없이 UUID까지 돌아오는데 저장은 안 된다** | [Q3](src/test/java/com/example/study/Q3ReadOnlyTransactionTest.java) |
| 4 | Bean은 어떻게 등록되나? | 내가 만든 클래스는 `@Service`로 자동, 가져다 쓰는 클래스는 `@Bean`으로 직접 | [Q4](src/test/java/com/example/study/Q4BeanRegistrationTest.java) |
| 5 | 세션은 언제 만들어지나? | `HttpSession`을 파라미터로 받으면 **로그인에 실패해도** 생긴다. `getSession(false)`는 만들지 않는다 | [Q5](src/test/java/com/example/study/Q5SessionTest.java) |
| 6 | LAZY와 EAGER는 쿼리가 몇 번 나가나? | 항목 3건 기준 LAZY는 1번, 연관 엔티티를 읽으면 4번. `@ManyToOne` 기본값(EAGER)은 안 읽어도 4번. `join fetch`는 1번 | [Q6](src/test/java/com/example/study/Q6LazyLoadingTest.java) |
| 7 | 주문 3건(항목 6개)을 조회하면 쿼리가 몇 번 나가나? | `findAll()`은 10번, `join fetch`는 1번. **Hibernate 7.4부터는 컬렉션 `join fetch`에 페이징을 걸어도 DB에서 자른다** | [Q7](src/test/java/com/example/study/Q7OrderListTest.java) |
| 8 | 조회 코드를 바꾸지 않고 N+1을 줄이려면? | `default_batch_fetch_size`를 켜면 10번이 3번이 된다 | [Q8](src/test/java/com/example/study/Q8BatchFetchTest.java) |

## NestJS로 치면

| NestJS | Spring | 이 저장소에서 |
|---|---|---|
| `providers: [UserService]` | `@Service` | [UserService](src/main/java/com/example/study/user/UserService.java) |
| `providers: [{ provide, useFactory }]` | `@Configuration` + `@Bean` | [PasswordConfig](src/main/java/com/example/study/global/config/PasswordConfig.java) |
| TypeORM `Repository<User>` | `JpaRepository<User, UUID>` | [UserRepository](src/main/java/com/example/study/user/UserRepository.java) |
| class DTO + `class-validator` | `record` + `@Valid` | [SignUpRequest](src/main/java/com/example/study/user/dto/SignUpRequest.java) |
| Exception Filter | `@RestControllerAdvice` | [GlobalExceptionHandler](src/main/java/com/example/study/global/exception/GlobalExceptionHandler.java) |
| `req.session` | `HttpSession` | [UserController](src/main/java/com/example/study/user/UserController.java) |

## 실행

Java 21만 있으면 됩니다. 테스트용 PostgreSQL은 테스트가 직접 띄웁니다.

```bash
./gradlew test
./gradlew test --tests '*Q3*'   # 질문 하나만
```

Spring Boot 4.2.1 · Spring Data JPA · PostgreSQL

## 글

- [NestJS 개발자가 공부하는 Spring 파헤치기: Bean, DI, AOP](https://youngkeunahn.github.io/posts/nestjs-developer-spring-ioc-di-aop/)
- [NestJS 개발자의 Spring 파헤치기: User API를 만들며 헷갈린 것들](https://youngkeunahn.github.io/posts/nestjs-developer-spring-user-api/) — 질문 1~5
- [NestJS 개발자의 Spring 파헤치기: LAZY, EAGER와 N+1 문제](https://youngkeunahn.github.io/posts/nestjs-developer-spring-lazy-eager-n-plus-1/) — 질문 6~8
