<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>

<%
    User profile = (User) request.getAttribute("profile");
    String error = (String) request.getAttribute("errorMessage");
    String success = (String) request.getAttribute("successMessage");
    String passwordError = (String) request.getAttribute("passwordError");
    String passwordSuccess = (String) request.getAttribute("passwordSuccess");
%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Thông tin cá nhân</title>

        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.4.2/css/all.min.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">

        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/header-footer.css">
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/profile.css">
    </head>

    <body>

        <jsp:include page="../components/header.jsp" />

        <div class="profile-layout">
            <main class="profile-content">

                <div class="page-header mb-4">
                    <h1>Thông tin cá nhân</h1>
                    <p class="text-muted">Quản lý thông tin tài khoản và cấu hình cá nhân của bạn</p>
                </div>

                <div class="row g-4">

                    <div class="col-xl-4 col-lg-4 col-md-12">
                        <div class="profile-card text-center h-100 p-4 shadow-sm">

                            <div class="avatar mx-auto mb-3">${initials}</div>

                            <h2><%= profile.getFullName() %></h2>
                            <span class="role-badge mb-4"><%= profile.getRoleName() %></span>

                            <hr class="my-4 opacity-25">

                            <div class="profile-info text-start">

                                <div class="info-item d-flex justify-content-between py-2 border-bottom border-light">
                                    <label class="fw-medium text-muted">Mã người dùng</label>
                                    <span class="text-dark fw-semibold"><%= profile.getUserId() %></span>
                                </div>

                                <div class="info-item d-flex justify-content-between py-2 border-bottom border-light">
                                    <label class="fw-medium text-muted">Email</label>
                                    <span class="text-dark fw-semibold"><%= profile.getEmail() %></span>
                                </div>

                                <div class="info-item d-flex justify-content-between py-2 border-bottom border-light">
                                    <label class="fw-medium text-muted">Phòng ban</label>
                                    <span class="text-dark fw-semibold"><%= profile.getRoleName() %></span>
                                </div>

                                <div class="info-item d-flex justify-content-between py-2 align-items-center">
                                    <label class="fw-medium text-muted">Trạng thái</label>
                                    <span class="status active-status"><%= profile.getStatus() %></span>
                                </div>

                            </div>
                        </div>
                    </div>

                    <div class="col-xl-8 col-lg-8 col-md-12">
                        <div class="right-section h-100">
                            <div class="info-card h-100 p-4 shadow-sm bg-white">

                                <div class="tabs mb-4 pb-2 border-bottom">
                                    <button type="button" class="tab-btn active fw-bold text-primary" data-tab="personal">
                                        <i class="fa-solid fa-id-card me-2"></i>Thông tin cá nhân
                                    </button>
                                </div>

                                <div class="tab-content active" id="personal">

                                    <div class="profile-details mb-4">

                                        <div class="detail-row d-flex align-items-center py-3 border-bottom">
                                            <label class="text-muted">
                                                <i class="fa-solid fa-user me-2"></i> Họ và tên
                                            </label>
                                            <span class="fw-semibold text-dark"><%= profile.getFullName() %></span>
                                        </div>

                                        <div class="detail-row d-flex align-items-center py-3 border-bottom">
                                            <label class="text-muted">
                                                <i class="fa-solid fa-envelope me-2"></i> Email
                                            </label>
                                            <span class="fw-semibold text-dark"><%= profile.getEmail() %></span>
                                        </div>

                                        <div class="detail-row d-flex align-items-center py-3 border-bottom">
                                            <label class="text-muted">
                                                <i class="fa-solid fa-building me-2"></i> Phòng ban
                                            </label>
                                            <span class="fw-semibold text-dark"><%= profile.getRoleName() %></span>
                                        </div>

                                        <div class="detail-row d-flex align-items-center py-3 border-bottom">
                                            <label class="text-muted">
                                                <i class="fa-solid fa-phone me-2"></i> Số điện thoại
                                            </label>
                                            <span class="fw-semibold text-dark"><%= profile.getPhone() %></span>
                                        </div>

                                        <div class="detail-row d-flex align-items-center py-3">
                                            <label class="text-muted">
                                                <i class="fa-solid fa-location-dot me-2"></i> Địa chỉ
                                            </label>
                                            <span class="fw-semibold text-dark">
                                                <%= profile.getAddress() != null && !profile.getAddress().isEmpty() ? profile.getAddress() : "—" %>
                                            </span>
                                        </div>

                                    </div>

                                    <div class="action-buttons mt-5 d-flex gap-3 justify-content-start">

                                        <button type="button"
                                                id="openModalBtn"
                                                class="open-modal-btn btn btn-primary">
                                            <i class="fa-solid fa-pen-to-square me-2"></i>
                                            Cập nhật thông tin
                                        </button>

                                        <button type="button"
                                                id="openPasswordModalBtn"
                                                class="open-modal-btn btn btn-outline-primary">
                                            <i class="fa-solid fa-key me-2"></i>
                                            Đổi mật khẩu
                                        </button>

                                    </div>

                                </div>

                            </div>
                        </div>
                    </div>

                </div>

            </main>
        </div>

        <!-- PROFILE MODAL -->
        <div class="modal-overlay" id="profileModal">
            <div class="modal-box">

                <button class="modal-close"
                        id="closeModalBtn"
                        type="button"
                        aria-label="Close modal">
                    <i class="fa-solid fa-xmark"></i>
                </button>

                <div class="modal-header-text">
                    <h3>
                        <i class="fa-solid fa-pen-to-square"></i>
                        Cập nhật thông tin
                    </h3>
                    <p>Chỉnh sửa thông tin cá nhân của bạn bên dưới.</p>
                </div>

                <% if (error != null) { %>
                <div class="modal-alert modal-error">
                    <i class="fa-solid fa-circle-exclamation"></i>
                    <%= error %>
                </div>
                <% } %>

                <% if (success != null) { %>
                <div class="modal-alert modal-success">
                    <i class="fa-solid fa-circle-check"></i>
                    <%= success %>
                </div>
                <% } %>

                <form id="profileForm"
                      class="modal-form"
                      method="post"
                      action="${pageContext.request.contextPath}/profile"
                      novalidate>

                    <input type="hidden" name="action" value="updateProfile">

                    <div class="form-group">
                        <label for="inp-fullName">
                            Họ và tên <span class="req">*</span>
                        </label>

                        <input id="inp-fullName"
                               type="text"
                               name="fullName"
                               value="<%= profile.getFullName() %>"
                               placeholder="Nhập họ và tên"
                               maxlength="100">

                        <span class="field-error" id="err-fullName"></span>
                    </div>

                    <div class="form-group">
                        <label for="inp-email">
                            Email <span class="req">*</span>
                        </label>

                        <input id="inp-email"
                               type="email"
                               name="email"
                               value="<%= profile.getEmail() %>"
                               placeholder="Nhập email"
                               data-role-id="<%= profile.getRoleId() %>"
                               title="Admin, Manager và Staff phải dùng Gmail. Supplier có thể dùng email công ty hợp lệ."
                               required>

                        <span class="field-error" id="err-email"></span>
                    </div>

                    <div class="form-group">
                        <label>Phòng ban</label>

                        <input type="text"
                               value="<%= profile.getRoleName() %>"
                               readonly
                               title="Không thể thay đổi phòng ban tại đây">
                    </div>

                    <div class="form-group">
                        <label for="inp-phone">
                            Số điện thoại <span class="req">*</span>
                        </label>

                        <input id="inp-phone"
                               type="text"
                               name="phone"
                               value="<%= profile.getPhone() %>"
                               maxlength="10"
                               >

                        <span class="field-error" id="err-phone"></span>
                    </div>

                    <div class="form-group">
                        <label for="inp-address">Địa chỉ</label>

                        <input id="inp-address"
                               type="text"
                               name="address"
                               value="<%= profile.getAddress() != null ? profile.getAddress() : "" %>"
                               placeholder="Nhập địa chỉ"
                               maxlength="200">

                        <span class="field-error" id="err-address"></span>
                    </div>

                    <div class="modal-actions">
                        <button type="button"
                                class="btn-cancel"
                                id="cancelModalBtn">
                            Hủy
                        </button>

                        <button type="submit"
                                class="btn-save">
                            <i class="fa-solid fa-floppy-disk"></i>
                            Lưu thay đổi
                        </button>
                    </div>

                </form>

            </div>
        </div>

        <!-- PASSWORD MODAL -->
        <div class="modal-overlay" id="passwordModal">
            <div class="modal-box">

                <button class="modal-close"
                        id="closePasswordModalBtn"
                        type="button"
                        aria-label="Close modal">
                    <i class="fa-solid fa-xmark"></i>
                </button>

                <div class="modal-header-text">
                    <h3>
                        <i class="fa-solid fa-key"></i>
                        Đổi mật khẩu
                    </h3>
                    <p>Nhập mật khẩu hiện tại và mật khẩu mới của bạn.</p>
                </div>

                <% if (passwordError != null) { %>
                <div class="modal-alert modal-error">
                    <i class="fa-solid fa-circle-exclamation"></i>
                    <%= passwordError %>
                </div>
                <% } %>

                <% if (passwordSuccess != null) { %>
                <div class="modal-alert modal-success">
                    <i class="fa-solid fa-circle-check"></i>
                    <%= passwordSuccess %>
                </div>
                <% } %>

                <form id="passwordForm"
                      class="modal-form"
                      method="post"
                      action="${pageContext.request.contextPath}/profile"
                      novalidate>

                    <input type="hidden"
                           name="action"
                           value="changePassword">

                    <div class="form-group">
                        <label for="currentPassword">
                            Mật khẩu hiện tại <span class="req">*</span>
                        </label>

                        <div class="password-wrapper">
                            <input type="password"
                                   id="currentPassword"
                                   name="currentPassword"
                                   class="field-input has-eye">

                            <button type="button"
                                    class="toggle-password"
                                    aria-label="Show or hide password">
                                <svg class="eyeIcon" viewBox="0 0 24 24">
                                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                <circle cx="12" cy="12" r="3"></circle>
                                </svg>
                            </button>
                        </div>

                        <span class="field-error" id="err-currentPassword"></span>
                    </div>

                    <div class="form-group">
                        <label for="newPassword">
                            Mật khẩu mới <span class="req">*</span>
                        </label>

                        <div class="password-wrapper">
                            <input type="password"
                                   id="newPassword"
                                   name="newPassword"
                                   class="field-input has-eye"
                                   >

                            <button type="button"
                                    class="toggle-password"
                                    aria-label="Show or hide password">
                                <svg class="eyeIcon" viewBox="0 0 24 24">
                                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                <circle cx="12" cy="12" r="3"></circle>
                                </svg>
                            </button>
                        </div>

                        <span class="field-error" id="err-newPassword"></span>
                    </div>

                    <div class="form-group">
                        <label for="confirmPassword">
                            Xác nhận mật khẩu <span class="req">*</span>
                        </label>

                        <div class="password-wrapper">
                            <input type="password"
                                   id="confirmPassword"
                                   name="confirmPassword"
                                   class="field-input has-eye"
                                   minlength="8"
                                   required>

                            <button type="button"
                                    class="toggle-password"
                                    aria-label="Show or hide password">
                                <svg class="eyeIcon" viewBox="0 0 24 24">
                                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                <circle cx="12" cy="12" r="3"></circle>
                                </svg>
                            </button>
                        </div>

                        <span class="field-error" id="err-confirmPassword"></span>
                    </div>

                    <div class="modal-actions">
                        <button type="button"
                                class="btn-cancel"
                                id="cancelPasswordModalBtn">
                            Hủy
                        </button>

                        <button type="submit"
                                class="btn-save">
                            <i class="fa-solid fa-floppy-disk"></i>
                            Lưu thay đổi
                        </button>
                    </div>

                </form>

            </div>
        </div>

        <script>
            var HAS_SERVER_ERROR = <%= (error != null) ? "true" : "false" %>;
            var HAS_SERVER_SUCCESS = <%= (success != null) ? "true" : "false" %>;
            var HAS_PASSWORD_ERROR = <%= (passwordError != null) ? "true" : "false" %>;
            var HAS_PASSWORD_SUCCESS = <%= (passwordSuccess != null) ? "true" : "false" %>;
        </script>

        <jsp:include page="../components/footer.jsp" />

        <script src="${pageContext.request.contextPath}/js/profile.js?"></script>
    </body>
</html>