<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin | Quản lý Video</title>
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
                    <a class="nav-link" href="${pageContext.request.contextPath}/admin/user"><i class="fa-solid fa-users me-2"></i>Quản lý user</a>
                    <a class="nav-link active" href="${pageContext.request.contextPath}/admin/video"><i class="fa-solid fa-video me-2"></i>Quản lý video</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/index"><i class="fa-solid fa-house me-2"></i>Trang chủ</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/logout"><i class="fa-solid fa-right-from-bracket me-2"></i>Đăng xuất</a>
                </nav>
            </div>
        </aside>

        <main class="col-12 col-lg-9 col-xl-10">
            <div class="card-soft p-3 p-lg-4 mb-3">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <h1 class="h3 fw-bold mb-1">Quản lý video</h1>
                        <p class="text-secondary mb-0">Trang riêng cho video. Poster lưu theo công thức Youtube thumbnail.</p>
                    </div>
                    <form class="d-flex gap-2" method="get" action="${pageContext.request.contextPath}/admin/video">
                        <input class="form-control" type="search" name="videoSearch" value="${videoSearch}" placeholder="Tìm id, tiêu đề">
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
                <div class="col-md-4"><div class="card-soft p-3"><div class="text-secondary small">Tổng video</div><div class="h3 mb-0">${totalVideos}</div></div></div>
                <div class="col-md-4"><div class="card-soft p-3"><div class="text-secondary small">Video active</div><div class="h3 mb-0">${activeVideoCount}</div></div></div>
                <div class="col-md-4"><div class="card-soft p-3"><div class="text-secondary small">Video inactive</div><div class="h3 mb-0">${inactiveVideoCount}</div></div></div>
            </div>

            <div class="row g-4">
                <div class="col-12 col-xl-8">
                    <div class="card-soft p-3">
                        <h2 class="h5 fw-bold mb-3">Danh sách video</h2>
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>Poster</th>
                                    <th>ID</th>
                                    <th>Tiêu đề</th>
                                    <th>Lượt xem</th>
                                    <th>Trạng thái</th>
                                    <th class="text-end">Thao tác</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="v" items="${videos}">
                                    <tr>
                                        <td><img src="${v.poster}" alt="thumb" style="width: 110px; height: 62px; object-fit: cover; border-radius: 8px;"></td>
                                        <td class="fw-semibold">${v.id}</td>
                                        <td>
                                            <div class="fw-semibold">${v.title}</div>
                                            <small class="text-secondary">${v.poster}</small>
                                        </td>
                                        <td>${v.views}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${v.active}"><span class="badge text-bg-success">Active</span></c:when>
                                                <c:otherwise><span class="badge text-bg-secondary">Inactive</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end">
                                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/video?videoEdit=${v.id}&videoSearch=${videoSearch}">Sửa</a>
                                            <form method="post" action="${pageContext.request.contextPath}/admin/video" class="d-inline" onsubmit="return confirm('${v.active ? 'Tắt' : 'Bật'} video ${v.id}?');">
                                                <input type="hidden" name="videoId" value="${v.id}">
                                                <input type="hidden" name="action" value="deleteVideo">
                                                <button class="btn btn-sm ${v.active ? 'btn-outline-danger' : 'btn-outline-success'}" type="submit">${v.active ? 'Tắt' : 'Bật'}</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty videos}">
                                    <tr><td colspan="6" class="text-center text-secondary py-4">Không có dữ liệu.</td></tr>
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
                                <c:when test="${not empty editingVideo}">Cập nhật video</c:when>
                                <c:otherwise>Thêm video</c:otherwise>
                            </c:choose>
                        </h2>
                        <p class="text-secondary small">Poster lưu tự động: https://i.ytimg.com/vi/[idvideo]/maxresdefault.jpg</p>

                        <form method="post" action="${pageContext.request.contextPath}/admin/video" class="row g-3">
                            <input type="hidden" name="action" value="saveVideo">

                            <div class="col-12">
                                <label class="form-label">Youtube ID</label>
                                <c:choose>
                                    <c:when test="${not empty editingVideo}">
                                        <input class="form-control" name="videoId" value="${editingVideo.id}" readonly>
                                    </c:when>
                                    <c:otherwise>
                                        <input class="form-control" name="videoId" placeholder="VD: dQw4w9WgXcQ hoặc link Youtube">
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="col-12">
                                <label class="form-label">Tiêu đề</label>
                                <input class="form-control" name="videoTitle" value="${editingVideo.title}">
                            </div>

                            <div class="col-12">
                                <label class="form-label">Mô tả</label>
                                <textarea class="form-control" rows="4" name="videoDescription">${editingVideo.description}</textarea>
                            </div>

                            <div class="col-12">
                                <label class="form-label">Lượt xem</label>
                                <input class="form-control" type="number" min="0" name="videoViews" value="${empty editingVideo ? 0 : editingVideo.views}">
                            </div>

                            <div class="col-12">
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" id="videoActiveSwitch" name="videoActive" <c:if test="${empty editingVideo || editingVideo.active}">checked</c:if>>
                                    <label class="form-check-label" for="videoActiveSwitch">Video active</label>
                                </div>
                            </div>

                            <div class="col-12 d-flex gap-2">
                                <button class="btn btn-primary flex-grow-1" type="submit">Lưu</button>
                                <c:if test="${not empty editingVideo}">
                                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/video?videoSearch=${videoSearch}">Hủy</a>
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