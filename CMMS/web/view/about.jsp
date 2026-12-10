<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>About Us - CMMS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/about.css">
</head>
<body class="bg-light">

    <jsp:include page="../components/header.jsp" />

    <main class="cmms-about-container">
        
        <div class="about-banner text-white py-5" style="background: linear-gradient(rgba(0, 21, 51, 0.9), rgba(0, 21, 51, 0.9)), url('https://images.unsplash.com/photo-1541888946425-d81bb19240f5?q=80&w=1920') no-repeat center center/cover;">
            <div class="container text-center py-5">
                <h1 class="fw-bold text-uppercase mb-2" style="letter-spacing: 1px; font-family: 'Plus Jakarta Sans', sans-serif;">ABOUT OUR PROJECT</h1>
                <p class="lead text-white-50">CMMS — Construction Material Management Solution</p>
            </div>
        </div>

        <div class="container py-5">
            <div class="row g-4 justify-content-center">
                
                <div class="col-lg-10">
                    <div class="info-card bg-white p-4 mb-4 shadow-sm rounded border">
                        <h2 class="section-title fw-bold mb-3" style="color: #001f4d;">
                            <i class="fa-solid fa-bullseye text-warning me-2"></i> Mục Đích Dự Án
                        </h2>
                        <p class="text-secondary" style="line-height: 1.7; font-size: 14.5px;">
                            Trong ngành xây dựng, việc quản lý thất thoát vật tư, kiểm soát tiến độ cung ứng cũng như quản trị tồn kho tại các kho bãi luôn là bài toán đau đầu của các nhà quản lý. Hệ thống <strong>CMMS (Construction Material Management System)</strong> được nghiên cứu và phát triển nhằm số hóa toàn bộ quy trình quản lý chuỗi cung ứng vật tư thiết bị.
                        </p>
                        <p class="text-secondary" style="line-height: 1.7; font-size: 14.5px; margin-bottom: 0;">
                            Mục tiêu cốt lõi của hệ thống là cung cấp một nền tảng quản trị thời gian thực (Real-time), giúp kết nối chặt chẽ giữa Ban quản lý dự án, Nhà cung cấp và Thủ kho. Từ đó tối ưu hóa chi phí thu mua, hạn chế tối đa lãng phí và đảm bảo tính minh bạch trong suốt quá trình thi công công trình.
                        </p>
                    </div>
                </div>

                <div class="col-lg-10">
                    <div class="info-card bg-white p-4 mb-4 shadow-sm rounded border">
                        <h2 class="section-title fw-bold mb-4" style="color: #001f4d;">
                            <i class="fa-solid fa-star text-warning me-2"></i> Tính Năng Cốt Lõi
                        </h2>
                        <div class="row g-4">
                            <div class="col-md-6">
                                <h5 class="fw-bold" style="color: #001f4d;"><i class="fa-solid fa-boxes-stacked text-primary me-2"></i> Quản Lý Vật Tư</h5>
                                <p class="text-muted small ps-4">Phân loại, định mức kỹ thuật và theo dõi chi tiết dòng đời của từng loại nguyên vật liệu.</p>
                            </div>
                            <div class="col-md-6">
                                <h5 class="fw-bold" style="color: #001f4d;"><i class="fa-solid fa-warehouse text-primary me-2"></i> Kiểm Soát Kho Bãi</h5>
                                <p class="text-muted small ps-4">Giám sát phiếu nhập kho, xuất kho và luân chuyển vật tư giữa các công trường theo thời gian thực.</p>
                            </div>
                            <div class="col-md-6">
                                <h5 class="fw-bold" style="color: #001f4d;"><i class="fa-solid fa-truck-field text-primary me-2"></i> Đối Tác & Nhà Cung Cấp</h5>
                                <p class="text-muted small ps-4">Đánh giá năng lực nhà cung ứng, quản lý lịch sử đơn hàng và công nợ vật tư chặt chẽ.</p>
                            </div>
                            <div class="col-md-6">
                                <h5 class="fw-bold" style="color: #001f4d;"><i class="fa-solid fa-chart-line text-primary me-2"></i> Báo Cáo Thống Kê</h5>
                                <p class="text-muted small ps-4">Hệ thống biểu đồ trực quan dự báo tiêu hao và cảnh báo khi lượng vật tư chạm ngưỡng tối thiểu.</p>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-lg-10">
                    <div class="info-card bg-white p-4 shadow-sm rounded border">
                        <h2 class="section-title fw-bold text-center mb-2" style="color: #001f4d;">
                            <i class="fa-solid fa-users text-warning me-2"></i> Đội Ngũ Phát Triển
                        </h2>
                        <p class="text-center small mb-4" style="color: #64748b;">
                            Hệ thống được nghiên cứu, thiết kế và phát triển bởi các thành viên <strong>Project Team 4 (Lớp SE2006)</strong>:
                        </p>
                        
                        <div class="row g-3 justify-content-center text-center">
                            <div class="col-md-4 col-sm-6">
                                <div class="p-3 border rounded bg-light">
                                    <h5 class="fw-bold mb-0" style="color: #001f4d; font-size: 15px;">Nguyễn Hoài Nam</h5>
                                </div>
                            </div>
                            <div class="col-md-4 col-sm-6">
                                <div class="p-3 border rounded bg-light">
                                    <h5 class="fw-bold mb-0" style="color: #001f4d; font-size: 15px;">Bùi Mạnh Thắng</h5>
                                </div>
                            </div>
                            <div class="col-md-4 col-sm-6">
                                <div class="p-3 border rounded bg-light">
                                    <h5 class="fw-bold mb-0" style="color: #001f4d; font-size: 15px;">Trịnh Huy Hoàng</h5>
                                </div>
                            </div>
                            <div class="col-md-4 col-sm-6">
                                <div class="p-3 border rounded bg-light">
                                    <h5 class="fw-bold mb-0" style="color: #001f4d; font-size: 15px;">Ngô Xuân Trường</h5>
                                </div>
                            </div>
                            <div class="col-md-4 col-sm-6">
                                <div class="p-3 border rounded bg-light">
                                    <h5 class="fw-bold mb-0" style="color: #001f4d; font-size: 15px;">Trần Thị Hoài Linh</h5>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-10 text-center mt-4">
                    <a href="${pageContext.request.contextPath}/homepage" class="btn btn-outline-dark px-4 py-2 shadow-sm fw-medium">
                        <i class="fa-solid fa-arrow-left me-2"></i> Quay Lại Trang Chủ
                    </a>
                </div>

            </div>
        </div>
    </main>

    <jsp:include page="../components/footer.jsp" />

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>