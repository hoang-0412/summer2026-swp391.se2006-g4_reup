<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Construction Material Management System</title>

        <!-- Bootstrap 5.3.3 CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

        <!-- FontAwesome 6.5.1 CSS -->
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <!-- Custom styles -->
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/homepage.css">
    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <section class="hero">
            <div class="container hero-content px-4 px-lg-5">
                <h1>
                    Smart Construction Material
                    <br>
                    Management Solution
                </h1>
                <p>
                    Efficiently manage materials, suppliers, warehouses and inventory to build better, together.
                </p>
                <!--                <div class="hero-buttons">
                                    <button class="btn btn-explore btn-lg">
                                        <i class="fa-solid fa-table-cells-large"></i>
                                        <span>Dashboard</span>
                                    </button>
                                </div>-->
                <div class="hero-buttons">
                    <a href="${pageContext.request.contextPath}/dashboard"
                       class="btn btn-explore btn-lg">
                        <i class="fa-solid fa-table-cells-large"></i>
                        <span>Dashboard</span>
                    </a>
                </div>
            </div>
        </section>



        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

        <script src="${pageContext.request.contextPath}/js/homepage.js"></script>

    </body>
</html>

