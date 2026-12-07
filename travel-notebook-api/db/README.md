# 데이터베이스 운영 원칙

- MySQL 8.4, InnoDB, UTF-8 (`utf8mb4`)를 사용합니다.
- 테이블 간 연결은 `user_id`, `place_id`, `record_id` 등 식별자 값으로 표현합니다. DB에는 FOREIGN KEY 제약을 만들지 않습니다.
- 참조 대상 존재 여부, 소유권/공개 범위, 친구 상태 검증과 삭제 시 연관 데이터 정리는 애플리케이션 서비스 트랜잭션에서 처리합니다.
- 여행 기록 공개 범위는 `travel_records.visibility` 값 `public`, `friends`, `private`로 관리하며 기본값은 `private`입니다.
- 사진 바이너리는 DB에 저장하지 않습니다. `record_photos`에는 오브젝트 스토리지의 `storage_key`와 `sort_order`만 저장합니다.
- `001_initial_schema.sql`은 새 Docker 데이터 볼륨의 초기화 스키마입니다.
- 이전 스키마가 이미 생성된 DB는 `002_remove_foreign_keys_add_visibility.sql`을 한 번 적용합니다. 행 데이터는 삭제하지 않습니다.
