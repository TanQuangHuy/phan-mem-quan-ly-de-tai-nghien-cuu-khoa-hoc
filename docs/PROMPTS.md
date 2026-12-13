# PROMPTS – Chuỗi prompt vibe coding (dán lần lượt vào Claude Code)

> Stack: **Spring Boot 3 (Java 21, Maven) + React + MySQL 8**. Quy tắc dùng: mỗi vòng xong phải **chạy được + test xanh + commit** mới sang vòng sau. Nếu Claude hỏi lại, trả lời bằng mặc định ở `docs/PRD.md` §9. Đầu mỗi phiên mới: *"Đọc CLAUDE.md và docs/ liên quan trước khi làm."*

## Vòng 0 – Khởi tạo
```
Đọc CLAUDE.md và toàn bộ docs/. Khởi tạo monorepo:
- backend/: Spring Boot 3.x, Java 21, Maven wrapper, base package vn.edu.ute.nckh. Dependencies: web, data-jpa, security, validation, mail, actuator, flyway-core + flyway-mysql, mysql-connector-j, springdoc-openapi, jjwt, lombok, mapstruct, bucket4j, tika, poi-tl + poi-ooxml, testcontainers (mysql) + spring-boot-starter-test. application.yml + application-dev.yml (ddl-auto=validate, time zone Asia/Ho_Chi_Minh, jackson ngày ISO, upload 20MB).
- frontend/: React + Vite + TS + Ant Design + React Query + React Router + axios (proxy /api sang :8080).
- docker-compose.yml (mysql:8, utf8mb4, volume), .env.example.
- Flyway: copy docs/schema.sql thành V1__schema.sql (BỎ dòng CREATE DATABASE và USE vì DB do docker tạo), docs/migration_v2.sql thành V2__migration_v2.sql (bỏ USE), docs/seed.sql thành V3__seed.sql (bỏ USE).
- Tạo entity JPA khớp 100% tên bảng/cột (xem mục 11 CLAUDE.md: enum STRING, JSON, EmbeddedId, không map FK ghép của danh_gia_hoi_dong). Với ddl-auto=validate ứng dụng phải khởi động được = entity khớp DB.
- Cấu hình chung: @RestControllerAdvice trả {code,message,details}, CORS whitelist, Swagger.
Cuối vòng: `docker compose up -d db` rồi `./mvnw spring-boot:run` chạy được, /swagger-ui.html mở được, có 1 integration test Testcontainers chạy Flyway và kiểm tra health.
```

## Vòng 1 – Auth, người dùng, RBAC, nhật ký
```
Làm module auth/user/khoa theo docs/PRD.md M1-M2 và docs/API_SPEC.md (Auth & người dùng). Spring Security stateless: JwtAuthenticationFilter, access + refresh token, BCrypt, @EnableMethodSecurity + @PreAuthorize theo vai trò (quyền = hợp nguoi_dung_vai_tro). Viết ScopeService dùng chung cho mọi truy vấn có phạm vi (CNĐT chỉ đề tài của mình, BCN Khoa chỉ khoa mình, HĐ chỉ đề tài được phân công). AuditService + aspect ghi nhat_ky_he_thong cho mọi thao tác ghi + đăng nhập thành công/thất bại (id_nguoi_dung NULL được). Bucket4j giới hạn đăng nhập. DataSeeder (@Profile("dev"), CommandLineRunner) tạo user demo cho mọi vai trò, mật khẩu từ biến môi trường SEED_DEFAULT_PASSWORD. Frontend: trang đăng nhập, axios interceptor gắn token + tự refresh, layout theo vai trò, trang hồ sơ, trang quản lý user (ADMIN). Test: login sai, truy cập sai phạm vi → 403, user khác khoa → 403/404.
```

## Vòng 2 – Đợt đăng ký + đề tài (BM.01) + workflow engine
```
Đọc docs/WORKFLOW.md và docs/BUSINESS_RULES.md. Làm: (1) CRUD dot_dang_ky; (2) CRUD de_tai ở trạng thái DRAFT với form BM.01 (đủ trường theo FORMS_CATALOG), sinh ma_de_tai tự động T{năm}-{ma_khoa}-{seq3} trong transaction (chống trùng khi đồng thời); (3) DeTaiWorkflowService.transition() cài ĐÚNG bảng chuyển trạng thái WORKFLOW.md §3 dưới dạng dữ liệu (Map<TrangThai, Map<Action, TransitionRule{to, roles, guards}>>), @Transactional + PESSIMISTIC_WRITE + ghi nhật ký + tạo thông báo; endpoint POST /api/v1/de-tai/{id}/actions/{action}; trả availableActions cho actor. Viết unit test cho TỪNG transition hợp lệ và các transition sai (409). Frontend: danh sách đề tài (phân trang server), wizard BM.01, trang chi tiết với WorkflowStepper + ActionBar (modal nhập lý do khi return).
```

## Vòng 3 – Thuyết minh BM.24 (kinh phí, thành viên, tiến độ, sản phẩm)
```
Làm form thuyết minh BM.24 theo docs/FORMS_CATALOG.md: thanh_vien_de_tai (đúng 1 CHU_NHIEM, đồng bộ de_tai.id_chu_nhiem trong cùng transaction), de_tai_kinh_phi_chi_tiet (10 khoản, server kiểm tong = tu_quy_khcn + nguon_khac bằng BigDecimal, tính lại tong_khoan của de_tai), de_tai_tien_do, de_tai_san_pham (18 loại ứng dụng), don_vi_phoi_hop (+ BM.02). Khi chuyển LIST_APPROVED, copy dữ liệu BM.01 vào thuyết minh. Wizard 8 bước ở frontend, tự lưu nháp, MoneyInput, validate. Upload tài liệu (tai_lieu_du_an: phiên bản, SUPERSEDED, giới hạn 20MB, kiểm MIME bằng Tika, lưu vào storage/ với tên file ngẫu nhiên, chống path traversal) và liên kết file BM.24 đã ký.
```

## Vòng 4 – Rà soát & danh mục (bước 2–4): hội đồng + phiếu BM.04/05
```
Làm module hoi_dong + thanh_vien_hoi_dong + hoi_dong_de_tai + danh_gia_hoi_dong theo docs/DATABASE.md và API_SPEC (Hội đồng, Đánh giá). Validate thành phần hội đồng (1 chủ tịch, 1 thư ký, xung đột lợi ích với CNĐT/thành viên đề tài). Phiếu BM.04 (Đạt/Không đạt, JSON chi_tiet_diem), nộp phiếu → khoá. Class thuần tổng hợp BM.05 (>2/3 số thành viên có mặt xếp Đạt) trong danhgia/rules/ với unit test JUnit. Màn tổng hợp biên bản + chốt → gọi action list_pass/list_fail. Xuất BM.03 (danh mục theo đợt/khoa, triệu đồng) và BM.05 .docx bằng poi-tl (tôi sẽ cung cấp template; tạm tạo template mẫu trong resources/templates).
```

## Vòng 5 – Tuyển chọn BM.06/BM.07 + quyết định BM.21
```
Cài đặt chính xác docs/BUSINESS_RULES.md R3, R4: phiếu BM.06 10 tiêu chí (min/max), tổng ≥55 và không tiêu chí nào < min mới "phê duyệt"; tổng hợp BM.07 với loại điểm lệch > 20 so với TB ban đầu, tính TB cuối (BigDecimal, làm tròn HALF_UP 2 chữ số); unit test gồm ví dụ [70,72,40,68,71]. Màn chấm điểm có tổng tự cộng và badge đạt/không đạt. Module quyet_dinh + quyet_dinh_de_tai (BM.21: một QĐ nhiều đề tài + kinh phí giao), cập nhật de_tai.khoan_duoc_cap, action select_pass. Xuất BM.07 & BM.21.
```

## Vòng 6 – Hợp đồng, thực hiện, báo cáo, điều chỉnh (bước 7–10)
```
Làm hop_dong (sinh BM.22 điền sẵn, tạm ứng 50% theo cau_hinh_he_thong, han_ky, file scan), action sign_contract → CONTRACT_SIGNED → IN_PROGRESS; job @Scheduled contract_timeout (01:00 hằng ngày; nếu chạy nhiều instance thì dùng ShedLock). bao_cao_tien_do (BM.09 form có chi_tiet JSON, BM.10 do QLKH lập), yeu_cau_dieu_chinh (BM.08; chặn gia hạn quá 6 tháng kể từ ngày bắt đầu; duyệt gia hạn cập nhật so_thang_gia_han & thoi_gian_ket_thuc; dừng đề tài → CANCELLATION_REQUESTED). Job nhắc hạn T-7/T-1 (07:00) → thong_bao + email (spring-boot-starter-mail, SMTP từ env, profile dev chỉ log).
```

## Vòng 7 – Nghiệm thu, hoàn thiện, thanh lý, quyết toán, lưu hồ sơ (bước 11–14)
```
Làm: BM.11 đề nghị nghiệm thu (hội đồng DE_XUAT 5–7 thành viên, ≥1 phản biện ngoài trường); QĐ BM.13; phiếu BM.14 (5 nhóm, max theo BUSINESS_RULES R5), BM.15 phản biện; tổng hợp BM.16 + xếp loại (95/85/70/50) — unit test biên 49.99/50/69.99/70/84.99/85/94.99/95; result_pass/result_fail. Nhánh thanh lý: BM.17–19. Hoàn thiện: BM.23, BM.12 (bien_ban_ban_giao), BM.20 (số KH-{năm}-{seq}), action handover_done. quyet_toan do KH_TC xác nhận. Đóng hồ sơ: kiểm bộ hồ sơ bắt buộc theo FORMS_CATALOG, khoá chỉnh sửa, tải zip (ZipOutputStream, stream trực tiếp).
```

## Vòng 8 – Dashboard, thống kê, nhật ký, hoàn thiện
```
Dashboard QLKH/BGH/Khoa (docs/UI_SCREENS.md), /thong-ke/* và xuất Excel (Apache POI SXSSF); trang nhật ký (ADMIN); trang thông báo; kho biểu mẫu & lưu trữ (tra cứu theo nơi lưu). Rà soát bảo mật theo OWASP (IDOR trên mọi {id}, upload, rate-limit, CORS, header bảo mật). Viết e2e Playwright cho luồng vàng: GV tạo đề xuất → Khoa → QLKH → HĐ danh mục → tuyển chọn → QĐ → hợp đồng → báo cáo → nghiệm thu đạt → bàn giao → đóng hồ sơ.
```

## Vòng 9 – Triển khai & tài liệu
```
backend/Dockerfile (multi-stage, JRE 21), frontend/Dockerfile (build + nginx), docker-compose.prod.yml (nginx + backend + mysql + volume storage), cấu hình profile prod qua biến môi trường, script backup mysqldump hằng ngày, README triển khai, hướng dẫn sử dụng theo vai trò (markdown), cập nhật docs/ cho khớp code.
```

## Prompt "cứu hộ" thường dùng
- *Lệch schema*: "Khởi động với ddl-auto=validate, liệt kê lỗi mapping giữa entity và DB, sửa entity chứ không sửa DB trừ khi viết Flyway migration mới."
- *Sai nghiệp vụ*: "Đối chiếu class X với docs/BUSINESS_RULES.md R?, viết test thất bại trước rồi mới sửa."
- *Rò quyền*: "Viết MockMvc test cho mọi endpoint có {id} với user khác khoa / khác đề tài, đảm bảo 403/404."
- *Chậm*: "Bật hibernate statistics, tìm N+1 ở danh sách đề tài, thêm @EntityGraph/index theo EXPLAIN, phân trang server-side."
- *LazyInitializationException*: "Không bật open-in-view; map sang DTO trong service (@Transactional(readOnly=true)) hoặc dùng @EntityGraph."
