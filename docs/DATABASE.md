# DATABASE – Rà soát schema `DATN` & đề xuất

Schema gốc: 14 nhóm bảng, MySQL InnoDB, utf8mb4. Dưới đây là kết quả đối chiếu với QT.01-KHCN và BM.01–BM.25. Các thay đổi đã gom trong `migration_v2.sql` (chạy sau schema gốc, trên DB trống hoặc DB test).

## 1. Lỗi/rủi ro trong schema hiện tại
| # | Vấn đề | Hậu quả | Sửa |
|---|--------|---------|-----|
| 1 | `thanh_vien_hoi_dong.id_de_tai` **NOT NULL** nhưng comment nói "NULL nếu phân công toàn hội đồng" | Mâu thuẫn; với hội đồng danh mục/tuyển chọn (1 HĐ chấm nhiều đề tài) phải nhân bản mỗi thành viên × mỗi đề tài; vị trí (chủ tịch/thư ký) lặp | Tách: `thanh_vien_hoi_dong` chỉ còn (hội đồng, người, vị trí); thêm `hoi_dong_de_tai` (hội đồng × đề tài + kết quả tổng hợp). FK của `danh_gia_hoi_dong` chuyển sang 2 FK |
| 2 | UNIQUE `(id_hoi_dong,id_nguoi_dung,id_de_tai)` – nếu cho NULL thì MySQL **cho trùng** | Một người có thể vào cùng HĐ nhiều lần | Unique `(id_hoi_dong,id_nguoi_dung)` |
| 3 | Không có nơi lưu kết quả tổng hợp BM.05/07/16/19 (số phiếu, điểm TB ban đầu/cuối, hợp lệ, xếp loại, ngày họp, địa điểm, có mặt/vắng, khách mời) | Không dựng được biên bản | `hoi_dong_de_tai` |
| 4 | `danh_gia_hoi_dong.loai_bieu_mau` thiếu **BM15** (phản biện); không có cờ chốt phiếu | Thiếu phiếu phản biện; sửa điểm sau khi tổng hợp | Thêm `BM15`, `da_chot`, `ngay_chot`, `hop_le` |
| 5 | `trang_thai_ket_qua` trộn `DAT/KHONG_DAT` (BM04/06/18) với `EXCELLENT/GOOD/FAIR/AVERAGE` (BM14) – "Đạt (50–69)" nằm ở `AVERAGE` gây nhầm | Dễ map sai xếp loại | Giữ enum nhưng **quy ước**: `AVERAGE` = "Đạt" (50–69); thêm `KHONG_DAT` cho BM14 (đã có). Ghi rõ trong code; thêm `xep_loai_nghiem_thu` ở `de_tai` |
| 6 | `de_tai` thiếu hầu hết trường của BM.01/BM.24: mục tiêu, tính cấp thiết, nội dung, hiệu quả, ngày bắt đầu/kết thúc, gia hạn, điểm, xếp loại, số xác nhận, cờ quyết toán/đóng hồ sơ | Không lưu được thuyết minh | Thêm cột (migration §2) |
| 7 | Không có bảng cho: kinh phí chi tiết 10 khoản, tiến độ, sản phẩm, đơn vị phối hợp, bàn giao, quyết toán, thông báo, cấu hình, danh mục biểu mẫu | Thiếu dữ liệu BM.02/09/12/24 và nhắc hạn | Bảng mới |
| 8 | `hoi_dong` lặp `so_quyet_dinh`, `ngay_quyet_dinh` với `quyet_dinh` (đã có `id_quyet_dinh`) | Dữ liệu lệch nhau | Giữ để tương thích; **nguồn sự thật = `quyet_dinh`**; code chỉ đọc qua join, đánh dấu cột cũ deprecated |
| 9 | `hop_dong.id_de_tai` không UNIQUE | 1 đề tài nhiều hợp đồng | Thêm UNIQUE |
| 10 | `nhat_ky_he_thong.id_nguoi_dung` NOT NULL | Job hệ thống / đăng nhập thất bại không ghi được | Cho NULL |
| 11 | `nguoi_dung.loai_nguoi_dung` (1 giá trị) song song `nguoi_dung_vai_tro` (nhiều) | Hai nguồn phân quyền | Quy ước: `loai_nguoi_dung` = vai trò chính để hiển thị; **quyền = hợp `nguoi_dung_vai_tro`**. Thêm vai_tro `BGH`, `KH_TC` |
| 12 | Thiếu thông tin người dùng cho biểu mẫu: học vị, chức danh KH, đơn vị công tác, chuyên môn, năm sinh, địa chỉ, cờ người ngoài trường | Không in được BM.11/15/24 | Thêm cột vào `nguoi_dung` |
| 13 | `tai_lieu_du_an.ma_bieu_mau` là VARCHAR tự do | Sai mã | FK sang `bieu_mau_danh_muc` |
| 14 | `thanh_vien_de_tai` có vai trò `CHU_NHIEM` trùng `de_tai.id_chu_nhiem` | Lệch dữ liệu khi đổi CNĐT (BM.08) | Quy ước service: luôn đồng bộ trong 1 transaction; đúng 1 `CHU_NHIEM`/đề tài do service kiểm (cột sinh + unique không dùng được vì FK có CASCADE) |
| 15 | `dot_dang_ky` thiếu quỹ kinh phí, hạn ký hợp đồng | Không "rà soát, cân đối tổng kinh phí" (bước 3) | Thêm `quy_kinh_phi`, `so_ngay_han_ky_hop_dong` |
| 16 | `hoi_dong.loai_hoi_dong` thiếu loại đánh giá tiến độ (BM.10) | Không biểu diễn HĐ đánh giá tiến độ | Thêm `TIEN_DO` |
| 17 | `khoa.loai_khoa` có `PHONG`: nên cho phép tạo Phòng QLKH&HTQT, KH-TC | OK | Seed |

## 2. Mô hình sau nâng cấp (tóm tắt quan hệ)
```
khoa 1─n nguoi_dung ; nguoi_dung n─n vai_tro (nguoi_dung_vai_tro)
dot_dang_ky 1─n de_tai ; khoa 1─n de_tai ; nguoi_dung(CNĐT) 1─n de_tai
de_tai 1─n thanh_vien_de_tai | de_tai_kinh_phi_chi_tiet | de_tai_tien_do | de_tai_san_pham
       | don_vi_phoi_hop | bao_cao_tien_do | yeu_cau_dieu_chinh | tai_lieu_du_an | thong_bao
de_tai 1─1 hop_dong ; de_tai 1─0..1 bien_ban_ban_giao ; de_tai 1─0..1 quyet_toan
quyet_dinh 1─n quyet_dinh_de_tai n─1 de_tai ; quyet_dinh 1─n hoi_dong
hoi_dong 1─n thanh_vien_hoi_dong n─1 nguoi_dung
hoi_dong 1─n hoi_dong_de_tai n─1 de_tai   (kết quả tổng hợp BM05/07/16/19)
danh_gia_hoi_dong ─► (thanh_vien_hoi_dong) & (hoi_dong_de_tai)
bieu_mau_danh_muc 1─n tai_lieu_du_an
```

## 3. Quy ước dữ liệu JSON
- `danh_gia_hoi_dong.chi_tiet_diem`:
  - BM04: `{"tieu_chi":{"1.1":{"ket_qua":"DAT","ghi_chu":""}, ...,"8":{"ket_qua":"DAT"}}}`
  - BM06: `{"tieu_chi":{"1":8,"2":9,...,"10":6}}` (10 khoá, điểm số)
  - BM14: `{"tieu_chi":{"1.1":14,"1.2":13,"1.3":4,"1.4":4,"1.5":8,"2.1":9,"2.2":8,"3.1":9,"3.2":4,"3.3":4,"4":5,"5":0}}`
  - BM15/BM18: `{"noi_dung":{"muc_1":"…","muc_2":"…"}}`
- `bao_cao_tien_do.chi_tiet` (BM09): `{"noi_dung_nc":[{"stt":1,"theo_thuyet_minh":"","da_thuc_hien":"","tu_danh_gia":""}],"san_pham":[…],"kinh_phi":{"duoc_cap":0,"da_chi":0,"da_quyet_toan":0,"giai_trinh":"","tu_danh_gia":""},"ke_hoach_tiep":{"noi_dung":"","ket_qua":"","kinh_phi":0},"kien_nghi":""}`
- `yeu_cau_dieu_chinh.chi_tiet_thay_doi` (BM08): `{"ten_de_tai":{"ly_do":"","noi_dung":""},"noi_dung_ket_qua":{…},"chu_nhiem":{…},"tien_do_thoi_gian":{…},"kinh_phi":{…}}` (chỉ khoá nào thay đổi mới có).

## 4. Chỉ mục & hiệu năng
Thêm index: `de_tai(id_dot)`, `de_tai(ma_khoa,trang_thai)`, `de_tai(id_chu_nhiem)`, `nguoi_dung(ma_khoa,loai_nguoi_dung)`, `thong_bao(id_nguoi_nhan,da_doc)`, `nhat_ky_he_thong(ten_thuc_the,id_thuc_the)`, `nhat_ky_he_thong(ngay_tao)`.

## 5. Chiến lược migration
Dùng **Flyway** (Spring Boot): `V1__schema.sql` = schema gốc, `V2__migration_v2.sql` = file này, `V3__seed.sql`; `ddl-auto=validate`. Bỏ dòng `CREATE DATABASE`/`USE` khi đưa vào Flyway. `migration_v2.sql` là bản thuần SQL – nếu DB đã có dữ liệu, đọc kỹ §"Chuyển dữ liệu" đầu file (copy `thanh_vien_hoi_dong` → `hoi_dong_de_tai`, khử trùng).
