# BUSINESS_RULES – Quy tắc nghiệp vụ & công thức (trích từ biểu mẫu)

> Cài đặt thành **class thuần Java (không phụ thuộc Spring) có unit test JUnit** trong package `vn.edu.ute.nckh.danhgia.rules`; dùng `BigDecimal`, làm tròn `HALF_UP`. FE chỉ hiển thị.

## R1. BM.04 – Phiếu đánh giá đề xuất (hội đồng DANH_MUC)
- Mỗi thành viên đánh giá từng tiêu chí **Đạt / Không đạt** (+ ghi chú) cho 8 nhóm: Tên đề tài; Tính cấp thiết; Mục tiêu; Nội dung nghiên cứu; Sản phẩm & kết quả dự kiến; Kinh phí dự kiến; Hiệu quả dự kiến; Đánh giá chung.
- Lưu: `danh_gia_hoi_dong.loai_bieu_mau='BM04'`, `chi_tiet_diem` JSON `{ "tieu_chi": {"1.1":{"ket_qua":"DAT","ghi_chu":""}, ...}, "danh_gia_chung":"DAT" }`, `trang_thai_ket_qua` = `DAT`/`KHONG_DAT` theo mục "Đánh giá chung".

## R2. BM.05 – Biên bản xác định danh mục
- `so_phieu_dat` = số phiếu có "Đánh giá chung = Đạt"; `so_phieu_khong_dat` tương tự.
- **Kết luận Đạt** ⇔ `so_phieu_dat > (2/3) × số thành viên có mặt`. (Ghi chú gốc: "trên 2/3 thành viên có mặt").
- Đạt → đề tài vào danh mục tuyển chọn (`LIST_APPROVED`), kèm bảng nội dung sửa đổi/bổ sung theo 5 mục (tên, mục tiêu, nội dung, sản phẩm, kinh phí).
- Cần nhập: tổng thành viên, có mặt, vắng mặt, khách mời.

## R3. BM.06 – Phiếu đánh giá thuyết minh (hội đồng TUYEN_CHON)
| # | Tiêu chí | Min | Max |
|---|----------|-----|-----|
| 1 | Tổng quan tình hình nghiên cứu thuộc lĩnh vực đề tài | 3 | 10 |
| 2 | Tính cấp thiết của đề tài | 6 | 10 |
| 3 | Mục tiêu của đề tài | 7 | 10 |
| 4 | Cách tiếp cận và phương pháp nghiên cứu | 3 | 5 |
| 5 | Nội dung nghiên cứu và tiến độ thực hiện | 10 | 20 |
| 6 | Sản phẩm của đề tài | 12 | 18 |
| 7 | Hiệu quả, phương thức chuyển giao KQNC và khả năng ứng dụng | 5 | 10 |
| 8 | Kinh nghiệm NC, thành tích, năng lực quản lý của CNĐT và người tham gia | 3 | 5 |
| 9 | Tiềm lực của cơ quan chủ trì | 3 | 5 |
| 10 | Tính hợp lý của dự toán kinh phí đề nghị | 3 | 7 |
| | **Cộng** | **55** | **100** |
- Validate: mỗi điểm ∈ [min, max]? **Chú ý:** "Điểm tối thiểu" là ngưỡng đạt, KHÔNG phải ràng buộc nhập (có thể nhập 0). Cho nhập 0..max; cờ `duoi_toi_thieu` nếu < min.
- Phiếu **Phê duyệt** ⇔ tổng ≥ 55 **và** không tiêu chí nào dưới min. Ngược lại Không phê duyệt.
- `diem_tong` = tổng 10 tiêu chí (0–100, khớp CHECK trong DB).

## R4. BM.07 – Biên bản tuyển chọn CNĐT (tổng hợp điểm)
Đầu vào: danh sách `diem_tong` của các phiếu BM.06 (mỗi thành viên có mặt 1 phiếu).
1. `tong_so_diem` = Σ điểm; `tong_so_dau_diem` = số phiếu.
2. `diem_tb_ban_dau` = tong_so_diem / tong_so_dau_diem.
3. Phiếu **không hợp lệ** nếu `|điểm − diem_tb_ban_dau| > 20`. Còn lại hợp lệ.
4. `tong_diem_hop_le` = Σ điểm hợp lệ; `diem_tb_cuoi` = tong_diem_hop_le / số phiếu hợp lệ (làm tròn 2 chữ số).
5. **Phê duyệt** ⇔ `diem_tb_cuoi ≥ 55` **và** không tiêu chí nào dưới điểm tối thiểu (xét theo điểm trung bình từng tiêu chí của các phiếu hợp lệ; mặc định áp dụng: tiêu chí TB < min ⇒ không đạt). ASSUMPTION: ghi rõ trong UI.
- Ví dụ test: điểm [70, 72, 40, 68, 71] → TB đầu = 64.2; |40−64.2|=24.2>20 ⇒ loại; còn [70,72,68,71] TB cuối = 70.25 ⇒ đạt (nếu tiêu chí đủ).

## R5. BM.14 – Phiếu đánh giá nghiệm thu (tối đa 100)
| Nhóm | Tiêu chí | Max |
|------|----------|-----|
| 1 | **Mức độ hoàn thành so với thuyết minh** | **50** |
| | Mục tiêu | 15 |
| | Nội dung | 15 |
| | Cách tiếp cận và phương pháp NC | 5 |
| | Sản phẩm khoa học | 5 |
| | Sản phẩm ứng dụng | 10 |
| 2 | **Giá trị khoa học và ứng dụng** | **20** |
| | Giá trị khoa học | 10 |
| | Giá trị ứng dụng | 10 |
| 3 | **Hiệu quả nghiên cứu** | **20** |
| | Về giáo dục và đào tạo | 10 |
| | Về kinh tế – xã hội | 5 |
| | Phương thức chuyển giao KQNC và địa chỉ ứng dụng | 5 |
| 4 | Chất lượng báo cáo tổng kết và tóm tắt | 5 |
| 5 | Kết quả vượt trội (hướng dẫn SV NCKH đạt giải, công bố uy tín, đơn vị ứng dụng) | 5 |
| | **Cộng** | **100** |
- Điểm từng dòng ≤ max; tổng nhóm = tổng các dòng con.

## R6. BM.16 – Tổng hợp nghiệm thu & xếp loại
- Cùng cách tính điểm hợp lệ như R4 (lệch >20 so với TB ban đầu ⇒ loại). `diem_tb_cuoi` làm tròn 2 chữ số.
- **Xếp loại (theo `diem_tb_cuoi`):** Xuất sắc 95–100 · Tốt 85–<95 (nguyên văn 85–94) · Khá 70–<85 · Đạt 50–<70 · Không đạt <50.
  - Triển khai biên bằng `>=`: ≥95 EXCELLENT; ≥85 GOOD; ≥70 FAIR; ≥50 AVERAGE ("Đạt" – map `AVERAGE` hoặc `DAT`; xem DATABASE.md: nên đổi tên enum); <50 `KHONG_DAT`.
- Ánh xạ enum hiện tại: `EXCELLENT`=Xuất sắc, `GOOD`=Tốt, `FAIR`=Khá, `AVERAGE`=Đạt, `KHONG_DAT`=Không đạt.
- Kết quả: ≥50 → `result_pass` (cần hoàn thiện theo BM.23); <50 → `result_fail` (thanh lý).

## R7. BM.15 – Phiếu nhận xét phản biện
Dạng văn bản tự do theo 5 nhóm ý kiến (hoàn thành so với thuyết minh; giá trị KH & ứng dụng; hiệu quả; kết quả vượt trội; ý kiến khác). Lưu `danh_gia_hoi_dong` (hiện thiếu `loai_bieu_mau='BM15'` → thêm, xem migration) với `chi_tiet_diem` JSON text. Chỉ người có vị trí `PHAN_BIEN_1/2` được tạo.

## R8. BM.18 – Phiếu nhận xét thanh lý; BM.19 – Biên bản thanh lý
Phiếu: nhận xét tự do các mục (nội dung đã làm, sản phẩm có, kinh phí đã chi, nội dung chưa thực hiện, kinh phí chưa sử dụng, kiến nghị). Biên bản tổng hợp: lý do thanh lý, kinh phí cấp/đã chi/đã quyết toán/chưa sử dụng, kết luận (thu hồi...). Ghi `hop_dong.da_thanh_ly`, `ngay_thanh_ly`, `ghi_chu_thanh_ly`.

## R9. Kinh phí & hợp đồng
- `thoi_gian_thuc_hien` mặc định **12 tháng** (BM.22 Điều 2, BM.24 mục 5).
- Tạm ứng: **50%** tổng kinh phí được duyệt, nếu CNĐT yêu cầu. `so_tien_con_lai = khoan_duoc_cap − tien_tam_ung` (thanh toán sau nghiệm thu & thủ tục hợp lệ).
- `khoan_duoc_cap` lấy từ `quyet_dinh_de_tai.kinh_phi_duoc_giao` (BM.21).
- `tong_khoan` (đề xuất) = tổng 10 khoản chi BM.24: (1) công lao động trực tiếp, (2) vật tư/nguyên vật liệu, (3) sửa chữa/mua sắm TSCĐ, (4) hội thảo KH/công tác phí, (5) thuê ngoài dịch vụ, (6) điều tra/khảo sát, (7) văn phòng phẩm/in ấn, (8) Hội đồng tự đánh giá, (9) quản lý chung, (10) khác. Dòng nào cũng chia nguồn: Quỹ KHCN / nguồn khác.
- Chi công lao động = Σ (hệ số × ngày công × đơn giá ngày công) theo `thanh_vien_de_tai.so_ngay_lam_viec` (đơn giá/hệ số cấu hình theo QĐ 215/QĐ-ĐHSPKT – **CẦN XÁC NHẬN bảng hệ số**).
- Cảnh báo (không chặn): `chi_phi_da_dung` (BM.09) > `khoan_duoc_cap`.

## R10. Báo cáo tiến độ & gia hạn (BM.08–BM.10)
- Gia hạn: CNĐT gửi đề nghị **trong vòng 6 tháng kể từ khi thực hiện đề tài** (từ `ngay_ky` hợp đồng). Quá hạn → chặn gửi (cho QLKH override kèm lý do).
- Có thể lập hội đồng đánh giá tiến độ (loại hội đồng: dùng `NGHIEM_THU` hoặc thêm `TIEN_DO`; xem migration) → BM.10.
- Nhà trường có thể thành lập đoàn kiểm tra đột xuất: BM.10 do QLKH lập (`bao_cao_tien_do.loai_bieu_mau='BM10'`).

## R11. Thành phần hội đồng
- Nghiệm thu: 5–7 thành viên; có Chủ tịch, 2 Phản biện (≥1 phản biện ngoài trường), Ủy viên, Thư ký (thư ký thuộc P.QLKH&HTQT theo BM.11). Danh mục/tuyển chọn: cấu hình (mặc định ≥3).
- Chủ tịch, thư ký: mỗi hội đồng đúng 1.
- Không cho thành viên hội đồng trùng với CNĐT/thành viên đề tài đang được chấm.
- Phản biện ngoài trường: cần ghi nhận `don_vi_cong_tac` (người ngoài = tài khoản `loai_nguoi_dung='HOI_DONG'` không thuộc khoa nào/hoặc cờ `la_nguoi_ngoai_truong` – xem migration).

## R12. Mã & số văn bản
- Mã đề tài: `T{năm}-{ma_khoa}-{seq3}`; số QĐ: `{số}/QĐ-ĐHSPKT`; số xác nhận hoàn thành BM.20: `KH-{năm}-{seq}`.
- Số QĐ unique theo (so_quyet_dinh, loai_quyet_dinh).

## R13. Lưu trữ (mục 6 quy trình)
Mỗi biểu mẫu có "nơi lưu" (P.QLKH&HTQT, BCN Khoa, BGH, P.KH-TC, CNĐT, VP Khoa, TTHL&TL). Thời gian lưu: để trống trong văn bản → **cấu hình**, mặc định "vĩnh viễn". Xem `FORMS_CATALOG.md`.
