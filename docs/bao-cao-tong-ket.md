# Báo cáo tổng kết: PoC Automation Test Framework

Tháng 12/2026

## 1. Tóm tắt

- Đã dựng được framework kiểm thử tự động giao diện web (Java, Selenium, Cucumber) và kiểm chứng trên site demo của OrangeHRM.
- 30 test case của 5 module chạy tự động, pass toàn bộ trên Chrome, Firefox và Edge (28/12/2026).
- Nhóm smoke tự chạy trên GitHub Actions mỗi khi đẩy code, mất khoảng 7 đến 10 phút.
- **Đề xuất:** áp dụng thí điểm cho một module của một dự án thật, bắt đầu bằng nhóm smoke. Điều kiện cần nhất là có môi trường test riêng.

## 2. Phạm vi

| Module | Test case | Smoke | Regression |
|---|---|---|---|
| Login | 5 | 2 | 3 |
| PIM (quản lý nhân viên) | 8 | 5 | 3 |
| Admin (quản lý tài khoản) | 6 | 3 | 3 |
| Leave (nghỉ phép) | 7 | 4 | 3 |
| My Info | 4 | 1 | 3 |
| **Tổng** | **30** | **15** | **15** |

Login_02 chạy với 2 bộ dữ liệu nên cả suite có 31 lượt chạy. Ngoài phạm vi: test API, mobile, hiệu năng.

## 3. Kết quả

| Tiêu chí | Kết quả |
|---|---|
| Chrome, Firefox, Edge (headless, 28/12/2026) | Mỗi trình duyệt 31/31 pass |
| Thời gian chạy cả suite, tuần tự | 12 đến 17 phút tùy trình duyệt |
| GitHub Actions (đến 28/12/2026) | 6/6 lần chạy smoke pass, không lần nào phải chạy lại |
| Khi test fail | Có ảnh chụp, log, danh sách đủ các điểm sai; chạy lại riêng được test fail |
| Dữ liệu test | Test tự tạo và tự xóa nhân viên, không cần chuẩn bị trước |

### Đối chiếu với kế hoạch

| Task | Đầu ra | Khác kế hoạch |
|---|---|---|
| 1. Thiết kế test case | Bảng 30 test case, các file feature dạng Gherkin | Không |
| 2. Thiết kế kiến trúc | [Tài liệu thiết kế](thiet-ke-framework.md) | Không |
| 3. PoC phần lõi và luồng chính | Phần lõi framework, test script của 5 module | Làm thêm Admin và My Info |
| 4. PoC mở rộng | Scenario Outline, dữ liệu JSON, 3 trình duyệt, Allure, GitHub Actions | Dùng JSON, không đọc dữ liệu từ Excel |
| 5. Tài liệu | Tài liệu thiết kế, [hướng dẫn sử dụng](huong-dan-su-dung.md), báo cáo này | Không |

## 4. Bài học

| Vấn đề gặp phải | Rút ra |
|---|---|
| Nhiều lỗi chập chờn do test thao tác khi trang chưa tải xong | Chờ dấu hiệu trang đã sẵn sàng (URL, ô đã có dữ liệu), không chỉ chờ icon loading biến mất |
| Có test pass dù kiểm tra chưa đúng ô cần kiểm | Mỗi test mới phải thử cho fail một lần trước khi tin kết quả pass |
| Một số lỗi chỉ lộ ra trên Firefox hoặc với dữ liệu ngẫu nhiên | Chạy định kỳ trên nhiều trình duyệt, không chỉ Chrome |
| Test liên quan đến ngày nghỉ sẽ fail nếu chạy ngày 31/12 | Tính ngày bằng code và thử cả thời điểm giao năm |
| Site dùng chung bị reset hoặc bị người khác xóa dữ liệu giữa chừng | Cần môi trường riêng để kết quả đáng tin |

## 5. Giới hạn

- Mới kiểm chứng trên site demo, chưa thử với ứng dụng của dự án thật.
- Suite chạy tuần tự. Muốn chạy song song phải sửa cách sinh mã nhân viên và username trước.
- CI chỉ chạy smoke trên Chrome; Firefox và Edge còn chạy ở máy cá nhân.
- Chưa đo thời gian test tay tương ứng nên chưa kết luận được mức tiết kiệm. Cần đo ở bước thí điểm.

## 6. Đề xuất lộ trình áp dụng

Thời gian dưới đây là ước lượng ban đầu cho một người làm toàn thời gian, cần chỉnh lại khi đã chọn dự án.

| Giai đoạn | Thời gian | Việc cần làm | Điều kiện để sang giai đoạn sau |
|---|---|---|---|
| 1. Chuẩn bị | 1 tuần | Chọn dự án và một module ít thay đổi giao diện; có môi trường test, tài khoản và quyền tạo dữ liệu; chọn 5 đến 10 case smoke, đo thời gian test tay | Có môi trường và danh sách case được thống nhất |
| 2. Thí điểm | 2 đến 3 tuần | Viết lại phần component theo giao diện dự án; tự động hóa các case đã chọn | Smoke pass 10 lần chạy liên tiếp không cần chạy lại |
| 3. Đưa vào CI | 1 tuần | Chạy smoke sau mỗi lần deploy lên môi trường test; thống nhất ai xem kết quả và xử lý test fail | Nhóm dùng kết quả smoke khi quyết định bàn giao bản build |
| 4. Mở rộng | Liên tục | Thêm regression theo mức ưu tiên; chạy hằng đêm trên nhiều trình duyệt; bật chạy song song | Rà soát hằng tháng: tỷ lệ test chập chờn, thời gian bảo trì |

**Dùng lại được:** cấu trúc các tầng, phần quản lý trình duyệt, cấu hình, báo cáo, CI.
**Phải viết lại:** component theo giao diện, page object, feature, phần dọn dữ liệu.

### Rủi ro khi áp dụng

| Rủi ro | Cách giảm |
|---|---|
| Không có môi trường test riêng hoặc dữ liệu không ổn định | Giải quyết ở giai đoạn 1, chưa có thì chưa viết test |
| Giao diện thay đổi nhiều, tốn công sửa test | Chọn module ổn định; đề nghị dev thêm thuộc tính cố định như `data-testid` |
| Test chập chờn làm mất niềm tin vào kết quả | Theo dõi danh sách test chập chờn trên CI, sửa trước khi thêm test mới |
| Chỉ một người biết framework | Dùng tài liệu hướng dẫn, review chéo, có ít nhất 2 người viết được test |

### Cần quyết định

1. Dự án và module nào làm thí điểm?
2. Môi trường test và tài khoản do ai cung cấp?
3. Ai phụ trách xem kết quả và bảo trì test sau thí điểm?
