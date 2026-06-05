    <%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin | Quản lý User</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" rel="stylesheet">
    <style>
        body { background: #f5f7fb; }
        .sidebar { background: #fff; border-radius: 16px; box-shadow: 0 10px 28px rgba(0,0,0,0.08); }
        .card-soft { background: #fff; border: 0; border-radius: 16px; box-shadow: 0 10px 24px rgba(0,0,0,0.08); }
        .sidebar .nav-link { color: #334155; border-radius: 10px; }
        .sidebar .nav-link.active, .sidebar .nav-link:hover { background: #e8f0ff; color: #0d6efd; }
    </style>
</head>
<body>
<div class="container-fluid py-4">
    <div class="row g-4">
        <aside class="col-12 col-lg-3 col-xl-2">
            <div class="sidebar p-3 h-100">
                <h5 class="fw-bold mb-3">Admin Dashboard</h5>
                <div class="small text-secondary mb-3">${sessionScope.user.fullname} (${sessionScope.user.id})</div>
                <nav class="nav flex-column gap-2">
                    <a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard"><i class="fa-solid fa-chart-column me-2"></i>Dashboard</a>
                    <a class="nav-link active" href="${pageContext.request.contextPath}/admin/user"><i class="fa-solid fa-users me-2"></i>Quản lý user</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/admin/video"><i class="fa-solid fa-video me-2"></i>Quản lý video</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/index"><i class="fa-solid fa-house me-2"></i>Trang chủ</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/logout"><i class="fa-solid fa-right-from-bracket me-2"></i>Đăng xuất</a>
                </nav>
            </div>
        </aside>

        <main class="col-12 col-lg-9 col-xl-10">
            <div class="card-soft p-3 p-lg-4 mb-3">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <h1 class="h3 fw-bold mb-1">Quản lý user</h1>
                    </div>
                    <form class="d-flex gap-2" method="get" action="${pageContext.request.contextPath}/admin/user">
                        <input class="form-control" type="search" name="search" value="${search}" placeholder="Tìm mã, tên, email">
                        <button class="btn btn-primary" type="submit">Lọc</button>
                    </form>
                </div>
            </div>

            <c:if test="${not empty param.message}">
                <div class="alert alert-success">${param.message}</div>
            </c:if>
            <c:if test="${not empty param.error}">
                <div class="alert alert-danger">${param.error}</div>
            </c:if>

            <div class="row g-3 mb-3">
                <div class="col-md-4"><div class="card-soft p-3"><div class="text-secondary small">Tổng user</div><div class="h3 mb-0">${totalUsers}</div></div></div>
                <div class="col-md-4"><div class="card-soft p-3"><div class="text-secondary small">Admin</div><div class="h3 mb-0">${adminCount}</div></div></div>
                <div class="col-md-4"><div class="card-soft p-3"><div class="text-secondary small">Member</div><div class="h3 mb-0">${memberCount}</div></div></div>
            </div>

            <div class="row g-4">
                <div class="col-12 col-xl-8">
                    <div class="card-soft p-3">
                        <h2 class="h5 fw-bold mb-3">Danh sách user</h2>
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>Mã</th>
                                    <th>Họ tên</th>
                                    <th>Email</th>
                                    <th>Vai trò</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="u" items="${users}">
                                    <tr>
                                        <td class="fw-semibold">${u.id}</td>
                                        <td>${u.fullname}</td>
                                        <td>${u.email}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${u.admin}"><span class="badge text-bg-danger">Admin</span></c:when>
                                                <c:otherwise><span class="badge text-bg-secondary">Member</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end">
                                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/user?edit=${u.id}&search=${search}">Sửa</a>
                                            <form method="post" action="${pageContext.request.contextPath}/admin/user" class="d-inline">
                                                <input type="hidden" name="id" value="${u.id}">
                                                <input type="hidden" name="action" value="toggleAdmin">
                                                <button type="submit" class="btn btn-sm ${u.admin ? 'btn-warning' : 'btn-success'}" ${u.id == sessionScope.user.id && u.admin ? 'disabled' : ''}>${u.admin ? 'Thu hồi' : 'Cấp quyền'}</button>
                                            </form>
                                            <form method="post" action="${pageContext.request.contextPath}/admin/user" class="d-inline" onsubmit="return confirm('Tắt user ${u.id}?');">
                                                <input type="hidden" name="id" value="${u.id}">
                                                <input type="hidden" name="action" value="delete">
                                                <button type="submit" class="btn btn-sm btn-outline-danger" ${u.id == sessionScope.user.id ? 'disabled' : ''}>Tắt</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty users}">
                                    <tr><td colspan="5" class="text-center text-secondary py-4">Không có dữ liệu.</td></tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-12 col-xl-4">
                    <div class="card-soft p-3">
                        <h2 class="h5 fw-bold mb-3">
                            <c:choose>
                                <c:when test="${not empty editingUser}">Cập nhật user</c:when>
                                <c:otherwise>Thêm user</c:otherwise>
                            </c:choose>
                        </h2>

                        <form method="post" action="${pageContext.request.contextPath}/admin/user" class="row g-3">
                            <input type="hidden" name="action" value="save">

                            <div class="col-12">
                                <label class="form-label">Mã user</label>
                                <c:choose>
                                    <c:when test="${not empty editingUser}">
                                        <input class="form-control" name="id" value="${editingUser.id}" readonly>
                                    </c:when>
                                    <c:otherwise>
                                        <input class="form-control" name="id" placeholder="VD: user01">
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="col-12">
                                <label class="form-label">Họ tên</label>
                                <input class="form-control" name="fullname" value="${editingUser.fullname}">
                            </div>

                            <div class="col-12">
                                <label class="form-label">Email</label>
                                <input class="form-control" type="email" name="email" value="${editingUser.email}">
                            </div>

                            <div class="col-12">
                                <label class="form-label">Mật khẩu</label>
                                <input class="form-control" type="password" name="password" placeholder="${not empty editingUser ? 'Để trống nếu không đổi' : 'Nhập mật khẩu'}">
                            </div>

                            <div class="col-12">
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" id="adminSwitch" name="admin" <c:if test="${editingUser.admin}">checked</c:if>>
                                    <label class="form-check-label" for="adminSwitch">Quyền admin</label>
                                </div>
                            </div>

                            <div class="col-12 d-flex gap-2">
                                <button class="btn btn-primary flex-grow-1" type="submit">Lưu</button>
                                <c:if test="${not empty editingUser}">
                                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/user?search=${search}">Hủy</a>
                                </c:if>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
