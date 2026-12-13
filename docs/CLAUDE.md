# CLAUDE.md – Hệ thống Quản lý Đề tài KH&CN cấp Trường (UTE – ĐHĐN)

## Mục tiêu
Số hóa quy trình **QT.01-KHCN** (ISO 9001:2015): từ thông báo đăng ký → đề xuất → xác định danh mục → tuyển chọn chủ nhiệm → giao đề tài/ký hợp đồng → thực hiện/báo cáo tiến độ → nghiệm thu → hoàn thiện/bàn giao/thanh lý → quyết toán → lưu hồ sơ.
Tài liệu chi tiết: `docs/PRD.md`, `docs/WORKFLOW.md`, `docs/BUSINESS_RULES.md`, `docs/FORMS_CATALOG.md`, `docs/DATABASE.md`, `docs/API_SPEC.md`, `docs/UI_SCREENS.md`. **Đọc trước khi code module liên quan.**

## Stack
- **Backend: Spring Boot 3.x, Java 21, Maven.** Spring Web, Spring Data JPA (Hibernate 6), Spring Security + JWT (jjwt), Bean Validation, springdoc-openapi (Swagger UI), Spring Mail, `@Scheduled` cho cron, Lombok + MapStruct (DTO mapping).
- **DB: MySQL 8** (utf8mb4_unicode_ci). Migration bằng **Flyway** (`spring.jpa.hibernate.ddl-auto=validate`, **cấm `update`/`create`**).
- **Frontend: React 18 + Vite + TypeScript**, Ant Design 5, React Query, React Router, axios.
- Xuất biểu mẫu: **poi-tl** (template .docx trong `backend/src/main/resources/templates/`), PDF qua LibreOffice headless. Xuất Excel: Apache POI.
- Upload file: lưu local `storage/` (đường dẫn lưu vào `tai_lieu_du_an.duong_dan_tap_tin`), giới hạn 20MB, PDF/DOCX/XLSX/ZIP/ảnh; kiểm MIME bằng Apache Tika.
- Rate limit đăng nhập: Bucket4j. Mật khẩu: `BCryptPasswordEncoder` (hoặc Argon2 của Spring Security).
- Test: JUnit 5 + Mockito + **Testcontainers (MySQL 8)** + `@SpringBootTest`/MockMvc (BE); Vitest + Testing Library (FE); Playwright cho luồng chính.

## Cấu trúc repo
```
backend/   (Maven project, base package: vn.edu.ute.nckh)
  src/main/java/vn/edu/ute/nckh/
    config/ security/ common/ (exception, audit, scope, util)
    auth/ user/ khoa/ dotdangky/ detai/ (+workflow/) hoidong/ danhgia/ (+rules/)
    baocao/ yeucaudieuchinh/ hopdong/ quyetdinh/ tailieu/ thongbao/ thongke/ nhatky/ export/
  src/main/resources/ application.yml, db/migration/V1__schema.sql V2__migration_v2.sql V3__seed.sql, templates/
  src/test/java/...
frontend/src/{pages,components,api,hooks,auth,routes}
docs/  storage/  docker-compose.yml
```
Mỗi module = package theo tính năng: `XxxController` (REST), `XxxService`, `XxxRepository` (Spring Data), `entity/`, `dto/`, `mapper/`.

## Quy ước bất di bất dịch
1. **DB là nguồn sự thật.** Tên bảng/cột giữ đúng schema (snake_case tiếng Việt không dấu); entity dùng `@Table/@Column(name=…)`, tên field Java tiếng Anh/camelCase hoặc theo schema đều được nhưng phải nhất quán. Mọi thay đổi schema = 1 file Flyway mới `V{n}__mo_ta.sql`, **không sửa file đã chạy**, không sửa tay DB.
2. **Chuyển trạng thái đề tài chỉ qua `DeTaiWorkflowService.transition(id, action, actor, payload)`.** Cấm set `de_tai.trang_thai` ở nơi khác (field không có setter công khai). Bảng chuyển hợp lệ ở `docs/WORKFLOW.md` §3 (cài dạng dữ liệu: `Map<State, Map<Action, TransitionRule>>`); vi phạm → HTTP 409.
3. **Phân quyền ở backend**: `@PreAuthorize` theo vai trò + `ScopeService` kiểm phạm vi dữ liệu (CNĐT chỉ thấy đề tài của mình; BCN Khoa chỉ khoa mình; thành viên hội đồng chỉ thấy đề tài được phân công). Mọi endpoint có `{id}` phải qua `ScopeService` (chống IDOR). Ẩn nút ở FE chỉ để UX.
4. **Mọi hành động ghi** (tạo/sửa/xóa/chuyển trạng thái/duyệt/upload/đăng nhập) ghi `nhat_ky_he_thong` qua `AuditService` (AOP aspect trên service + gọi tay cho login): hanh_dong, ten_thuc_the, id_thuc_the, dia_chi_ip, chi_tiet JSON trước/sau.
5. **Không xóa cứng** hồ sơ đề tài/tài liệu/đánh giá. Tài liệu mới = phiên bản mới (`phien_ban`+1, bản cũ `SUPERSEDED`, trỏ `id_phien_ban_truoc`).
6. **Tiền = `BigDecimal`** (cột `NUMERIC(15,2)`), tuyệt đối không dùng `double/float`. Đơn vị lưu: **đồng**; hiển thị theo biểu mẫu: triệu đồng (BM.03) / nghìn đồng (BM.24). API trả tiền dạng chuỗi số.
7. Điểm số/quy tắc đạt – không đạt tính ở **class thuần (không phụ thuộc Spring) có unit test** trong `danhgia/rules/` (`BUSINESS_RULES.md`), không tính ở FE.
8. Bảo mật: không log mật khẩu/token; rate-limit đăng nhập; CORS whitelist; JWT access 8h + refresh; CSRF tắt (API stateless) nhưng cookie refresh (nếu dùng) phải `HttpOnly; SameSite`.
9. API: prefix `/api/v1`, JSON, phân trang `?page&size&sort` (Spring `Pageable`), lỗi theo `{code, message, details}` qua `@RestControllerAdvice`. DTO tách khỏi entity, validate bằng Bean Validation (`@Valid`). Không trả entity ra ngoài.
10. UI tiếng Việt, ngày `dd/MM/yyyy`, tiền `1.234.567 ₫`. Form dài chia bước (Steps), tự lưu nháp (`DRAFT`).
11. **JPA lưu ý riêng cho schema này:**
    - `@Enumerated(EnumType.STRING)` cho mọi cột ENUM; giá trị Java enum trùng đúng chuỗi trong DB.
    - Cột `JSON` → `@JdbcTypeCode(SqlTypes.JSON)` (Hibernate 6) với `Map<String,Object>`/POJO.
    - Cột `TIMESTAMP DEFAULT CURRENT_TIMESTAMP` → `@Column(insertable=false, updatable=false)` + `@Generated`, hoặc `@CreationTimestamp`.
    - Khóa chính ghép (`quyet_dinh_de_tai`, `hoi_dong_de_tai`) → `@EmbeddedId`.
    - FK ghép của `danh_gia_hoi_dong` (→ `thanh_vien_hoi_dong`, → `hoi_dong_de_tai`) **không map thành quan hệ JPA**; giữ các cột id thuần và kiểm tra ở service.
    - Quan hệ mặc định `LAZY`; tránh N+1 bằng `@EntityGraph`/fetch join ở query danh sách.
    - Khóa bi quan khi chuyển trạng thái: `@Lock(LockModeType.PESSIMISTIC_WRITE)` trên `findByIdForUpdate`.
12. Mỗi vòng làm: chạy `./mvnw verify` (BE) và `npm run lint && npm test` (FE), cập nhật OpenAPI, cập nhật `docs/` nếu đổi hành vi.

## Việc nên hỏi lại thay vì tự đoán
Các mục "CẦN XÁC NHẬN" trong `docs/PRD.md` §9. Nếu chưa có câu trả lời, dùng mặc định ghi trong đó và ghi chú `// ASSUMPTION:` trong code.

## Lệnh thường dùng
`docker compose up -d db` · `cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` (Flyway tự chạy khi khởi động) · `./mvnw verify` · `cd frontend && npm run dev` · `npm test` · `npm run e2e`
Swagger UI: `http://localhost:8080/swagger-ui.html`
