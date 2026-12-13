# FORMS_CATALOG – 25 biểu mẫu QT.01-KHCN → dữ liệu & chức năng

Mã trong hệ thống: `BM01`…`BM25` (khớp enum `loai_bieu_mau` và `tai_lieu_du_an.ma_bieu_mau`). Mỗi biểu mẫu có 2 dạng: **(A) nhập trực tiếp trên form** → lưu cột/bảng riêng, xuất .docx từ template; **(B) upload file scan/ký** → `tai_lieu_du_an`. Thời gian lưu: văn bản gốc để trống ⇒ cấu hình `bieu_mau_danh_muc.thoi_gian_luu_nam` (NULL = vĩnh viễn).

| BM | Tên biểu mẫu | Bước | Người lập | Dữ liệu lưu ở | Nơi lưu (theo mục 6) | Dạng |
|----|--------------|------|-----------|----------------|----------------------|------|
| 01 | Đề xuất đề tài KH&CN cấp Trường | 1,2 | CNĐT | `de_tai` (tieu_de, linh_vuc, muc_tieu, tinh_cap_thiet, noi_dung_chinh, san_pham_du_kien, hieu_qua_du_kien, tong_khoan, thoi_gian_thuc_hien) + `de_tai_san_pham` | P.QLKH&HTQT | A + xuất |
| 02 | Giấy xác nhận phối hợp & sử dụng sản phẩm | 2 | CNĐT + đơn vị phối hợp | `don_vi_phoi_hop` + file scan | P.QLKH&HTQT | A + B |
| 03 | Danh mục đề tài KH&CN cấp Trường | 2 | BCN Khoa (tổng hợp), QLKH (toàn trường) | **Sinh tự động** từ `de_tai` theo đợt/khoa (STT, tên, CNĐT, cấp thiết, mục tiêu, kết quả, thời gian, kinh phí: tổng/NS/khác) | P.QLKH&HTQT, BCN Khoa | Xuất |
| 04 | Phiếu đánh giá đề xuất | 4 | Thành viên HĐ danh mục | `danh_gia_hoi_dong` (BM04) | P.QLKH&HTQT | A |
| 05 | Biên bản họp HĐ xác định danh mục | 4 | Thư ký HĐ | `hoi_dong_de_tai` (kết quả, số phiếu, nội dung sửa đổi) | P.QLKH&HTQT | A (tự tổng hợp) + xuất |
| 06 | Phiếu đánh giá thuyết minh | 5 | Thành viên HĐ tuyển chọn | `danh_gia_hoi_dong` (BM06; chi_tiet_diem 10 tiêu chí) | P.QLKH&HTQT | A |
| 07 | Biên bản họp HĐ tuyển chọn CNĐT | 5 | Thư ký HĐ | `hoi_dong_de_tai` (điểm TB đầu/cuối, hợp lệ) | P.QLKH&HTQT | A (tự tổng hợp) + xuất |
| 08 | Phiếu đề nghị thay đổi, bổ sung thuyết minh | 8,9 | CNĐT (+ HĐ KH&ĐT Khoa ký) | `yeu_cau_dieu_chinh` (+ chi_tiet_thay_doi JSON: tên, nội dung/kết quả, CNĐT, tiến độ/thời gian, kinh phí) | P.QLKH&HTQT | A + xuất |
| 09 | Báo cáo tình hình thực hiện đề tài | 9 | CNĐT | `bao_cao_tien_do` (BM09; chi_tiet JSON: nội dung NC, sản phẩm, kinh phí cấp/đã chi/quyết toán, kế hoạch tiếp, kiến nghị) | P.QLKH&HTQT | A + xuất |
| 10 | Biên bản HĐ đánh giá tình hình thực hiện | 9 | Thư ký HĐ / đoàn kiểm tra | `bao_cao_tien_do` (BM10) + `id_hoi_dong` | P.QLKH&HTQT | A + xuất |
| 11 | Đề nghị nghiệm thu chính thức | 11 | BCN Khoa + P.QLKH | `hoi_dong` (loai=NGHIEM_THU, trang_thai=`DE_XUAT`) + `thanh_vien_hoi_dong` (đề xuất 5–7 TV); khi có QĐ BM.13 → `DA_CO_QUYET_DINH` | P.QLKH&HTQT | A + xuất |
| 12 | Biên bản bàn giao sản phẩm | 12 | CNĐT, Đơn vị nhận, P.QLKH | `bien_ban_ban_giao` | P.QLKH&HTQT, VP Khoa | A + xuất |
| 13 | QĐ thành lập HĐ đánh giá, nghiệm thu + danh sách | 11 | P.QLKH → BGH | `quyet_dinh` (THANH_LAP_HOI_DONG) + `hoi_dong.id_quyet_dinh` | P.QLKH&HTQT, BGH | A + xuất |
| 14 | Phiếu đánh giá nghiệm thu (100đ) | 11 | Thành viên HĐ | `danh_gia_hoi_dong` (BM14) | P.QLKH&HTQT | A |
| 15 | Phiếu nhận xét phản biện | 11 | Phản biện 1, 2 | `danh_gia_hoi_dong` (BM15, chi_tiet_diem = văn bản) | P.QLKH&HTQT | A |
| 16 | Biên bản họp HĐ đánh giá nghiệm thu | 11 | Thư ký HĐ | `hoi_dong_de_tai` (xếp loại) | P.QLKH&HTQT, CNĐT | A (tự tổng hợp) + xuất |
| 17 | QĐ thành lập HĐ thanh lý + danh sách | 12 | P.QLKH → BGH | `quyet_dinh` + `hoi_dong` (THANH_LY) | P.QLKH&HTQT, BGH | A + xuất |
| 18 | Phiếu nhận xét thanh lý | 12 | Thành viên HĐ thanh lý | `danh_gia_hoi_dong` (BM18) | P.QLKH&HTQT | A |
| 19 | Biên bản họp HĐ thanh lý | 12 | Thư ký HĐ | `hoi_dong_de_tai` + `hop_dong` (da_thanh_ly…) | P.QLKH&HTQT | A + xuất |
| 20 | Giấy xác nhận hoàn thành đề tài | 12 | P.QLKH → Hiệu trưởng | `de_tai.so_xac_nhan_hoan_thanh` + xuất | P.QLKH&HTQT, P.KH-TC, CNĐT | Xuất |
| 21 | QĐ phê duyệt kinh phí & giao nhiệm vụ | 6 | P.QLKH → BGH | `quyet_dinh` (GIAO_NHIEM_VU) + `quyet_dinh_de_tai` | P.QLKH&HTQT, BGH | A + xuất |
| 22 | Hợp đồng triển khai thực hiện | 7 | P.QLKH, CNĐT | `hop_dong` + file scan | P.QLKH&HTQT, P.KH-TC, CNĐT | A + B |
| 23 | Báo cáo giải trình hoàn thiện hồ sơ nghiệm thu | 12 | CNĐT (+ xác nhận Chủ tịch HĐ) | `tai_lieu_du_an.noi_dung` (JSON) + file scan | P.QLKH&HTQT | A + xuất |
| 24 | Thuyết minh đề tài (cover + 19 mục) | 5,8,10 | CNĐT | `de_tai` + `thanh_vien_de_tai` + `de_tai_tien_do` + `de_tai_san_pham` + `de_tai_kinh_phi_chi_tiet` + `don_vi_phoi_hop` | P.QLKH&HTQT, CNĐT | A (form nhiều bước) + xuất |
| 25 | Báo cáo tổng kết (quyển + Mẫu 1–4) | 11 | CNĐT | `tai_lieu_du_an` (file PDF/DOCX ≥50 trang) + **Mẫu 3/4** form (thông tin KQNC VN/EN) | P.QLKH&HTQT, TTHL&TL | B + A (Mẫu 3,4) |

## Chi tiết các biểu mẫu form nhiều trường

### BM.24 – Thuyết minh (form 19 mục, dùng wizard)
1. Tên đề tài · 2. Mã số · 3. Lĩnh vực (9 lựa chọn: Tự nhiên, Kỹ thuật, Môi trường, Kinh tế–XH–NV, Nông Lâm, ATLĐ, Giáo dục, Y Dược, Sở hữu trí tuệ) · 4. Loại hình (Cơ bản/Ứng dụng/Triển khai) · 5. Thời gian (12 tháng, từ…đến) · 6. Cơ quan chủ trì (cố định: Trường ĐHSPKT, 48 Cao Thắng, Hải Châu, Đà Nẵng, 0236.3822571, dhspktdn@ute.udn.vn; thủ trưởng lấy từ cấu hình) · 7. CNĐT (họ tên, học vị, chức danh KH, năm sinh, địa chỉ, ĐT, email, fax) · 8. Thành viên (họ tên, đơn vị & chuyên môn, nội dung được giao, vai trò: chủ nhiệm/thành viên chính/thành viên/thư ký KH, ngày công) · 9. Đơn vị phối hợp · 10. Tổng quan (ngoài nước/trong nước/công trình đã công bố – rich text) · 11. Tính cấp thiết · 12. Mục tiêu · 13. Đối tượng, phạm vi · 14. Cách tiếp cận, phương pháp · 15. Nội dung NC + bảng tiến độ (STT, công việc, sản phẩm, thời gian, người thực hiện) · 16. Sản phẩm (16.1 KH: bài báo QT/trong nước/hội thảo/khác; 16.2 đào tạo: cao học/NCS; 16.3 ứng dụng: 18 loại checkbox; 16.4 khác; 16.5 bảng tên SP–số lượng–yêu cầu KH) · 17. Hiệu quả (GD-ĐT, KT-XH) · 18. Phương thức chuyển giao & địa chỉ ứng dụng · 19. Kinh phí: bảng 10 khoản chi (tổng, Quỹ KHCN, nguồn khác, ghi chú) + bảng chi tiết dự trù (số ngày công) + bảng công thực hiện của thành viên (hệ số, ngày công, thành tiền).
**16.3 – 18 loại sản phẩm ứng dụng (giá trị `de_tai_san_pham.loai`):** MAU, VAT_LIEU, THIET_BI_MAY_MOC, GIONG_CAY_TRONG, GIONG_VAT_NUOI, QUI_TRINH_CONG_NGHE, TIEU_CHUAN, QUI_PHAM, SO_DO_BAN_THIET_KE, TAI_LIEU_DU_BAO, DE_AN, LUAN_CHUNG_KINH_TE, PHUONG_PHAP, CHUONG_TRINH_MAY_TINH, BAN_KIEN_NGHI, DAY_CHUYEN_CONG_NGHE, BAO_CAO_PHAN_TICH, BAN_QUY_HOACH.

### BM.01 – Đề xuất (rút gọn từ BM.24)
10 mục: tên · lĩnh vực · tính cấp thiết · mục tiêu · nội dung chính · sản phẩm & kết quả dự kiến (KQ dự kiến; SP khoa học: số bài báo nước ngoài/trong nước; SP đào tạo: số cao học, số SV tham gia; SP ứng dụng: mô tả, phạm vi, khả năng, địa chỉ ứng dụng) · hiệu quả · nhu cầu kinh phí · thời gian · liên hệ (ĐT/email). Quan hệ: BM.01 → "mầm" của BM.24; khi chuyển `LIST_APPROVED` hệ thống **copy dữ liệu BM.01 sang form BM.24** cho CNĐT bổ sung.

### BM.09 – Báo cáo tiến độ
I. Thông tin chung (tên, mã, chủ nhiệm, thời gian, tổng kinh phí) · II.1 bảng *nội dung nghiên cứu theo thuyết minh / đã thực hiện / tự đánh giá* · II.2 bảng *sản phẩm (KH/đào tạo/ứng dụng/khác) theo thuyết minh / đã đạt / tự đánh giá* · II.3 kinh phí (được cấp, đã chi + giải trình khoản chi, đã quyết toán, tự đánh giá) · III. Kế hoạch tiếp theo (nội dung, dự kiến kết quả, kinh phí) · IV. Kiến nghị. → lưu `bao_cao_tien_do` + `chi_tiet` JSON (schema trong migration comment).

### Mẫu xuất .docx (poi-tl)
Mỗi BM cần 1 template trong `backend/src/main/resources/templates/BMxx.docx` với tag poi-tl: `{{ten_de_tai}}`, `{{ma_de_tai}}`, `{{chu_nhiem}}`, bảng lặp `{{#thanh_vien}}` (hoặc `{{thanh_vien}}` với `LoopRowTableRenderPolicy`), `{{ngay}}`, `{{thang}}`, `{{nam}}`. Quốc hiệu, tiêu ngữ, "ĐẠI HỌC ĐÀ NẴNG – TRƯỜNG ĐẠI HỌC SƯ PHẠM KỸ THUẬT" cố định trong template. Người dùng tự dựng template từ file Word gốc của Phòng.

## Quy tắc lưu trữ (bước 14)
Khi đề tài ở `COMPLETED`/`LIQUIDATED`/`LIQUIDATED_EARLY`/`REJECTED`, QLKH bấm **Đóng hồ sơ**: kiểm tra đủ bộ hồ sơ bắt buộc theo nhánh (xem bảng "bộ hồ sơ bắt buộc"), ghi `da_dong_ho_so`, khóa chỉnh sửa tài liệu, cho tải zip toàn bộ.
| Nhánh | Hồ sơ bắt buộc |
|-------|----------------|
| Hoàn thành | BM01, BM03(lưu theo đợt), BM04/05, BM06/07, BM21, BM22, BM24, BM09 (≥1), BM11, BM13, BM14×n, BM15×2, BM16, BM23, BM12, BM20, BM25 |
| Thanh lý (không đạt/sớm) | BM01, BM21, BM22, BM24, BM17, BM18×n, BM19, (BM14/16 nếu đã nghiệm thu) |
| Bị loại | BM01, BM04/05 hoặc BM06/07 |
