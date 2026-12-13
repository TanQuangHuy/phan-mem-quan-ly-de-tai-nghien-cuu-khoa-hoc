# Bộ tài liệu Vibe Coding – Phần mềm Quản lý Đề tài NCKH cấp Trường
**Trường ĐH Sư phạm Kỹ thuật – ĐH Đà Nẵng (UTE)** · Căn cứ: Quy trình QT.01-KHCN (15/3/2021) + schema MySQL `DATN`.

## Danh sách file (đọc/nạp theo thứ tự)
| # | File | Dùng để |
|---|------|---------|
| 1 | `CLAUDE.md` | Đặt ở **thư mục gốc repo**. Claude Code tự đọc: quy ước, stack, luật bất di bất dịch |
| 2 | `PRD.md` | Yêu cầu sản phẩm: vai trò, module, user story, phi chức năng |
| 3 | `WORKFLOW.md` | 14 bước quy trình → state machine của `de_tai.trang_thai`, ai được chuyển trạng thái nào |
| 4 | `BUSINESS_RULES.md` | Công thức chấm điểm, điểm hợp lệ, xếp loại, kinh phí, hạn |
| 5 | `FORMS_CATALOG.md` | BM.01–BM.25: trường dữ liệu, bảng DB, ai nhập, xuất file |
| 6 | `DATABASE.md` | Rà soát schema hiện có: lỗi, thiếu sót, đề xuất |
| 7 | `migration_v2.sql` | Script nâng cấp schema (chạy sau schema gốc) |
| 8 | `seed.sql` | Dữ liệu mẫu: khoa, vai trò, user demo, đợt đăng ký |
| 9 | `API_SPEC.md` | Danh sách REST endpoint theo module |
| 10 | `UI_SCREENS.md` | Màn hình theo vai trò |
| 11 | `PROMPTS.md` | Chuỗi prompt copy-paste theo từng giai đoạn |

## Cách dùng
1. Tạo repo mới, copy `CLAUDE.md` ra gốc, các file còn lại vào `docs/`, schema gốc của bạn vào `docs/schema.sql`.
2. Đưa 3 file SQL vào `backend/src/main/resources/db/migration/` dưới tên `V1__schema.sql` (schema gốc), `V2__migration_v2.sql`, `V3__seed.sql` (bỏ dòng `CREATE DATABASE`/`USE`); Flyway tự chạy khi khởi động Spring Boot.
3. Mở Claude Code, lần lượt dán prompt trong `PROMPTS.md` (mỗi prompt = 1 vòng, chạy test xong mới sang vòng sau).

## Cần bạn xác nhận (mình đã chọn mặc định)
- Stack (đã chốt): **Spring Boot 3 (Java 21, Maven, JPA, Flyway, Spring Security + JWT) + React (Vite, TS, Ant Design) + MySQL 8**. Đổi stack: sửa mục "Stack" trong `CLAUDE.md` và `PROMPTS.md`.
- Có làm cả **đề tài cấp sinh viên** (`CAP_SINH_VIEN` trong `dot_dang_ky`) không? Quy trình PDF chỉ nói cấp Trường → mặc định **phase 2**.
- Ngôn ngữ giao diện: tiếng Việt; code/biến/API: giữ **tên bảng/cột tiếng Việt không dấu như schema**, tên class/hàm tiếng Anh.
