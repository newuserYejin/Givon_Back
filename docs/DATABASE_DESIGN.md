# Givon 데이터베이스 설계

[Oracle 26ai 생성 SQL 초안](sql/oracle_schema_draft.sql)은 검토 및 수동 적용을 위한 파일이다. OCI 적용과 DDL 실행 검증은 별도 승인 후 진행한다.

## 테이블과 논리적 연결

기본 PK는 `id`다. `organization_members`는 `(organization_id, user_id)` 복합 PK를 사용한다. 연결 컬럼은 DB에 FK를 선언하지 않는다. 도메인 서비스가 대상의 존재, 동일 기관 및 소속 권한을 확인한다.

| 테이블 | 역할 | PK 외 필수 컬럼 | 논리적 연결 |
|---|---|---|---|
| `users` | 기부자·기관 담당자·관리자 계정 | `name`, `email`, `password`, `role`, `created_at`, `updated_at` | 없음 |
| `organizations` | 기부 수령 기관과 배송 정보 | `name`, `status`, `created_at`, `updated_at` | 없음 |
| `organization_members` | 담당자 소속 관계 | `created_at` | `organization_id → organizations.id`, `user_id → users.id` |
| `catalog_items` | 관리자가 공개한 기부 가능 상품과 기준 단가 | `name`, `unit`, `donation_unit_price_krw`, `is_active`, `created_at`, `updated_at` | 없음 |
| `item_requests` | 기관이 등록 상품 한 종류에 대해 올린 기부 요청 | `organization_id`, `catalog_item_id`, `requested_by_user_id`, `target_quantity`, `reserved_quantity`, `funded_quantity`, `status`, `created_at`, `updated_at` | 기관, 등록 상품, 요청 담당자 |
| `catalog_item_requests` | 기관이 관리자에게 제출한 미등록 상품 추가 요청 | `organization_id`, `requested_by_user_id`, `requested_name`, `reason`, `status`, `created_at` | 기관, 요청·검토 담당자, 승인 시 `resolved_catalog_item_id → catalog_items.id` |
| `donations` | 여러 기관 품목을 한 번에 결제하는 기부 | `donor_user_id`, `donor_display_name`, `total_amount_krw`, `payment_status`, `created_at`, `updated_at` | `donor_user_id → users.id`, 승인 시 `approved_payment_id → payments.id` |
| `donation_items` | 기부의 품목·수량·결제 당시 상품 정보 | `donation_id`, `item_request_id`, `item_name`, `item_unit`, `quantity`, `unit_price_krw`, `line_amount_krw` | `donation_id → donations.id`, `item_request_id → item_requests.id` |
| `payments` | 토스 테스트 결제 시도와 예약 만료 정보 | `donation_id`, `provider`, `payment_mode`, `merchant_order_id`, `amount_krw`, `status`, `reserved_at`, `reservation_expires_at`, `created_at`, `updated_at` | `donation_id → donations.id` |
| `purchase_orders` | 관리자가 한 기관 앞으로 실제 주문한 내역과 수령 상태 | `organization_id`, `status`, `purchased_by_user_id`, `merchant_name`, `purchased_at`, `created_at`, `updated_at` | 수령 기관, 구매·수령 담당자 |
| `purchase_order_items` | 한 주문에 연결된 기부 품목 | `purchase_order_id`, `donation_item_id`, `purchased_quantity` | `purchase_order_id → purchase_orders.id`, `donation_item_id → donation_items.id` |
| `donation_status_history` | 결제·구매·수령의 변경 이력 | `donation_id`, `event_type`, `occurred_at` | 기부, 필요 시 결제·구매 주문·처리 계정 |

`*_user_id`는 `users.id`와 연결한다. `users.role`의 기본값은 `DONOR`이며 공개 가입은 서버에서 `DONOR`로 지정한다. `ORGANIZATION`과 `ADMIN`은 권한을 부여한 계정에 사용한다. 비밀번호 컬럼에는 BCrypt 해시를 저장하고 이메일 조회는 유일 인덱스와 같은 정규화 기준을 사용한다.

```mermaid
erDiagram
    USERS ||--o{ ORGANIZATION_MEMBERS : "담당자"
    ORGANIZATIONS ||--o{ ORGANIZATION_MEMBERS : "소속"
    ORGANIZATIONS ||--o{ ITEM_REQUESTS : "기부 요청"
    CATALOG_ITEMS ||--o{ ITEM_REQUESTS : "등록 상품"
    ORGANIZATIONS ||--o{ CATALOG_ITEM_REQUESTS : "상품 추가 요청"
    CATALOG_ITEMS o|--o{ CATALOG_ITEM_REQUESTS : "승인 후 연결"
    USERS ||--o{ DONATIONS : "기부자"
    DONATIONS ||--|{ DONATION_ITEMS : "선택 품목"
    ITEM_REQUESTS ||--o{ DONATION_ITEMS : "대상 요청"
    DONATIONS ||--o{ PAYMENTS : "결제 시도"
    ORGANIZATIONS ||--o{ PURCHASE_ORDERS : "수령 기관"
    PURCHASE_ORDERS ||--|{ PURCHASE_ORDER_ITEMS : "실제 주문 품목"
    DONATION_ITEMS ||--o| PURCHASE_ORDER_ITEMS : "기부 상세"
    DONATIONS ||--o{ DONATION_STATUS_HISTORY : "처리 이력"
```

## 요청, 결제와 10분 수량 예약

1. 기관은 등록 상품을 골라 기부 요청을 연다. 목록에 없는 상품은 별도 화면에서 상품 추가를 요청한다. 관리자가 상품을 등록하거나 기존 상품과 연결하면 기관이 그 상품으로 기부 요청을 별도로 연다.
2. 장바구니는 프론트에 보관한다. 장바구니에 담을 때 DB 행을 생성하거나 수량을 예약하지 않는다.
3. 기부자가 결제하기를 누르면 서버가 요청 행을 ID 순서로 잠그고 각 요청의 `목표 − 예약 − 결제 확정` 수량을 확인한다. 전 품목이 가능할 때에만 기부·상세·결제 시도를 저장하고 10분간 예약한다. 품목 하나라도 부족하면 전체를 롤백하고 총액과 품목을 다시 확인하도록 한다.
4. 결제 실패·취소가 확정되거나 아직 승인 요청을 보내지 않은 예약이 만료되면 해당 결제의 전 품목 예약을 한 트랜잭션에서 해제한다. 재시도할 때 새 결제 행과 주문번호를 발급하고 잔여 수량을 다시 검사한다. 시작된 결제 시도의 품목과 금액은 고정하며, 품목을 바꾸면 새 기부로 시작한다.
5. 만료 전에 승인 요청을 시작한 건은 `CONFIRMING`으로 전환한다. 네트워크 문제 등으로 승인 결과를 모르면 토스 조회로 결과를 확인한다. 확인 전에는 예약을 해제하거나 새 시도를 열지 않는다.
6. 서버에서 승인 주문번호와 금액을 대조한 뒤 한 DB 트랜잭션에서 결제를 `APPROVED`, 기부를 `PAID`로 바꾸고 예약 수량을 확정 수량으로 옮긴다. 같은 결과가 다시 들어오면 중복 반영하지 않는다.

## 관리자 구매, 기관 화면과 기부자 수령 상태

- 구매 대기 목록은 결제 승인된 기부 상세 중 아직 주문에 연결되지 않은 행을 조회해 기관과 상품별로 묶는다. 실제 주문을 기록할 때 `purchase_orders`와 주문 상세를 생성한다. 테스트 결제에는 테스트 표시를 붙이고 모의 주문만 기록한다.
- 기관 화면은 결제 승인 직후 자기 기관에 해당하는 품목만 기부자 표시명과 함께 보여준다. 기부 확정 수량을 구매 준비, 주문 완료·수령 전, 수령 완료로 나누어 집계한다.
- 기부 상세 한 줄은 한 주문에 전량 연결한다. 한 주문에는 같은 기관을 대상으로 한 여러 기부자의 상세를 함께 넣을 수 있다. 서비스에서 승인 여부, 기관 일치 및 원래 기부 수량과 주문 수량의 일치를 확인한다.
- 해당 기관 담당자만 주문을 수령 완료로 바꿀 수 있다. 기부자 품목 상태는 주문 연결이 없으면 구매 준비, 주문이 `PURCHASED`이면 주문 완료, `RECEIVED`이면 수령 완료로 조회한다. 기부의 모든 품목이 수령됐을 때 전체를 완료로 표시한다.

예를 들어 A님이 aa 기관에 라면 10개·휴지 3개, bb 기관에 라면 10개를 선택하면 한 번에 결제한다. 관리자가 aa 기관용 라면을 A님 10개, B님 4개, C님 6개로 모아 한 건 주문할 수 있다. aa 기관이 그 주문을 수령하면 세 사람의 해당 라면만 완료되며 A의 휴지와 bb 기관 품목은 각각의 주문 상태를 따른다.

## 적용 전 확인

앞선 OCI 데이터 사전 조회에서는 접속 스키마의 `USERS` 테이블이 확인되지 않았다. 기존 사용자 CRUD의 비밀번호 없는 생성 경로와 `users.password NOT NULL`의 호환성, 정규화한 이메일 조회, 생성 ID 반환을 확인해야 한다. 예약 만료 작업, 승인 상태 재확인, 소속 권한, 동시성 검증은 백엔드 구현 범위다. 부분 발주·수령, 운영 결제와 환불은 이번 초안의 범위 밖이다.
