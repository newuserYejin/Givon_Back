# Givon 현재 상태

## 기준과 검증 범위

분석 기준은 백엔드 `main`의 `4d2187b`, 프론트 `main`의 `5e08870`입니다. 기준 커밋의 Git 상태와 소스·설정을 조회했습니다. 이 문서 작업에서는 애플리케이션 시작, 빌드, 테스트, DB 접속을 수행하지 않았습니다.

## 확인된 구현

| 영역 | 상태와 근거 |
|---|---|
| 인증 | 백엔드 가입·로그인·내 정보와 프론트 호출 경로가 구현됨. `AuthController.java`, `AuthServiceImpl.java`, 프론트 `src/api/auth.ts` |
| 사용자 관리 | 서버 CRUD, 프론트 관리자 목록 조회 경로가 구현됨. `UserController.java`, 프론트 `src/pages/admin/UserList.tsx` |
| 기관·기부·상태 | 프론트 화면과 메모리 mock이 있음. 대응 서버 API와 영속 모델은 기준 소스에서 확인되지 않음. 프론트 `src/api/orgs.ts`, `src/api/mock.ts` |

## 다음 작업

| 우선순위 | 항목 | 선행 결정 또는 완료 기준 |
|---|---|---|
| P0 | 인증 로그의 민감 필드 제거와 외부 설정 검증 | DB·JWT 값을 환경변수로 외부화함. 개발 환경에서 실행 검증과 설정값 교체 여부 확인이 남음. `AuthServiceImpl.java`, 인증 DTO, `User.java`의 민감 로그 점검도 남음 |
| P0 | 사용자 API 서버 인가 | 역할과 본인 접근 정책 합의. `SecurityConfig.java`와 `UserController.java`의 경로·메서드별 허용 및 거부를 검증 |
| P1 | DB와 인증 실행 기준 | OCI Oracle 26ai JDBC 연결 확인. 스키마 적용 승인과 생성 ID, 이메일 중복, 가입·로그인·내 정보 검증이 남음 |
| P1 | 기부 데모 모드와 실연동 오류 | 데모 범위 합의. 프론트 `src/api/orgs.ts`와 기부 화면에서 실연동 실패가 접수 성공으로 표시되지 않도록 검증 |
| P2 | 첫 실제 기부 흐름 | [데이터베이스 설계](DATABASE_DESIGN.md) 합의 완료. Oracle 스키마 적용 승인, 기존 사용자 생성 경로 호환성 검토, 기부·테스트 결제·구매·수령 API 구현과 검증이 남음 |

사용자 관리 권한표, 기관·관리자 계정 발급 방식, 프론트 `dist`의 배포 역할은 논의 중입니다.

[Oracle 26ai 생성 SQL 초안](sql/oracle_schema_draft.sql)은 파일로 정리했으며 OCI에 적용하지 않았습니다. 가입·로그인 검증 전에는 비밀번호 없이 사용자를 생성하는 기존 CRUD 경로와 초안의 `users.password NOT NULL`이 충돌하는지 확인해야 합니다.

## 세션 인수인계

진행 중인 구현 또는 교차 작업이 생기면 작업 ID, 양쪽 브랜치·기준 커밋, 마지막 검증과 미실행 항목, 남은 결정, 다음 행동을 기록합니다. 완료 시 Git 또는 PR 참조를 연결하고 진행 항목을 정리합니다. 인증 API 계약은 [백엔드 원본](../FRONTEND_AUTH_CONTRACT.md)을 사용합니다.
