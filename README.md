# Givon 백엔드

Givon 물품 기부 플랫폼의 Spring Boot REST API입니다. 현재 서버 소스에는 회원가입·로그인·내 정보와 사용자 관리 API가 있습니다. 기관·기부·배송의 구현 상태는 [현재 상태](docs/CURRENT_STATUS.md)를 참고하세요.

## 개발 환경

- JDK 17과 Maven이 필요합니다. IntelliJ에서 이 저장소의 `pom.xml`을 Maven 프로젝트로 열고 Project SDK를 17로 지정합니다. Maven Wrapper는 포함되어 있지 않습니다.
- 현재 런타임 설정과 Mapper는 Oracle을 사용합니다. 개발 기준 DB와 접속 환경을 확인한 뒤 실행합니다. `src/main/resources/schema.sql`은 주석으로 작성된 예시입니다.
- DB URL·사용자·비밀번호와 JWT 서명 설정은 `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `APP_JWT_SECRET` 환경변수로 주입합니다. 실제 값은 공유 문서나 Git에 기록하지 않습니다.

## 로컬 환경 설정

저장소 루트의 `.env.example`을 `.env`로 복사하고 변수 네 개를 채웁니다. Spring Boot는 작업 디렉터리의 `.env`를 Java properties 파일로 읽습니다. IntelliJ 실행 구성의 **Working directory**는 백엔드 저장소 루트로 지정합니다.

- 각 줄은 `KEY=value` 형식으로 쓰고 따옴표나 `export`를 붙이지 않습니다. 값에 역슬래시 자체가 필요하면 `\\`로 씁니다. Windows Wallet 경로에는 `D:/Oracle/Wallet`처럼 슬래시를 사용합니다.
- `.env`는 Git에서 제외되는 평문 파일입니다. 공유할 예시 값은 `.env.example`에 둡니다. 같은 이름의 실행 환경변수가 있으면 파일 값보다 우선합니다.

- 로컬 Oracle을 사용할 때 JDBC URL은 `jdbc:oracle:thin:@//localhost:1521/XEPDB1`입니다.
- Oracle Cloud에서는 OCI 콘솔에서 해당 인스턴스의 JDBC 연결 정보를 확인합니다. Autonomous AI Database의 TLS와 mTLS는 연결 요구사항이 다릅니다. Wallet을 쓰는 경우 프로젝트 밖에 보관합니다. [Oracle JDBC Thin 연결 안내](https://docs.oracle.com/en-us/iaas/autonomous-database-serverless/doc/connect-jdbc-thin.html)
- JWT 키에는 새로 생성한 충분히 긴 랜덤 값을 사용합니다. 기존 키를 바꾸면 이전에 발급된 토큰은 다시 로그인해야 합니다.

## 실행 및 검증

승인된 개발 환경에서 저장소 루트를 기준으로 실행합니다. 기본 포트는 `8080`입니다.

| 명령 | 용도 |
|---|---|
| `mvn spring-boot:run` | 개발 서버 시작 |
| `mvn test` | Maven 테스트 단계 실행 |
| `mvn package` | 애플리케이션 패키징 |

## 프로젝트 문서

- [AGENTS.md](AGENTS.md)와 [RULES.md](RULES.md)는 협업·개발 규칙입니다.
- [ARCHITECTURE.md](ARCHITECTURE.md)는 백엔드 구조를 설명합니다.
- [FRONTEND_AUTH_CONTRACT.md](FRONTEND_AUTH_CONTRACT.md)는 프론트와 백엔드가 공유하는 인증 계약 원본입니다. 계약 변경 시 컨트롤러, DTO, 프론트 호출과 함께 확인합니다.
- [docs/CURRENT_STATUS.md](docs/CURRENT_STATUS.md)는 진행 상태, 미해결 결정, 다음 작업의 공통 기록입니다.
- [데이터베이스 설계](docs/DATABASE_DESIGN.md)와 [Oracle 생성 SQL 초안](docs/sql/oracle_schema_draft.sql)에서 테이블 관계와 결제·구매·수령 흐름을 확인할 수 있습니다.

프론트는 별도의 `Givon_Front` Git 저장소입니다. 두 저장소를 같은 상위 폴더에 clone하면 IntelliJ에서 프론트를 외부 모듈로 추가하고 상대 경로로 공통 문서를 찾을 수 있습니다.
