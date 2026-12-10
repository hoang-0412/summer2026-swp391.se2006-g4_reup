### Construction Materials Management System (CMMS)

---

### 1 Actors

| # | Actor | Mô tả |
| :--- | :--- | :--- |
| 1 | **Admin** | Quản trị viên hệ thống: quản lý người dùng, vai trò, phân quyền động, cài đặt hệ thống và giám sát nhật ký truy cập (Access Logs). Chỉ tạo tài khoản thủ công cho Warehouse Manager và Warehouse Staff; tài khoản Supplier chỉ được cấp từ yêu cầu hợp lệ của Manager. |
| 2 | **Warehouse Staff** | Nhân viên kho nội bộ: khởi tạo yêu cầu nhập/xuất kho, thực hiện kiểm kê thực tế, đóng gói hàng hóa (Packing Checklist), tạo phiếu nhập/xuất kho (Receipts) và tải ảnh chứng từ lên Cloudinary. Không có quyền phê duyệt đơn. |
| 3 | **Warehouse Manager** | Quản lý kho: duyệt/từ chối yêu cầu nhập và xuất kho, quản lý danh mục loại vật tư, thiết lập ngưỡng tồn kho an toàn, điều chỉnh tồn kho, phê duyệt báo cáo kiểm kê, tạo RFQ, so sánh báo giá, tạo Purchase Order (PO), quản lý hồ sơ Supplier và xuất báo cáo vận hành. |
| 4 | **Supplier** | Nhà cung cấp đối tác: quản lý danh mục vật liệu cung ứng, nhận và phản hồi RFQ (gửi báo giá hoặc từ chối), xác nhận/từ chối Purchase Order, đề xuất vật liệu thay thế và cập nhật trạng thái giao hàng đến kho. |

---

### 2 Use Cases (UC)

| ID | Use Case | Actor | Feature | Mô tả nghiệp vụ |
| :--- | :--- | :--- | :--- | :--- |
| UC-01 | Login | Admin, Staff, Manager, Supplier | Authentication | Đăng nhập vào hệ thống theo tài khoản và mật khẩu đã đăng ký. |
| UC-02 | Logout | Admin, Staff, Manager, Supplier | Authentication | Kết thúc phiên đăng nhập, xóa session/cookie và chuyển về trang Login. |
| UC-03 | Change Password | Admin, Staff, Manager, Supplier | Authentication | Đổi mật khẩu tài khoản hiện tại theo chính sách bảo mật. |
| UC-04 | Edit Profile | Admin, Staff, Manager, Supplier | Authentication | Cập nhật thông tin cá nhân (họ tên, email, số điện thoại, địa chỉ). |
| UC-05 | Create User Account | Admin | Personnel Administration | Tạo mới tài khoản cho Warehouse Manager và Warehouse Staff. |
| UC-06 | User Accounts | Admin | Personnel Administration | Xem, tìm kiếm, lọc, cập nhật vai trò và kích hoạt/khóa tài khoản. |
| UC-07 | View Supplier Profiles | Warehouse Manager | Supplier Profiles | Xem danh sách, tìm kiếm, lọc và xem chi tiết hồ sơ nhà cung cấp. |
| UC-08 | View Inventory Dashboard | Staff, Manager | Stock Visibility | Xem biểu đồ và chỉ số tồn kho theo thời gian thực. |
| UC-09 | View Material Categories | Staff, Manager | Stock Visibility | Xem danh sách vật liệu phân nhóm theo danh mục. |
| UC-10 | Manage Material Types | Warehouse Manager | Stock Control | Quản lý thông số vật liệu và thiết lập ngưỡng tồn kho an toàn. |
| UC-11 | Adjust Inventory | Warehouse Manager | Stock Control | Điều chỉnh số lượng tồn kho thủ công kèm lý do. |
| UC-12 | View Inventory Logs | Warehouse Staff | Stock Control | Xem lịch sử tăng/giảm tồn kho theo trình tự thời gian. |
| UC-13 | View Access Logs | Admin | Access Monitoring | Giám sát nhật ký đăng nhập, đăng xuất và đăng nhập bị chặn. |
| UC-14 | Generate Operational Reports | Warehouse Manager | Business Intelligence | Xuất báo cáo tổng hợp nhập, xuất và tài chính theo khoảng thời gian. |
| UC-15 | Create Export Requests | Warehouse Staff | Export Execution | Tạo yêu cầu xuất kho cho khách hàng/nhà thầu. |
| UC-16 | View Export Requests List | Warehouse Staff | Export Execution | Xem danh sách theo dõi các yêu cầu xuất kho. |
| UC-17 | View Export Request Details | Warehouse Staff | Export Execution | Xem chi tiết vật tư, số lượng và thông tin giao hàng của đơn xuất. |
| UC-18 | Cancel Export Requests | Warehouse Staff | Export Execution | Hủy yêu cầu xuất kho đang ở trạng thái Pending. |
| UC-19 | Generate Export Receipts | Warehouse Staff | Export Execution | Tạo và in phiếu xuất kho chính thức, đồng thời trừ tồn kho. |
| UC-20 | View Staff / Export Dashboard | Warehouse Staff | Export Execution | Xem thống kê KPI nhập/xuất và tiến độ xử lý đơn hàng. |
| UC-21 | Review Export Request | Warehouse Manager | Export Execution | Phê duyệt hoặc từ chối yêu cầu xuất kho của khách hàng. |
| UC-22 | View Import Requests List | Staff, Manager | Import Procurement | Xem danh sách yêu cầu nhập kho kèm trạng thái và phân trang. |
| UC-23 | Create Import Request | Warehouse Staff | Import Procurement | Tạo yêu cầu nhập bổ sung vật tư khi tồn kho xuống thấp. |
| UC-24 | View Import Request Details | Staff, Manager | Import Procurement | Xem chi tiết vật tư, số lượng, lý do và trạng thái duyệt đơn nhập. |
| UC-25 | Confirm Import Requests | Supplier | Import Procurement | Xác nhận hoặc từ chối đơn đặt hàng và cập nhật tiến độ giao hàng. |
| UC-26 | Review Import Requests | Warehouse Manager | Import Procurement | Kiểm tra chi tiết yêu cầu nhập kho trước khi quyết định mua hàng. |
| UC-27 | Create Import Receipt | Warehouse Staff | Import Procurement | Kiểm đếm hàng thực nhận, tải ảnh chứng từ và cập nhật tồn kho. |
| UC-28 | Confirm Packing Requests | Warehouse Staff | Export Execution | Xác nhận vật tư đã được soạn và đóng gói tại khu vực xuất hàng. |
| UC-29 | Report Shortage of Material | Warehouse Staff | Stock Control | Gửi cảnh báo thiếu hụt vật tư tới quản lý khi tồn kho thực tế không đủ. |
| UC-30 | View Export Packing Queue | Warehouse Staff | Export Execution | Xem hàng đợi các đơn xuất đã duyệt cần đóng gói. |
| UC-31 | Role Permissions | Admin | Access Control | Bật/tắt quyền truy cập theo từng module cho vai trò Manager/Staff. |
| UC-32 | User Permissions | Admin | Access Control | Phân quyền chi tiết cho từng người dùng trong phạm vi vai trò. |
| UC-33 | View Import Request List | Warehouse Manager | Import Request Mgmt | Xem và tìm kiếm danh sách yêu cầu nhập kho. |
| UC-34 | View Import Request Detail | Warehouse Manager | Import Request Mgmt | Xem chi tiết yêu cầu nhập kho để duyệt hoặc tạo RFQ. |
| UC-35 | Reject Import Request | Warehouse Manager | Import Request Mgmt | Từ chối yêu cầu nhập kho đang Pending kèm lý do bắt buộc. |
| UC-36 | Create RFQ | Warehouse Manager | RFQ Management | Tạo yêu cầu báo giá (RFQ) từ yêu cầu nhập kho. |
| UC-37 | Select Suppliers for Materials | Warehouse Manager | RFQ Management | Chọn một hoặc nhiều nhà cung cấp cho từng vật liệu trong RFQ. |
| UC-38 | View RFQ List | Warehouse Manager | RFQ Management | Xem, tìm kiếm và lọc danh sách RFQ đã tạo. |
| UC-39 | View RFQ Detail | Warehouse Manager | RFQ Management | Xem chi tiết RFQ, vật liệu, nhà cung cấp và lịch sử trạng thái. |
| UC-40 | View Profile | Admin, Staff, Manager, Supplier | Authentication | Xem thông tin hồ sơ tài khoản cá nhân. |
| UC-41 | View Admin Dashboard | Admin | System Monitoring | Xem thống kê tài khoản, truy cập trong ngày và biểu đồ 6 tháng. |
| UC-42 | Manage Quotation Lists by Request | Warehouse Manager | Quotation Management | Quản lý và lọc danh sách yêu cầu đã nhận báo giá từ nhà cung cấp. |
| UC-43 | View Detailed Price Quote | Warehouse Manager | Quotation Management | Xem chi tiết và so sánh báo giá giữa các nhà cung cấp. |
| UC-44 | Select Supplier & Create PO | Warehouse Manager | Purchase Order Mgmt | Chọn nhà cung cấp tối ưu từ bảng so sánh và tự động tạo PO. |
| UC-45 | Manage Purchase Order Lists | Warehouse Manager | Purchase Order Mgmt | Xem, tìm kiếm, lọc và theo dõi danh sách Purchase Order. |
| UC-46 | View Purchase Order Details | Warehouse Manager | Purchase Order Mgmt | Xem chi tiết PO, vật tư đặt mua, đơn giá và tổng tiền. |
| UC-47 | Create Supplier Profile | Warehouse Manager | Supplier Profiles | Tạo mới hồ sơ nhà cung cấp (mặc định INACTIVE chờ Admin cấp tài khoản). |
| UC-48 | Modify Supplier Status | Warehouse Manager | Supplier Profiles | Kích hoạt hoặc vô hiệu hóa hồ sơ nhà cung cấp kèm lý do. |
| UC-49 | View Audit Reports List | Warehouse Staff | Audit Report | Xem danh sách phiếu kiểm kê kho (chưa báo cáo / đã báo cáo). |
| UC-50 | Input Audit Details | Warehouse Staff | Audit Report | Nhập số lượng thực tế, tình trạng chất lượng và lý do chênh lệch. |
| UC-51 | View Packing Checklists List | Warehouse Staff | Packing Checklist | Xem danh sách đơn xuất đã duyệt đang chờ đóng gói. |
| UC-52 | Input Packing Details | Warehouse Staff | Packing Checklist | Nhập số lượng thực tế đóng gói và báo cáo hàng hư hỏng/thiếu. |
| UC-53 | View Supplier Dashboard | Supplier | Supplier Dashboard | Xem tổng quan RFQ chờ, PO chờ, doanh thu cung ứng và biểu đồ. |
| UC-54 | Manage Supplier Material Catalog | Supplier | Material Catalog | Thêm, sửa, xóa vật liệu cung ứng kèm giá, lead time và hình ảnh. |
| UC-55 | View Supplier RFQ List | Supplier | RFQ Management | Xem danh sách RFQ đang ở trạng thái Pending được gửi tới. |
| UC-56 | View Supplier RFQ Detail | Supplier | RFQ Management | Xem chi tiết yêu cầu báo giá, hạn chót và danh sách vật liệu. |
| UC-57 | Reject RFQ | Supplier | RFQ Management | Từ chối RFQ đang Pending kèm lý do bắt buộc. |
| UC-58 | Submit Quotation | Supplier | Quotation Management | Gửi báo giá (đơn giá, lead time, điều khoản thanh toán) cho RFQ. |
| UC-59 | View Quotation History | Supplier | Quotation Management | Xem lịch sử báo giá đã gửi, bị từ chối hoặc quá hạn. |
| UC-60 | View Supplier PO List | Supplier | Purchase Order Mgmt | Xem danh sách Purchase Order đang chờ xác nhận. |
| UC-61 | View Supplier PO Detail | Supplier | Purchase Order Mgmt | Xem chi tiết đơn đặt hàng, vật liệu, đơn giá và lịch giao hàng. |
| UC-62 | Confirm Purchase Order | Supplier | Purchase Order Mgmt | Xác nhận PO (chuyển trạng thái từ PENDING sang DELIVERIED). |
| UC-63 | Reject Purchase Order | Supplier | Purchase Order Mgmt | Từ chối PO đang Pending kèm lý do bắt buộc. |
| UC-64 | Mark Purchase Order as Arrived | Supplier | Purchase Order Mgmt | Đánh dấu hàng đã đến kho (ARRIVED) để hệ thống tạo Import Receipt. |
| UC-65 | View Supplier PO History | Supplier | Purchase Order Mgmt | Xem lịch sử PO đã hoàn thành, bị từ chối hoặc quá hạn. |
| UC-66 | Create Supplier Account from Request | Admin | Account Provisioning | Cấp tài khoản đăng nhập cho Supplier từ yêu cầu hợp lệ của Manager. |
| UC-67 | Monitor Audit Reports | Warehouse Manager | Audit Report | Theo dõi toàn bộ báo cáo kiểm kê và lọc báo cáo chờ duyệt. |
| UC-68 | Approve/Reject Audit Report | Warehouse Manager | Audit Report | Duyệt/từ chối chênh lệch kiểm kê và đồng bộ tồn kho tự động. |

---

### 3. Use Case Specifications

#### 3.1. Authentication & Administration
- **Login / Logout (UC-01, UC-02)**: Xác thực bằng username và mật khẩu mã hóa BCrypt, chỉ cho phép tài khoản `ACTIVE`; đăng xuất hủy session ngay lập tức và chuyển về trang Login.
- **Profile & Password (UC-03, UC-04, UC-40)**: Người dùng xem hồ sơ cá nhân, cập nhật thông tin liên hệ và đổi mật khẩu (yêu cầu xác minh mật khẩu cũ và tuân thủ chính sách mật khẩu).
- **User & Supplier Account Management (UC-05, UC-06, UC-66)**: Admin quản lý danh sách tài khoản, tạo tài khoản Manager/Staff (giữ lại dữ liệu form nếu lỗi validation), cập nhật vai trò/trạng thái; cấp tài khoản Supplier từ danh sách yêu cầu hợp lệ.
- **Role & User Permissions (UC-31, UC-32)**: Phân quyền động 2 tầng cho Manager và Staff (Admin mặc định toàn quyền, Supplier cố định quyền).
- **Admin Dashboard & Access Logs (UC-13, UC-41)**: Hiển thị KPI tài khoản, biểu đồ tạo tài khoản 6 tháng, nhật ký truy cập (`LOGIN`, `LOGOUT`, `LOGIN_BLOCKED`) ở chế độ chỉ đọc có bộ lọc và phân trang.
- **Supplier Profile Management (UC-07, UC-47, UC-48)**: Manager tạo hồ sơ nhà cung cấp (mặc định `INACTIVE` với lý do *"Cần cấp tài khoản supplier"*), kích hoạt/vô hiệu hóa kèm lý do (chặn vô hiệu hóa nếu còn RFQ hoặc PO đang hoạt động).

#### 3.2. Inventory Management
- **Inventory Dashboard & Material Types (UC-08, UC-10)**: Theo dõi tồn kho thời gian thực, quản lý danh mục vật liệu (tạo, sửa, bật/tắt) và thiết lập ngưỡng cảnh báo tồn kho thấp.
- **Inventory Adjustment & Reports (UC-11, UC-14)**: Điều chỉnh số lượng tồn kho thủ công do hư hỏng/hao hụt kèm lý do bắt buộc và ghi nhận lịch sử; xuất báo cáo vận hành theo khoảng thời gian.

#### 3.3. Import Management & Audit
- **Import Request Flow (UC-22, UC-23, UC-24, UC-35)**: Staff tạo yêu cầu nhập kho (`Pending`); Manager xem chi tiết để duyệt tạo RFQ hoặc từ chối kèm lý do.
- **RFQ & Quotation Comparison (UC-36 → UC-39, UC-42 → UC-46)**: Manager chọn nhà cung cấp cho từng vật liệu để tạo RFQ; nhận và so sánh báo giá (highlight giá thấp nhất), chọn nhà cung cấp và tự động sinh Purchase Order (`Pending`).
- **Replacement & Import Receipt (UC-27)**: Hỗ trợ đề xuất/duyệt vật tư thay thế; Staff tạo phiếu nhập kho thực tế, tải ảnh chứng từ lên Cloudinary và tự động cộng tồn kho.
- **Inventory Audit Flow (UC-49, UC-50, UC-67, UC-68)**: Staff nhập số lượng kiểm kê thực tế (`DRAFT`). Nếu khớp 100% sẽ chuyển `COMPLETED`; nếu có chênh lệch phải nhập lý do và chuyển `PENDING REVIEW` để Manager phê duyệt và tự động đồng bộ tồn kho.

#### 3.4. Export Management & Packing
- **Export Request Flow (UC-15 → UC-18)**: Staff tạo yêu cầu xuất kho (kiểm tra số lượng xuất ≤ tồn kho khả dụng), theo dõi danh sách hoặc hủy phiếu đang `Pending`.
- **Packing Checklist & Export Receipt (UC-19, UC-51, UC-52)**: Staff đóng gói theo đơn đã duyệt (chặn đóng gói vượt số lượng duyệt; hỗ trợ xuất thiếu *Partial Export* kèm cảnh báo *Shortage Alert* tới Manager). Khi chuyển trạng thái `PACKED`, Staff in phiếu xuất kho chính thức (`Completed`) và hệ thống tự động trừ tồn kho.

#### 3.5. Supplier Portal
- **Dashboard & Material Catalog (UC-53, UC-54)**: Thống kê RFQ/PO chờ, doanh thu theo tháng; quản lý danh mục vật liệu cung ứng (mã, giá > 0, lead time ≥ 0, hình ảnh).
- **RFQ & Quotation Handling (UC-55 → UC-59)**: Xem RFQ đang `PENDING` (tự động chuyển `OVERDUE` nếu quá hạn), gửi báo giá (`QUOTED`) hoặc từ chối (`REJECTED`) kèm lý do, tra cứu lịch sử báo giá.
- **Purchase Order Fulfillment (UC-60 → UC-65)**: Xác nhận PO (`PENDING` → `DELIVERIED`), từ chối PO kèm lý do, hoặc đánh dấu đã giao đến kho (`ARRIVED`) để hệ thống tự động tạo bản ghi `ImportReceipt`.

---

### 4. Requirement Appendix

#### 4.1. Business Rules

| Nhóm nghiệp vụ | Mã quy tắc | Nội dung quy tắc chính |
| :--- | :--- | :--- |
| **Authentication** | `BR-AUTH-01` → `07` | Bắt buộc đăng nhập với tài khoản `ACTIVE`; mật khẩu mã hóa BCrypt; kiểm soát truy cập theo vai trò (RBAC); xóa session ngay khi đăng xuất. |
| **Admin Dashboard** | `BR-AD-01` → `06` | Chỉ Admin truy cập; dữ liệu chỉ đọc (read-only); hiển thị KPI tài khoản, thống kê truy cập trong ngày, log mới nhất và xu hướng 6 tháng. |
| **User Management** | `BR-UM-01` → `19` | Username & Email duy nhất; Admin/Manager/Staff bắt buộc dùng `@gmail.com`; mật khẩu ≥ 8 ký tự gồm chữ và số; SĐT định dạng Việt Nam; không khóa tài khoản Admin; chỉ tạo thủ công Manager/Staff; giữ dữ liệu form khi lỗi validation. |
| **Permission Mgmt** | `BR-PERM-01` → `09` | Chỉ Admin quản lý phân quyền; kiểm tra quyền trước mọi thao tác; chỉ cấu hình quyền cho Manager và Staff; khởi tạo quyền mặc định theo vai trò khi tạo mới. |
| **Inventory Mgmt** | `BR-INV-01` → `14` | Mã vật liệu duy nhất; chỉ vật liệu `ACTIVE` được dùng trong giao dịch mới; không xóa cứng vật liệu đã có lịch sử; tồn kho không được âm; tự động cảnh báo khi dưới ngưỡng an toàn; mọi biến động đều phải lưu log. |
| **Import Mgmt** | `BR-IMP-01` → `10` | Số lượng nhập > 0; chỉ hủy được khi chưa hoàn thành; tồn kho chỉ tăng sau khi xác nhận Import Receipt; lưu vết toàn bộ lịch sử nhập. |
| **Export Mgmt** | `BR-EXP-01` → `11` | Số lượng xuất > 0 và không vượt quá tồn kho khả dụng; bắt buộc Manager duyệt trước khi xuất; trừ tồn kho sau khi hoàn tất Export Receipt; hỗ trợ đính kèm ảnh chứng từ. |
| **Access Logs** | `BR-ACCESS-01` → `15` | Ghi nhận `LOGIN`, `LOGOUT`, `LOGIN_BLOCKED`; không lưu mật khẩu sai hoặc username không tồn tại; chỉ đọc (read-only); hỗ trợ lọc theo khoảng ngày hợp lệ và phân trang. |
| **Report Mgmt** | `BR-REPORT-01` → `05` | Chỉ Manager có quyền truy cập; tính toán chính xác từ dữ liệu giao dịch thực tế theo khoảng ngày chọn; hỗ trợ xuất file. |
| **General System** | `BR-SYS-01` → `07` | Validate trường bắt buộc; hiển thị thông báo thành công/lỗi rõ ràng; đảm bảo tính toàn vẹn dữ liệu (transaction); menu hiển thị theo quyền. |
| **RFQ & Quotation** | `BR-RFQ-01` → `05`, `BR-MGR-RFQ*` | Không tạo trùng RFQ đang hoạt động cho cùng 1 Import Request; chỉ chọn Supplier `ACTIVE`; mỗi vật liệu phải có ít nhất 1 Supplier; mỗi yêu cầu chỉ chọn 1 báo giá thắng cuộc. |
| **Purchase Order** | `BR-PO-01` → `05` | PO chỉ được tạo từ báo giá đã chọn; mã PO duy nhất; tuân thủ vòng đời trạng thái và lưu lịch sử kiểm toán. |
| **Supplier Mgmt** | `BR-SUP-MGMT-01` → `14` | Tên công ty, email, SĐT nhà cung cấp duy nhất; tạo mới mặc định `INACTIVE`; đổi trạng thái bắt buộc có lý do; không vô hiệu hóa nếu đang có RFQ/PO hoạt động; không xóa cứng. |
| **Audit & Packing** | `BR-AUD*`, `BR-PCK*` | Kiểm kê theo luồng `DRAFT` → `PENDING REVIEW` → `COMPLETED`; chênh lệch phải có lý do và Manager duyệt mới đồng bộ kho. Đóng gói không vượt tồn kho/số lượng duyệt, không trùng vật liệu; thiếu hàng tạo Partial Export và cảnh báo Manager. |
| **Supplier Portal** | `BR-SD*`, `BR-SMC*`, `BR-SRFQ*`, `BR-SQ*`, `BR-SPO*` | Supplier chỉ xem/xử lý dữ liệu thuộc tài khoản của mình; đơn giá > 0, lead time ≥ 0; tự động chuyển `OVERDUE` khi quá hạn; xác nhận PO chuyển `DELIVERIED`; đánh dấu `ARRIVED` tự động tạo `ImportReceipt`. |

#### 4.2. System Messages (Access Logs)

| Message ID | Điều kiện kích hoạt | Thông báo hệ thống | Loại |
| :--- | :--- | :--- | :--- |
| `AL-MSG-01` | Không có bản ghi khớp bộ lọc | No access logs match the selected filters. | Info |
| `AL-MSG-02` | Khoảng ngày không hợp lệ | From date cannot be later than to date. | Error |
| `AL-MSG-03` | Định dạng ngày không hợp lệ | Invalid date format. Please enter a valid date. | Error |
| `AL-MSG-04` | Chọn thẻ Active Users | Showing the latest login record of each active user. | Info |
| `AL-MSG-05` | Chọn thẻ Login | Showing successful login records. | Info |
| `AL-MSG-06` | Chọn thẻ Logout | Showing logout records. | Info |
| `AL-MSG-07` | Chọn thẻ Blocked Login | Showing blocked login attempts. | Info |
| `AL-MSG-08` | Truy cập trái phép Access Logs | You do not have permission to view access logs. | Error |
| `AL-MSG-09` | Lỗi hệ thống / cơ sở dữ liệu | Unable to load access logs. Please try again later. | Error |
| `AL-MSG-10` | Nhật ký chỉ đọc | Access log records are read-only and cannot be modified. | Info |
``` [cite: 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 35, 36, 37, 40, 41, 43, 44, 45, 47, 50, 51, 53, 55, 57, 59, 61, 62, 63, 64, 65, 67, 68, 69, 70, 72, 73, 74, 75, 76, 77, 78, 80, 81, 83, 84, 86, 87, 88, 89, 91, 93, 94, 95, 96, 97, 98, 99, 100, 103, 104, 105, 106, 107, 109, 110, 111, 112, 133, 134, 135, 136, 137, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 154, 155]
