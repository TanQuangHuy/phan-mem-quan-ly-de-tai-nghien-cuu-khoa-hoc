# API_SPEC – REST `/api/v1` (JWT Bearer; lỗi `{code,message,details}`)

Ký hiệu quyền: **A**=ADMIN, **Q**=QLKH, **K**=BCN_KHOA (khoa mình), **H**=thành viên HĐ (đề tài được phân công), **C**=CNĐT (đề tài của mình), **T**=thành viên đề tài, **G**=BGH, **F**=KH_TC, **\***=mọi user đăng nhập. Phân trang: `?page=1&size=20&sort=ngay_tao,desc`.

## Auth & người dùng
| Method | Path | Quyền | Mô tả |
|--------|------|-------|-------|
| POST | /auth/login | public | `{ten_dang_nhap,mat_khau}` → `{accessToken,refreshToken,user,roles}` |
| POST | /auth/refresh · /auth/logout | * | |
| POST | /auth/change-password · /auth/forgot-password · /auth/reset-password | * | |
| GET/PATCH | /me | * | Hồ sơ cá nhân (học vị, chức danh, SĐT…) |
| GET/POST | /users | A (Q: GET) | Lọc `?q&ma_khoa&vai_tro&trang_thai` |
| GET/PATCH | /users/:id | A | |
| PUT | /users/:id/roles | A | Gán `ma_vai_tro[]` |
| POST | /users/import | A | Excel |
| GET/POST/PATCH | /khoa, /khoa/:ma | * / A | Danh mục khoa/phòng |
| GET | /danh-muc/linh-vuc · /loai-hinh · /muc-chi · /bieu-mau | * | Danh mục tĩnh |
| GET/PUT | /cau-hinh | A (GET: Q) | `cau_hinh_he_thong` |

## Đợt đăng ký
| GET | /dot-dang-ky | * | `?cap_de_tai&nam_hoc&dang_mo` |
| POST | /dot-dang-ky | Q | Tạo + tuỳ chọn gửi thông báo toàn trường |
| PATCH | /dot-dang-ky/:id | Q | |
| POST | /dot-dang-ky/:id/dong · /mo | Q | |

## Đề tài
| GET | /de-tai | theo phạm vi | `?id_dot&ma_khoa&trang_thai&q&id_chu_nhiem&nam` – Q: tất cả; K: khoa; C/T: của mình; H: được phân công |
| POST | /de-tai | G(V)/C | Tạo `DRAFT` (BM.01) – thuộc 1 đợt đang mở |
| GET | /de-tai/:id | theo phạm vi | Bao gồm `availableActions` |
| PATCH | /de-tai/:id | C | Hiện hỗ trợ sửa BM.01 khi trạng thái `DRAFT`; BM.24 và cập nhật khi `IN_PROGRESS` thuộc vòng 3 |
| GET/PUT | /de-tai/:id/thanh-vien | C | Danh sách, thay thế cả bộ (validate 1 CNĐT) |
| GET/PUT | /de-tai/:id/kinh-phi | C | 10 khoản chi; server tính tổng, kiểm `tong=quy+khac` |
| GET/PUT | /de-tai/:id/tien-do | C | |
| GET/PUT | /de-tai/:id/san-pham | C | |
| GET/PUT | /de-tai/:id/don-vi-phoi-hop | C | BM.02 |
| GET/PUT | /de-tai/:id/thanh-vien · /thuyet-minh | C | Thành viên phải có đúng 1 CNĐT; dữ liệu BM.24 lưu JSON/bảng chuyên biệt |
| **POST** | **/de-tai/:id/actions/:action** | theo `WORKFLOW.md` | Body `{ly_do?, ...payload}`; 409 nếu sai trạng thái/guard |
| GET | /de-tai/:id/lich-su | theo phạm vi | Dòng thời gian từ `nhat_ky_he_thong` |
| GET | /de-tai/:id/ho-so | theo phạm vi | Bộ hồ sơ + bộ bắt buộc còn thiếu |
| GET | /de-tai/:id/ho-so.zip | Q, C | Tải toàn bộ |
| POST | /de-tai/:id/dong-ho-so | Q | Bước 14 |

Các `:action`: `submit, return, screen_ok, list_pass, list_fail, submit_proposal, select_pass, select_fail, sign_contract, contract_timeout, request_change, change_approved, change_rejected, request_cancel, cancel_approved, cancel_rejected, request_acceptance, acceptance_done, result_pass, result_fail, handover_done`.

## Danh mục đề tài (BM.03)
| GET | /danh-muc-de-tai | Q, K | `?id_dot&ma_khoa` – JSON; `?format=docx|xlsx` xuất BM.03 (đơn vị: triệu đồng, tổng số đề tài, tổng kinh phí) |

## Hội đồng
| GET/POST | /hoi-dong | Q (K: GET khoa mình; H: GET của mình) | `?loai&trang_thai` |
| GET/PATCH | /hoi-dong/:id | Q | |
| PUT | /hoi-dong/:id/thanh-vien | Q | `[{id_nguoi_dung,vi_tri_trong_hoi}]` – validate 1 Chủ tịch, 1 Thư ký, tỉ lệ phản biện; xung đột lợi ích |
| PUT | /hoi-dong/:id/de-tai | Q | Gán danh sách đề tài |
| POST | /hoi-dong/:id/quyet-dinh | Q, G | Gắn/tạo quyết định (BM.13/17) |
| POST | /hoi-dong/:id/diem-danh | thư ký | `co_mat` từng TV |
| GET | /hoi-dong/:id/de-tai/:idDeTai/tong-hop | Q, thư ký, chủ tịch | **Tính** BM.05/07/16/19 (chưa lưu) |
| POST | /hoi-dong/:id/de-tai/:idDeTai/chot | chủ tịch/thư ký | Lưu kết quả, `da_chot=true`, khoá phiếu; sau đó `Q` gọi action chuyển trạng thái |

## Đánh giá (phiếu chấm)
| GET | /danh-gia?id_hoi_dong&id_de_tai | H(của mình), Q, thư ký, chủ tịch | |
| PUT | /hoi-dong/:id/de-tai/:idDeTai/phieu/:loai | H (tự chấm) | `loai` ∈ BM04,BM06,BM14,BM15,BM18; upsert; server tính `diem_tong`, kiểm min/max; 409 nếu đã chốt |
| POST | /…/phieu/:loai/nop | H | Chốt phiếu cá nhân (`da_chot`) |

## Quyết định, hợp đồng
| GET/POST | /quyet-dinh | Q, G | BM.13/17/21 |
| PUT | /quyet-dinh/:id/de-tai | Q | `[{id_de_tai,kinh_phi_duoc_giao}]` |
| POST | /quyet-dinh/:id/file | Q, G | Upload bản scan |
| GET | /hop-dong?id_de_tai | Q, C, F | |
| POST | /de-tai/:id/hop-dong | Q | Sinh BM.22 từ dữ liệu; `han_ky`, `yeu_cau_tam_ung` |
| PATCH | /hop-dong/:id | Q | Số HĐ, ngày ký, tạm ứng, file |
| POST | /hop-dong/:id/thanh-ly | Q | `da_thanh_ly`, ngày, ghi chú |

## Báo cáo & điều chỉnh
| GET/POST | /de-tai/:id/bao-cao | C (POST BM09), Q (POST BM10) | |
| PATCH | /bao-cao/:id/duyet · /tu-choi | Q | |
| GET/POST | /de-tai/:id/yeu-cau-dieu-chinh | C | BM.08; chặn gia hạn quá 6 tháng |
| PATCH | /yeu-cau-dieu-chinh/:id/duyet · /tu-choi | Q, G | Gia hạn: cập nhật `so_thang_gia_han`, `thoi_gian_ket_thuc` |

## Nghiệm thu – bàn giao – quyết toán
| POST | /de-tai/:id/de-nghi-nghiem-thu | C, K | BM.11 + gửi HĐ đề xuất |
| POST | /de-tai/:id/ban-giao | C, Q | BM.12 |
| POST | /de-tai/:id/xac-nhan-hoan-thanh | Q | Sinh số BM.20 `KH-{năm}-{seq}` |
| POST | /de-tai/:id/quyet-toan | F | Cờ & số tiền |

## Tài liệu & xuất biểu mẫu
| GET | /de-tai/:id/tai-lieu?ma_bieu_mau | theo phạm vi | |
| POST | /de-tai/:id/tai-lieu | C, Q, K | multipart: `file`, `ma_bieu_mau`; tối đa 20 MB, kiểm MIME Tika; tự tăng `phien_ban`, bản cũ → `SUPERSEDED` |
| GET | /tai-lieu/:id/download | theo phạm vi | Ghi nhật ký tải |
| PATCH | /tai-lieu/:id/duyet · /tu-choi | Q | |
| GET | /export/:bm?id_de_tai=&id_hoi_dong= | theo biểu mẫu | `?format=docx|pdf` |

## Thông báo, thống kê, nhật ký
| GET | /thong-bao · PATCH /thong-bao/:id/doc · POST /thong-bao/doc-tat-ca | * | |
| GET | /thong-ke/tong-quan | Q, G, K(khoa) | Số đề tài theo trạng thái/khoa/năm/lĩnh vực; kinh phí |
| GET | /thong-ke/qua-han | Q | Hợp đồng sắp/đã quá hạn; báo cáo trễ |
| GET | /thong-ke/export.xlsx | Q | |
| GET | /nhat-ky | A | `?id_nguoi_dung&ten_thuc_the&id_thuc_the&tu&den&hanh_dong` |

## Mã lỗi nghiệp vụ
`AUTH_401`, `FORBIDDEN_403`, `SCOPE_403`, `NOT_FOUND_404`, `INVALID_STATE_409` (sai trạng thái), `GUARD_FAILED_409` (thiếu điều kiện, details liệt kê), `DUPLICATE_409` (phiếu trùng), `LOCKED_409` (đã chốt), `CONFLICT_OF_INTEREST_422`, `VALIDATION_422`, `FILE_TOO_LARGE_413`.
