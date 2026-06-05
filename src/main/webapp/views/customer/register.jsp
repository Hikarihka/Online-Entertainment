<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="row justify-content-center mb-3">
    <div class="col-md-6 col-lg-5">
        <div class="card shadow border-0 rounded-4 p-4 mt-4">
            <div class="card-body">
                <div class="text-center mb-4">
                    <h3 class="fw-bold">Create Account</h3>
                    <p class="text-muted mb-0">Đăng ký tài khoản mới để sử dụng hệ thống</p>
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger rounded-3 small">
                        <i class="fa-solid fa-circle-exclamation me-1"></i> ${error}
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/register" method="post" class="row g-3">
                    <div class="col-12">
                        <label class="form-label fw-medium">Tên tài khoản</label>
                        <input type="text" name="username" class="form-control form-control-lg rounded-3" required placeholder="VD: johndoe, không dấu, không khoảng trắng" pattern="^[a-zA-Z0-9]+$" title="Tên tài khoản chỉ được chứa chữ cái và số, không dấu, không khoảng trắng">
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-medium">Họ tên</label>
                        <input type="text" name="fullname" class="form-control form-control-lg rounded-3" required placeholder="VD: John Doe">
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-medium">Email</label>
                        <input type="email" name="email" class="form-control form-control-lg rounded-3" required placeholder="VD: johndoe@example.com">
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-medium">Mật khẩu</label>
                        <input type="password" name="password" class="form-control form-control-lg rounded-3" required placeholder="VD: ********">
                    </div>
                    <div class="col-12 d-grid mt-2">
                        <button type="submit" class="btn btn-primary btn-lg rounded-3 fw-bold">Đăng ký</button>
                    </div>
                </form>

                <div class="text-center mt-3">
                    <a href="${pageContext.request.contextPath}/login" class="text-decoration-none">Đã có tài khoản? Đăng nhập</a>
                </div>
            </div>
        </div>
    </div>
</div>
