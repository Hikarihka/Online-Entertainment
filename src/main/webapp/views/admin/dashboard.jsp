<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin | Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" rel="stylesheet">
    <style>
        body { background: linear-gradient(180deg, #f8fbff 0%, #f4f6ff 100%); }
        .sidebar { background: #fff; border-radius: 16px; box-shadow: 0 10px 28px rgba(0,0,0,0.08); }
        .card-soft { background: #fff; border: 0; border-radius: 16px; box-shadow: 0 10px 24px rgba(0,0,0,0.08); }
        .sidebar .nav-link { color: #334155; border-radius: 10px; }
        .sidebar .nav-link.active, .sidebar .nav-link:hover { background: #e8f0ff; color: #0d6efd; }
        .table thead th { background: #f1f5ff; color: #334155; border-bottom: 0; }
        .nav-tabs .nav-link { color: #475569; border: 0; border-bottom: 2px solid transparent; }
        .nav-tabs .nav-link.active { color: #0d6efd; border-color: #0d6efd; font-weight: 600; }
        .metric-chip { background: #eef3ff; color: #2646a6; border-radius: 999px; padding: 6px 12px; font-weight: 600; }
    </style>
</head>
<body>
<c:set var="activeTab" value="${empty param.activeTab ? 'favorites' : param.activeTab}" />
<div class="container-fluid py-4">
    <div class="row g-4">
        <aside class="col-12 col-lg-3 col-xl-2">
            <div class="sidebar p-3 h-100">
                <h5 class="fw-bold mb-3">Admin Dashboard</h5>
                <div class="small text-secondary mb-3">${sessionScope.user.fullname} (${sessionScope.user.id})</div>
                <nav class="nav flex-column gap-2">
                    <a class="nav-link active" href="${pageContext.request.contextPath}/admin/dashboard"><i class="fa-solid fa-chart-column me-2"></i>Dashboard</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/admin/user"><i class="fa-solid fa-users me-2"></i>Quản lý user</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/admin/video"><i class="fa-solid fa-video me-2"></i>Quản lý video</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/index"><i class="fa-solid fa-house me-2"></i>Trang chủ</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/logout"><i class="fa-solid fa-right-from-bracket me-2"></i>Đăng xuất</a>
                </nav>
            </div>
        </aside>

        <main class="col-12 col-lg-9 col-xl-10">
            <div class="card-soft p-3 p-lg-4 mb-3">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
                    <div>
                        <h1 class="h3 fw-bold mb-1">Dashboard thống kê video</h1>
                        <p class="text-secondary mb-0">Xem nhanh lượt thích, lượt xem, người thích và danh sách chia sẻ theo video.</p>
                    </div>
                    <form class="d-flex flex-wrap gap-2" method="get" action="${pageContext.request.contextPath}/admin/dashboard">
                        <input type="hidden" name="activeTab" id="activeTabInput" value="${activeTab}">
                        <select class="form-select" name="videoId" onchange="this.form.submit()">
                            <c:forEach var="video" items="${videos}">
                                <option value="${video.id}" ${video.id == selectedVideoId ? 'selected' : ''}>${video.title}</option>
                            </c:forEach>
                        </select>
                        <select class="form-select" name="sortBy" onchange="this.form.submit()">
                            <option value="favorites" ${sortBy == 'favorites' ? 'selected' : ''}>Sắp xếp: lượt thích</option>
                            <option value="views" ${sortBy == 'views' ? 'selected' : ''}>Sắp xếp: lượt xem</option>
                        </select>
                    </form>
                </div>
            </div>

            <div class="card-soft p-3">
                <ul class="nav nav-tabs mb-3">
                    <li class="nav-item"><button class="nav-link ${activeTab == 'favorites' ? 'active' : ''}" data-bs-toggle="tab" data-bs-target="#favorites" type="button">Favorites</button></li>
                    <li class="nav-item"><button class="nav-link ${activeTab == 'favorite-users' ? 'active' : ''}" data-bs-toggle="tab" data-bs-target="#favorite-users" type="button">Favorite Users</button></li>
                    <li class="nav-item"><button class="nav-link ${activeTab == 'shared-friends' ? 'active' : ''}" data-bs-toggle="tab" data-bs-target="#shared-friends" type="button">Shared Friends</button></li>
                </ul>

                <div class="tab-content">
                    <div class="tab-pane fade ${activeTab == 'favorites' ? 'show active' : ''}" id="favorites">
                        <div class="d-flex justify-content-end mb-2">
                            <span class="metric-chip">Đang sắp xếp theo: ${sortBy == 'views' ? 'lượt xem' : 'lượt thích'}</span>
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>Video Title</th>
                                    <th>Favorite Count</th>
                                    <th>Views</th>
                                    <th>Latest Date</th>
                                    <th>Oldest Date</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="row" items="${favoriteStats}">
                                    <tr>
                                        <td class="fw-semibold">${row.video.title}</td>
                                        <td>${row.count}</td>
                                        <td>${row.views}</td>
                                        <td><fmt:formatDate value="${row.latestDate}" pattern="dd/MM/yyyy"/></td>
                                        <td><fmt:formatDate value="${row.oldestDate}" pattern="dd/MM/yyyy"/></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty favoriteStats}">
                                    <tr><td colspan="5" class="text-center text-secondary py-4">Không có dữ liệu.</td></tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="tab-pane fade ${activeTab == 'favorite-users' ? 'show active' : ''}" id="favorite-users">
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>Username</th>
                                    <th>Fullname</th>
                                    <th>Email</th>
                                    <th>Favorite Date</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="row" items="${favoriteUsers}">
                                    <tr>
                                        <td class="fw-semibold">${row.user.id}</td>
                                        <td>${row.user.fullname}</td>
                                        <td>${row.user.email}</td>
                                        <td><fmt:formatDate value="${row.favoriteDate}" pattern="dd/MM/yyyy"/></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty favoriteUsers}">
                                    <tr><td colspan="4" class="text-center text-secondary py-4">Không có dữ liệu.</td></tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="tab-pane fade ${activeTab == 'shared-friends' ? 'show active' : ''}" id="shared-friends">
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>Sender Name</th>
                                    <th>Sender Email</th>
                                    <th>Receiver Email</th>
                                    <th>Sent Date</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="row" items="${sharedFriends}">
                                    <tr>
                                        <td class="fw-semibold">${row.senderName}</td>
                                        <td>${row.senderEmail}</td>
                                        <td>${row.receiverEmail}</td>
                                        <td><fmt:formatDate value="${row.sentDate}" pattern="dd/MM/yyyy"/></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty sharedFriends}">
                                    <tr><td colspan="4" class="text-center text-secondary py-4">Không có dữ liệu.</td></tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    document.querySelectorAll('button[data-bs-toggle="tab"]').forEach(function (button) {
        button.addEventListener('shown.bs.tab', function (event) {
            var target = event.target.getAttribute('data-bs-target');
            if (!target) {
                return;
            }
            var activeTabInput = document.getElementById('activeTabInput');
            if (activeTabInput) {
                activeTabInput.value = target.replace('#', '');
            }
        });
    });
</script>
</body>
</html>