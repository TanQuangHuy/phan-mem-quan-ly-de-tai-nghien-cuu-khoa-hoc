-- seed.sql – dữ liệu danh mục ban đầu (chạy sau migration_v2.sql)
-- Danh sách khoa dưới đây là MẪU để chạy thử – thay bằng danh mục thật của Trường.
USE DATN;

INSERT INTO `khoa` (`ma_khoa`,`ten_khoa`,`loai_khoa`) VALUES
('QLKH','Phòng Quản lý Khoa học và Hợp tác Quốc tế','PHONG'),
('KHTC','Phòng Kế hoạch – Tài chính','PHONG'),
('BGH','Ban Giám hiệu','PHONG'),
('TTHL','Trung tâm Học liệu và Truyền thông','TRUNG_TAM'),
('CK','Khoa Cơ khí','KHOA'),
('DIEN','Khoa Điện','KHOA'),
('DTVT','Khoa Điện tử – Viễn thông','KHOA'),
('CNTT','Khoa Công nghệ Thông tin','KHOA'),
('XD','Khoa Xây dựng','KHOA'),
('KT','Khoa Kinh tế','KHOA'),
('NN','Khoa Ngoại ngữ','KHOA');

INSERT INTO `vai_tro` (`ma_vai_tro`,`ten_vai_tro`,`mo_ta`) VALUES
('ADMIN','Quản trị hệ thống','Quản lý người dùng, danh mục, cấu hình, nhật ký'),
('QLKH','Phòng QLKH&HTQT','Chuyên viên/Trưởng phòng: điều phối toàn bộ quy trình'),
('BCN_KHOA','Ban chủ nhiệm Khoa','Tiếp nhận, tổng hợp đề xuất của đơn vị'),
('HOI_DONG','Thành viên hội đồng','Chấm điểm, nhận xét'),
('GIANG_VIEN','Cán bộ giảng viên','Đề xuất đề tài'),
('CHU_NHIEM','Chủ nhiệm đề tài','Thực hiện, báo cáo, nghiệm thu'),
('THANH_VIEN','Thành viên đề tài','Tham gia đề tài'),
('SINH_VIEN','Sinh viên','Đề tài cấp sinh viên (phase 2)')
ON DUPLICATE KEY UPDATE `ten_vai_tro`=VALUES(`ten_vai_tro`);

-- Người dùng demo + đợt đăng ký: tạo bằng `DataSeeder` của Spring Boot (@Profile("dev"), băm mật khẩu bằng BCrypt, KHÔNG nhét hash vào SQL).
-- Tài khoản demo gợi ý (mật khẩu đặt qua biến môi trường SEED_DEFAULT_PASSWORD):
--   admin / qlkh01 / bcn_cntt / gv_a (CNĐT) / gv_b / hd_01..hd_05 / bgh / khtc
