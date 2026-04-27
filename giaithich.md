# Phần A - Báo cáo Thiết kế Kiến trúc

## 1) Vẽ ERD

```mermaid
erDiagram
    USERS ||--o{ VOUCHER_USAGES : "sử dụng"
    VOUCHERS ||--o{ VOUCHER_USAGES : "được áp dụng"

    USERS {
        BIGINT id PK
        VARCHAR username UNIQUE
    }

    VOUCHERS {
        BIGINT id PK
        VARCHAR code UNIQUE
        VARCHAR status
        INT usage_limit
        INT used_count
        DATETIME expires_at
    }

    VOUCHER_USAGES {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT voucher_id FK
        DATETIME used_at
    }
```
## 2) Concurrency (vì sao vượt số lượng và chọn cách xử lý)

Lỗi vượt số lượng xảy ra vì race condition: nhiều request cùng lúc đọc `used_count` khi vẫn còn lượt, rồi cùng tăng và ghi lại, dẫn tới số người áp dụng thành công lớn hơn `usage_limit`.

Trong Spring Data JPA có 2 hướng:
- **Optimistic Locking (`@Version`)**: phù hợp khi ít tranh chấp, nhưng flash sale dễ xung đột cao, phải retry nhiều.
- **Pessimistic Locking (`@Lock(PESSIMISTIC_WRITE)`)**: khóa dòng voucher ngay khi đọc để cập nhật, an toàn hơn cho giờ cao điểm.

Với bài này chọn **Pessimistic Locking** (đã dùng ở `findByCodeForUpdate`) để đảm bảo không vượt quota. Kết hợp thêm unique `(user_id, voucher_id)` ở `voucher_usages` để chống gian lận dùng lặp.

