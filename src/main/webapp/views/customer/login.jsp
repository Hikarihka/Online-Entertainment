<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

        <div class="row justify-content-center mb-3">
            <div class="col-md-5">
                <div class="card shadow border-0 rounded-4 p-4 mt-5">
                    <div class="card-body">
                        <div class="text-center mb-4">
                            <h3 class="fw-bold">Welcome Back! 👋</h3>
                            <p class="text-muted">Đăng nhập để xem các video yêu thích</p>
                        </div>

                        <!-- THÊM Alert thông báo Lỗi -->
                        <c:if test="${not empty param.error}">
                            <div class="alert alert-danger rounded-3 small">
                                <i class="fa-solid fa-circle-exclamation me-1"></i> ${param.error}
                            </div>
                        </c:if>
                        <!-- Lỗi do Servlet gửi (ví dụ sai pass) -->
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger rounded-3 small">
                                <i class="fa-solid fa-circle-exclamation me-1"></i> ${error}
                            </div>
                        </c:if>

                        <form action="${pageContext.request.contextPath}/login" method="POST">
                            <div class="mb-3">
                                <label class="form-label fw-medium">Tên đăng nhập</label>
                                <input type="text" name="username" class="form-control form-control-lg rounded-3"
                                    value="${rememberedUsername}"
                                    required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label fw-medium">Mật khẩu</label>
                                <input type="password" name="password" class="form-control form-control-lg rounded-3"
                                    required>
                            </div>
                            <div class="mb-3 form-check">
                                <input type="checkbox" class="form-check-input" id="rememberMe" name="rememberMe" value="true"
                                    <c:if test="${rememberChecked}">checked</c:if>>
                                <label class="form-check-label" for="rememberMe">Remember me?</label>
                            </div>
                            <div class="d-grid mt-4">
                                <button type="submit" class="btn btn-primary btn-lg rounded-3 fw-bold">Login</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>