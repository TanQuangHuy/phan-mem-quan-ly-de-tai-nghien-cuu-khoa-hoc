# UI_SCREENS – Màn hình theo vai trò (React + typeScript + Ant Design)

Layout chung: sider trái (menu theo vai trò) · header (chuông thông báo, tên, đổi vai trò nếu nhiều) · breadcrumb · nội dung. Tiếng Việt. Màu chủ đạo: xanh UTE (#0B5CAD) – chỉnh được ở theme token.

## Chung

- **Đăng nhập** · **Quên/đổi mật khẩu** · **Hồ sơ cá nhân** · **Thông báo** (danh sách + đánh dấu đã đọc).
- **Chi tiết đề tài** (dùng chung, tab theo quyền): _Tổng quan_ (thanh tiến trình 14 bước, trạng thái hiện tại, nút hành động `availableActions`) · _Thuyết minh_ · _Thành viên_ · _Kinh phí_ · _Tiến độ & sản phẩm_ · _Báo cáo/Điều chỉnh_ · _Hội đồng & điểm_ · _Hợp đồng & quyết định_ · _Tài liệu (theo biểu mẫu)_ · _Lịch sử_.

## CNĐT / Giảng viên

1. **Trang chủ**: đợt đang mở (đếm ngược), đề tài của tôi theo trạng thái, việc cần làm (hạn nộp báo cáo/ký hợp đồng).
2. **Tạo đề xuất (BM.01)**: wizard 4 bước (thông tin chung → mục tiêu/nội dung → sản phẩm/hiệu quả → kinh phí/thời gian). Lưu nháp tự động. Nộp → xác nhận.
3. **Soạn thuyết minh (BM.24)**: wizard 8 bước (cover+thông tin → thành viên → đơn vị phối hợp → tổng quan/cấp thiết/mục tiêu → phương pháp → nội dung + tiến độ (bảng) → sản phẩm (checkbox 18 loại + bảng) → kinh phí (bảng 10 khoản + công thành viên)). Tổng tiền tự cộng; cảnh báo khi vượt định mức.
4. **Hợp đồng**: xem BM.22 đã điền sẵn, phản hồi ý kiến, tải bản đã ký.
5. **Báo cáo tiến độ (BM.09)** & **Đề nghị thay đổi/gia hạn/dừng (BM.08)**.
6. **Nghiệm thu**: checklist hồ sơ (BM.11, báo cáo tổng kết BM.25, sản phẩm, minh chứng) → nộp; xem điểm/biên bản; **Hoàn thiện** (BM.23, bàn giao BM.12).

## BCN Khoa

- **Đề xuất của khoa** (lọc theo đợt) → duyệt/trả lại → **Lập danh mục BM.03** (xuất file) → gửi QLKH.
- **Đề nghị nghiệm thu (BM.11)**: chọn hội đồng đề xuất 5–7 thành viên (có cảnh báo thiếu phản biện ngoài trường).
- Thống kê khoa.

## QLKH (Phòng QLKH&HTQT)

- **Dashboard**: thẻ số liệu (đề xuất chờ rà soát, chờ lập HĐ, hợp đồng chưa ký, sắp quá hạn, chờ nghiệm thu), biểu đồ theo trạng thái/khoa.
- **Quản lý đợt đăng ký**.
- **Rà soát đề xuất**: bảng + cân đối kinh phí (tổng đăng ký vs quỹ của đợt, thanh tiến độ), thao tác hàng loạt.
- **Hội đồng**: tạo (4–5 loại), kéo-thả chọn thành viên + vị trí, gán đề tài, cảnh báo xung đột lợi ích, điểm danh, **màn hình tổng hợp biên bản** (bảng điểm các thành viên, đánh dấu điểm không hợp lệ (đỏ), điểm TB ban đầu/cuối, xếp loại, nút Chốt), xuất BM.05/07/16/19.
- **Quyết định**: BM.13/17/21 (soạn, gắn đề tài/kinh phí, upload bản ký).
- **Hợp đồng**: sinh BM.22, theo dõi hạn ký, tạm ứng/còn lại.
- **Theo dõi thực hiện**: báo cáo tiến độ, yêu cầu điều chỉnh chờ duyệt, quá hạn.
- **Hoàn thiện/Thanh lý/Đóng hồ sơ**: BM.20, BM.17–19, checklist hồ sơ bắt buộc, zip.
- **Kho biểu mẫu & Lưu trữ**: tra cứu theo mã đề tài/biểu mẫu/nơi lưu.
- **Thống kê & xuất Excel**.

## Thành viên hội đồng

- **Việc của tôi**: danh sách hội đồng/đề tài cần chấm (trạng thái: chưa chấm/đã nháp/đã nộp).
- **Phiếu chấm** theo loại: BM.04 (bảng Đạt/Không đạt + ghi chú), BM.06 (10 tiêu chí, ô nhập điểm có min/max và tổng tự cộng, badge "Đạt/Không đạt"), BM.14 (cây tiêu chí 5 nhóm), BM.15/18 (form nhận xét). Xem tài liệu đề tài ngay bên cạnh (split view). Nộp phiếu → khoá.
- **Thư ký/Chủ tịch**: màn tổng hợp biên bản.

## BGH

- Danh sách chờ ký/duyệt (QĐ BM.13/17/21, gia hạn/dừng đề tài); xem dashboard.

## KH-TC

- Danh sách hợp đồng cần tạm ứng/quyết toán; nhập số tiền quyết toán.

## ADMIN

- Người dùng, vai trò, khoa; cấu hình; nhật ký hệ thống (lọc + export); sao lưu.

## Thành phần tái sử dụng

`StatusTag` (màu theo trạng thái), `WorkflowStepper` (14 bước), `ActionBar` (nút theo availableActions + modal lý do), `MoneyInput`, `DocUploader` (phiên bản + trạng thái), `ScoreTable` (nhập điểm min/max), `CouncilMemberPicker`, `AuditTimeline`, `ExportButton` (docx/pdf).

## Bảng màu trạng thái gợi ý

DRAFT xám · PROPOSED xanh dương · SCREENED/LIST_APPROVED cyan · PRELIMINARY_SUBMITTED/SELECTION_APPROVED tím · CONTRACT_SIGNED/IN_PROGRESS xanh lá · MODIFICATION_REQUESTED/CANCELLATION_REQUESTED/ACCEPTANCE_REQUESTED cam · EVALUATED/REVISION_REQUIRED vàng · COMPLETED xanh đậm · REJECTED/LIQUIDATED/LIQUIDATED_EARLY đỏ.
