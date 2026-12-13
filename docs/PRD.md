# PRD – Phần mềm Quản lý Đề tài KH&CN cấp Trường (UTE – ĐHĐN)

## 1. Bối cảnh & mục tiêu
Phòng QLKH&HTQT hiện quản lý đề tài bằng hồ sơ giấy theo QT.01-KHCN (25 biểu mẫu BM.01–BM.25). Mục tiêu: số hóa toàn bộ vòng đời đề tài, giảm thời gian xử lý, minh bạch trạng thái, chuẩn hóa lưu trữ, xuất được biểu mẫu chuẩn.
Căn cứ pháp lý (hiển thị ở trang giới thiệu): TT 22/2011/TT-BGDĐT; TTLT 55/2015/TTLT-BTC-BKHCN; QĐ 215/QĐ-ĐHSPKT & 216/QĐ-ĐHSPKT (09/3/2018).

## 2. Vai trò (khớp `nguoi_dung.loai_nguoi_dung` + `vai_tro`)
| Mã | Vai trò | Tương ứng quy trình |
|----|---------|---------------------|
| ADMIN | Quản trị hệ thống | Quản lý user, danh mục, cấu hình |
| QLKH | Chuyên viên/Trưởng phòng QLKH&HTQT | Ra thông báo, rà soát, lập hội đồng, hợp đồng, lưu hồ sơ |
| BCN_KHOA | Ban chủ nhiệm Khoa/Lãnh đạo đơn vị | Tiếp nhận, tổng hợp đề xuất, đề xuất hội đồng nghiệm thu |
| HOI_DONG | Thành viên hội đồng | Chấm phiếu BM04/06/14/18, nhận xét phản biện BM15 |
| GIANG_VIEN | Cán bộ giảng viên | Tạo đề xuất, trở thành CNĐT |
| CHU_NHIEM | Chủ nhiệm đề tài | Thuyết minh, báo cáo, nghiệm thu, thanh lý |
| THANH_VIEN | Thành viên đề tài | Xem, nhận nhiệm vụ |
| SINH_VIEN | Sinh viên | Phase 2 (đề tài cấp SV) |
| (ngoài DB) | BGH/Hiệu trưởng | Ký QĐ: dùng ADMIN hoặc thêm vai_tro `BGH` (xem DATABASE.md) |
| (ngoài DB) | P.KH-TC | Quyết toán: thêm vai_tro `KH_TC` |

Một người có thể nhiều vai trò (`nguoi_dung_vai_tro`). `loai_nguoi_dung` = vai trò chính; quyền thực tế tính từ **hợp** các vai trò + quan hệ dữ liệu (là CNĐT? thuộc khoa? thuộc hội đồng?).

## 3. Phạm vi chức năng (module)
**M1 Xác thực & người dùng**: đăng nhập, đổi/quên mật khẩu, hồ sơ cá nhân, CRUD user (ADMIN), gán vai trò, import user từ Excel.
**M2 Danh mục**: Khoa/Phòng/Trung tâm; lĩnh vực nghiên cứu (Tự nhiên, Kỹ thuật, Môi trường, Kinh tế-XH-NV, Nông Lâm, ATLĐ, Giáo dục, Y Dược, Sở hữu trí tuệ); loại hình (Cơ bản/Ứng dụng/Triển khai); mục chi (10 khoản BM.24).
**M3 Đợt đăng ký** (Bước 1): QLKH tạo đợt (năm học, thời gian, cấp), mở/đóng, gửi thông báo tới đơn vị.
**M4 Đề xuất đề tài** (Bước 2–3): CNĐT lập BM.01 (+ đính kèm BM.02 nếu có sản phẩm ứng dụng) → nộp lên BCN Khoa → Khoa lập danh mục BM.03 → gửi QLKH → QLKH kiểm tra, cân đối kinh phí, trả lại chỉnh sửa.
**M5 Hội đồng**: tạo hội đồng (4 loại: DANH_MUC, TUYEN_CHON, NGHIEM_THU, THANH_LY), phân công thành viên, gắn quyết định (BM.13/BM.17), thành phần 5–7 người (nghiệm thu: ≥1 phản biện ngoài trường).
**M6 Đánh giá/chấm điểm** (Bước 4,5,11,12): phiếu điện tử BM.04, BM.06, BM.14, BM.18; tổng hợp tự động ra biên bản BM.05, BM.07, BM.16, BM.19; phiếu nhận xét phản biện BM.15.
**M7 Phê duyệt & giao nhiệm vụ** (Bước 6): QĐ BM.21 (một QĐ – nhiều đề tài, kinh phí từng đề tài).
**M8 Hợp đồng** (Bước 7): sinh BM.22, CNĐT phản hồi, ký, tải bản scan; quá hạn ký → tự hủy đề tài (REJECTED/hủy).
**M9 Thực hiện & báo cáo** (Bước 8–10): thuyết minh chuẩn BM.24 (kinh phí, tiến độ, sản phẩm, nhân sự); BM.08 đề nghị thay đổi/gia hạn/dừng; BM.09 báo cáo tiến độ; BM.10 biên bản kiểm tra; tạm ứng/quyết toán theo hợp đồng.
**M10 Nghiệm thu** (Bước 11): BM.11 đề nghị, hồ sơ nghiệm thu, hội đồng, chấm BM.14, biên bản BM.16, xếp loại.
**M11 Hoàn thiện – bàn giao – thanh lý** (Bước 12): BM.23 giải trình, BM.12 bàn giao, BM.17–BM.19 thanh lý, BM.20 giấy xác nhận hoàn thành.
**M12 Quyết toán & lưu hồ sơ** (Bước 13–14): đánh dấu quyết toán (P.KH-TC), đóng hồ sơ, tra cứu lưu trữ theo "nơi lưu" (mục 6 quy trình).
**M13 Thông báo**: in-app + email cho mọi chuyển bước, nhắc hạn (ký hợp đồng, báo cáo, nghiệm thu).
**M14 Báo cáo – thống kê – dashboard**: số đề tài theo trạng thái/khoa/năm/lĩnh vực, kinh phí cấp vs đã dùng, tỉ lệ đạt, danh sách quá hạn; xuất Excel.
**M15 Nhật ký hệ thống**: tra cứu theo user/thực thể/thời gian (ADMIN).

## 4. User stories tiêu biểu (kèm tiêu chí nghiệm thu)
- US-01 *CNĐT tạo đề xuất*: nhập BM.01 đủ 10 mục, lưu nháp, nộp. **AC:** thiếu trường bắt buộc → không nộp; sau nộp đề tài `PROPOSED`, CNĐT không sửa trực tiếp; BCN Khoa nhận thông báo.
- US-02 *QLKH rà soát*: xem danh sách đề xuất theo đợt/khoa, tổng kinh phí đăng ký so với quỹ, trả lại kèm lý do. **AC:** trả lại → `DRAFT` + nhật ký + thông báo; đạt → `SCREENED`.
- US-03 *Lập hội đồng xác định danh mục*: chọn đề tài, chọn thành viên, ghi số/ngày QĐ. **AC:** thành viên hội đồng không được là CNĐT/thành viên của đề tài mình chấm (kiểm tra xung đột).
- US-04 *Chấm phiếu BM.04*: từng tiêu chí Đạt/Không đạt + ghi chú. **AC:** 1 phiếu/(hội đồng, đề tài, người chấm, mẫu) – trùng bị chặn; sau khi chủ tịch "chốt" không sửa được.
- US-05 *Tổng hợp BM.05*: tự đếm phiếu Đạt/Không đạt, kết luận "Đạt" nếu **> 2/3 thành viên có mặt** xếp Đạt. **AC:** hiển thị công thức, thư ký chỉnh nội dung sửa đổi/bổ sung rồi xuất .docx.
- US-06 *Chấm BM.06 & tổng hợp BM.07*: có điểm tối thiểu/tối đa từng tiêu chí; loại điểm lệch >20 so với trung bình ban đầu. **AC:** khớp ví dụ trong `BUSINESS_RULES.md` (test bắt buộc).
- US-07 *BGH ký QĐ BM.21*: tạo QĐ, gắn danh sách đề tài + kinh phí giao. **AC:** đề tài chuyển `SELECTION_APPROVED`; ghi `quyet_dinh_de_tai`.
- US-08 *Ký hợp đồng*: sinh BM.22 điền sẵn (12 tháng, tạm ứng 50% nếu CNĐT yêu cầu). **AC:** `CONTRACT_SIGNED` khi có số HĐ + ngày ký + file scan; quá hạn → hủy.
- US-09 *Báo cáo tiến độ BM.09*, *gia hạn BM.08* trong vòng 6 tháng; QLKH lập hội đồng đánh giá tiến độ (BM.10).
- US-10 *Nghiệm thu*: BM.11 → QĐ hội đồng BM.13 → chấm BM.14 → BM.16 → xếp loại (Xuất sắc/Tốt/Khá/Đạt/Không đạt). **AC:** "Không đạt" → nhánh thanh lý.
- US-11 *Hoàn thiện & bàn giao*: BM.23, BM.12, BM.20 (có số xác nhận `KH-20xx-xxx`).
- US-12 *Thanh lý sớm/không đạt*: BM.17 QĐ → BM.18 phiếu → BM.19 biên bản; cập nhật `hop_dong.da_thanh_ly`.
- US-13 *Dashboard QLKH*: lọc năm/khoa, xuất Excel.
- US-14 *Tra cứu lưu trữ*: tìm đề tài theo mã/tên/CNĐT/năm/khoa, tải đủ bộ hồ sơ (zip).

## 5. Phi chức năng
- Bảo mật: OWASP Top 10, RBAC kèm kiểm phạm vi dữ liệu, JWT hết hạn 8h + refresh, audit log.
- Hiệu năng: danh sách ≤ 500ms với 10k đề tài (index `trang_thai`, `ma_khoa`, `id_dot`).
- Khả dụng: backup DB hằng ngày; file upload quét kiểu MIME.
- Tương thích: Chrome/Edge/Firefox, responsive tới tablet.
- ISO 9001: mọi biểu mẫu có mã `BM.xx-QT.01-KHCN`, có thời gian lưu và nơi lưu (cấu hình được).
- i18n: tiếng Việt (mặc định); biểu mẫu BM.25-Mẫu 4 có bản tiếng Anh.

## 6. Ngoài phạm vi (phase 1)
Đề tài cấp sinh viên; ký số/chữ ký số thật (chỉ lưu file scan); tích hợp Quản lý tài chính trường (chỉ cờ "đã quyết toán"); cổng thanh toán.

## 7. Chỉ số thành công
100% đề tài mới đi qua hệ thống; thời gian từ nộp đề xuất → có danh mục giảm ≥30%; không còn biểu mẫu nhập tay trùng thông tin.

## 8. Rủi ro
Quy trình thực tế lệch văn bản (ví dụ dùng "Hội đồng KH&ĐT Khoa" ở BM.08, BM.24) → cần cấu hình; nhiều biểu mẫu chưa chuẩn cấu trúc (BM.24 dài) → lưu JSON + file đính kèm.

## 9. CẦN XÁC NHẬN (kèm mặc định)
1. Ai là người "chốt" biên bản hội đồng? → *Thư ký lập, Chủ tịch xác nhận*.
2. Tỉ lệ tạm ứng: 50% theo BM.22 → *cấu hình hệ thống, mặc định 50%*.
3. Số thành viên hội đồng nghiệm thu: BM.11 nói 5–7, BM.13 mẫu 5 → *cho phép 5–7*.
4. Hội đồng danh mục/tuyển chọn gồm mấy người? (quy trình không nêu) → *≥3, cấu hình*.
5. Thời hạn ký hợp đồng quá hạn → hủy: số ngày? → *cấu hình, mặc định 30 ngày kể từ QĐ BM.21*.
6. Có cần cổng riêng cho BGH ký duyệt online? → *Không, BGH được nhập số QĐ + upload scan*.
7. Mã đề tài sinh tự động? → *`T{năm}-{mã khoa}-{số thứ tự 3 chữ số}`, ví dụ `T2026-CK-007`*.
