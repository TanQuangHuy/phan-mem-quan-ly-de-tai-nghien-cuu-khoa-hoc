# WORKFLOW – Quy trình QT.01-KHCN → State machine

## 1. 14 bước quy trình gốc → trạng thái hệ thống
| Bước | Tên | Trách nhiệm | Biểu mẫu | Trạng thái `de_tai` sau bước |
|------|-----|-------------|----------|------------------------------|
| 1 | Thông báo đăng ký | QLKH, BCN Khoa, CNĐT | BM.01 | (tạo `dot_dang_ky`) |
| 2 | Tiếp nhận đề xuất | BCN Khoa, CNĐT | BM.01, 02, 03 | `DRAFT` → `PROPOSED` |
| 3 | Kiểm tra, đánh giá thông tin | QLKH (hỗ trợ BCN Khoa) | – | `PROPOSED` → `SCREENED` (hoặc trả về `DRAFT`) |
| 4 | Xác định danh mục | QLKH, BCN Khoa, CNĐT | BM.04, 05 | `SCREENED` → `LIST_APPROVED` (Đạt) / `REJECTED` (Không đạt) |
| 5 | Xét duyệt chủ nhiệm đề tài | QLKH, BCN Khoa, CNĐT | BM.06, 07 | `LIST_APPROVED` → `PRELIMINARY_SUBMITTED` (đã nộp thuyết minh) → `SELECTION_APPROVED`/`REJECTED` |
| 6 | Phê duyệt, giao đề tài | BGH, QLKH | BM.21 | `SELECTION_APPROVED` (có QĐ giao) |
| 7 | Ký hợp đồng | BGH, QLKH, CNĐT | BM.22 | → `CONTRACT_SIGNED` |
| 8 | Thực hiện đề tài | CNĐT | BM.24, BM.08 | → `IN_PROGRESS` |
| 9 | Báo cáo tiến độ | QLKH, CNĐT (hỗ trợ BCN Khoa) | BM.08, 09, 10 | `IN_PROGRESS` ⇄ `MODIFICATION_REQUESTED` |
| 10 | Tiếp tục thực hiện | CNĐT | BM.24 | `IN_PROGRESS` |
| 11 | Nghiệm thu | QLKH, BCN Khoa, CNĐT | BM.11, 13, 14, 15, 16, 25 | `ACCEPTANCE_REQUESTED` → `EVALUATED` |
| 12 | Hoàn thiện, bàn giao, thanh lý | QLKH, BCN Khoa, CNĐT, (các đơn vị) | BM.12, 17, 18, 19, 23 | `REVISION_REQUIRED` → `COMPLETED` / `LIQUIDATED` |
| 13 | Quyết toán | P.KH-TC, CNĐT | theo quy trình thanh toán, tạm ứng | cờ quyết toán trên `hop_dong` (xem DATABASE.md) |
| 14 | Kết thúc, lưu hồ sơ | QLKH | – | `COMPLETED`/`LIQUIDATED` + `da_dong_ho_so` |

> Lưu ý: nhánh B của lưu đồ = đề tài bị loại ở bước 4/5 → thẳng bước 14 (lưu hồ sơ).

## 2. Sơ đồ trạng thái (Mermaid)
```mermaid
stateDiagram-v2
  [*] --> DRAFT
  DRAFT --> PROPOSED: submit (CNĐT)
  PROPOSED --> DRAFT: return (QLKH/BCN Khoa, kèm lý do)
  PROPOSED --> SCREENED: screen_ok (QLKH)
  SCREENED --> LIST_APPROVED: list_pass (hội đồng DANH_MUC đạt)
  SCREENED --> REJECTED: list_fail
  LIST_APPROVED --> PRELIMINARY_SUBMITTED: submit_proposal (CNĐT nộp thuyết minh BM.24)
  PRELIMINARY_SUBMITTED --> SELECTION_APPROVED: select_pass (HĐ tuyển chọn ≥55đ + QĐ BM.21)
  PRELIMINARY_SUBMITTED --> REJECTED: select_fail
  SELECTION_APPROVED --> CONTRACT_SIGNED: sign_contract
  SELECTION_APPROVED --> REJECTED: contract_timeout
  CONTRACT_SIGNED --> IN_PROGRESS: start
  IN_PROGRESS --> MODIFICATION_REQUESTED: request_change (BM.08)
  MODIFICATION_REQUESTED --> IN_PROGRESS: change_approved / change_rejected
  IN_PROGRESS --> CANCELLATION_REQUESTED: request_cancel (CNĐT đơn xin thanh lý)
  CANCELLATION_REQUESTED --> LIQUIDATED_EARLY: cancel_approved (BM.17-19)
  CANCELLATION_REQUESTED --> IN_PROGRESS: cancel_rejected
  IN_PROGRESS --> ACCEPTANCE_REQUESTED: request_acceptance (BM.11)
  ACCEPTANCE_REQUESTED --> EVALUATED: acceptance_done (BM.14/16)
  EVALUATED --> REVISION_REQUIRED: result_pass (cần hoàn thiện)
  EVALUATED --> LIQUIDATED: result_fail (Không đạt)
  REVISION_REQUIRED --> COMPLETED: handover_done (BM.23 + BM.12 + BM.20)
  COMPLETED --> [*]
  LIQUIDATED --> [*]
  LIQUIDATED_EARLY --> [*]
  REJECTED --> [*]
```

## 3. Bảng chuyển trạng thái (nguồn cho `DeTaiWorkflowService`)
| action | from | to | Ai được làm | Điều kiện tiên quyết (guard) |
|--------|------|----|-------------|------------------------------|
| `submit` | DRAFT | PROPOSED | CNĐT (chủ đề tài) | Đợt đang mở & trong hạn; BM.01 đủ trường bắt buộc; nếu có "sản phẩm ứng dụng" thì có BM.02 |
| `return` | PROPOSED | DRAFT | QLKH, BCN_KHOA (khoa mình) | Bắt buộc `ly_do` |
| `screen_ok` | PROPOSED | SCREENED | QLKH | Đề xuất đã qua BCN Khoa (đã vào BM.03) |
| `list_pass` | SCREENED | LIST_APPROVED | QLKH (sau khi hội đồng DANH_MUC chốt) | Có biên bản BM.05 kết luận Đạt |
| `list_fail` | SCREENED | REJECTED | QLKH | BM.05 kết luận Không đạt |
| `submit_proposal` | LIST_APPROVED | PRELIMINARY_SUBMITTED | CNĐT | Có BM.24 (thuyết minh) đã upload; nộp qua Khoa → QLKH |
| `select_pass` | PRELIMINARY_SUBMITTED | SELECTION_APPROVED | QLKH | BM.07: điểm TB cuối ≥55 và không tiêu chí nào dưới tối thiểu; có QĐ BM.21 |
| `select_fail` | PRELIMINARY_SUBMITTED | REJECTED | QLKH | BM.07 không đạt |
| `sign_contract` | SELECTION_APPROVED | CONTRACT_SIGNED | QLKH | Có `hop_dong` (số, ngày ký, file scan BM.22); ≤ hạn ký |
| `contract_timeout` | SELECTION_APPROVED | REJECTED | Hệ thống (job) / QLKH | Quá hạn ký theo cấu hình |
| `start` | CONTRACT_SIGNED | IN_PROGRESS | Hệ thống tự động ngay khi ký (hoặc QLKH) | – |
| `request_change` | IN_PROGRESS | MODIFICATION_REQUESTED | CNĐT | Tạo `yeu_cau_dieu_chinh` (BM.08); gia hạn: trong 6 tháng kể từ khi thực hiện |
| `change_approved/rejected` | MODIFICATION_REQUESTED | IN_PROGRESS | BGH/QLKH (`id_nguoi_duyet`) | Nếu gia hạn → cộng `so_thang_gia_han`; nếu hội đồng đánh giá tiến độ → BM.10 |
| `request_cancel` | IN_PROGRESS | CANCELLATION_REQUESTED | CNĐT | Đơn xin thanh lý (loại `DUNG_DE_TAI`) |
| `cancel_approved` | CANCELLATION_REQUESTED | LIQUIDATED_EARLY | BGH/QLKH | QĐ BM.17 + BM.19 |
| `request_acceptance` | IN_PROGRESS | ACCEPTANCE_REQUESTED | CNĐT (qua Khoa) | Có BM.11, báo cáo tổng kết (BM.25), sản phẩm đăng ký, thông tin KQNC |
| `acceptance_done` | ACCEPTANCE_REQUESTED | EVALUATED | QLKH | QĐ BM.13; BM.14 từ tất cả thành viên đã chốt; BM.16 có |
| `result_pass` | EVALUATED | REVISION_REQUIRED | Hệ thống/QLKH | Xếp loại ≥ Đạt (≥50) |
| `result_fail` | EVALUATED | LIQUIDATED | QLKH | Xếp loại Không đạt (<50) → hội đồng thanh lý BM.17/18/19 |
| `handover_done` | REVISION_REQUIRED | COMPLETED | QLKH | BM.23 + BM.12 (bàn giao) + BM.20 (số xác nhận) |

## 4. Hành vi bắt buộc cho mỗi transition
1. Mở transaction; khóa hàng đề tài (`SELECT ... FOR UPDATE`).
2. Kiểm: trạng thái hiện tại == from, actor có quyền + trong phạm vi dữ liệu, guard thỏa.
3. Cập nhật `trang_thai`; ghi `nhat_ky_he_thong` (`hanh_dong='TRANSITION:<action>'`, chi_tiet {from,to,payload}).
4. Gửi thông báo cho các bên liên quan (bảng ở §5).
5. Commit; trả về đề tài sau cập nhật + danh sách `availableActions` cho actor.

## 5. Ma trận thông báo
| Sự kiện | Gửi tới |
|---------|---------|
| Mở đợt đăng ký | Mọi GV/BCN Khoa (email + in-app) |
| submit | BCN Khoa của khoa |
| return | CNĐT (kèm lý do) |
| Lập hội đồng | Thành viên hội đồng + CNĐT các đề tài liên quan |
| Có kết quả BM.05/07/16 | CNĐT, BCN Khoa |
| QĐ BM.21 | CNĐT, BCN Khoa, P.KH-TC |
| Sắp quá hạn ký HĐ / báo cáo / nghiệm thu (T-7, T-1) | CNĐT, QLKH |
| BM.08 được duyệt/từ chối | CNĐT, BCN Khoa |

## 6. Job định kỳ (cron)
- Hằng ngày 01:00: quét `SELECTION_APPROVED` quá hạn ký → `contract_timeout`.
- Hằng ngày 07:00: nhắc hạn (kết thúc đề tài = `ngay_ky` + `thoi_gian_thuc_hien` + gia hạn).
- Đóng đợt đăng ký khi quá `ngay_ket_thuc` (`trang_thai_mo=false`).
