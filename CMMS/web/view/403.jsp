<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Không có quyền truy cập - CMMS</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/403.css">
    </head>
    <body>
        <main class="error-card" role="main">
            <div class="icon-wrap" aria-hidden="true">
                <i class="fa-solid fa-lock"></i>
            </div>

            <div class="error-code">403</div>
            <h1 class="error-title">Bạn không có quyền truy cập</h1>
            <p class="error-message">
                Tài khoản của bạn không được cấp quyền để truy cập trang này.
                Vui lòng quay về trang chủ hoặc sử dụng tài khoản có quyền phù hợp.
            </p>

            <a class="home-btn" href="${pageContext.request.contextPath}/homepage">
                <i class="fa-solid fa-house"></i>
                Trở về trang chủ
            </a>

            <div class="brand">CMMS · Construction Material Management System</div>
        </main>
    </body>
</html>