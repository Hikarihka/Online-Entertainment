<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>FPT Polytechnic</title>

  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
  <style>
    html, body {
      height: 100%;
    }
    body { 
        font-family: 'Inter', sans-serif; 
      min-height: 100vh;
      display: flex;
      flex-direction: column;
    }
    .page-content {
      flex: 1;
    }
    /* Thêm hiệu ứng kính (Glassmorphism) nhẹ cho Navbar */
    .navbar {
        background: rgba(255, 255, 255, 0.9) !important;
        backdrop-filter: blur(10px);
    }
  </style>
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-light shadow-sm sticky-top">
  <div class="container">
    <a class="navbar-brand fw-bold text-danger" href="${pageContext.request.contextPath}/index">
      🎬 ONLINE ENTERTAINMENT
    </a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="navbarNav">
      <ul class="navbar-nav ms-auto fw-medium">
        <!-- Thêm class text-dark -->
        <li class="nav-item"><a class="nav-link text-dark" href="${pageContext.request.contextPath}/favorites">My Favorites</a></li>

        <!-- Thêm class text-dark cho link Admin -->
        <c:if test="${not empty sessionScope.user && sessionScope.user.admin}">
          <li class="nav-item">
            <a class="nav-link text-dark" href="${pageContext.request.contextPath}/admin/user">Admin Dashboard</a>
          </li>
        </c:if>

        <!-- Thay text-primary thành text-dark -->
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle text-dark" href="#" id="accountMenu" role="button" data-bs-toggle="dropdown">
            <c:choose>
              <c:when test="${not empty sessionScope.user}">${sessionScope.user.fullname} (${sessionScope.user.id})</c:when>
              <c:otherwise>Guest</c:otherwise>
            </c:choose>
          </a>
          <ul class="dropdown-menu">
            <c:if test="${empty sessionScope.user}">
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/login">Login</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/register">Registration</a></li>
            </c:if>
            <c:if test="${not empty sessionScope.user}">
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/account?page=profile">Edit Profile</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/account?page=password">Change Password</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/account?page=password">Forgot Password</a></li>
              <li><hr class="dropdown-divider"></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/logout">Logoff (${sessionScope.user.id})</a></li>
            </c:if>
          </ul>
        </li> 
      </ul>
    </div>
  </div>
</nav>

<!-- Thân trang thay đổi bằng jsp:include -->
<div class="container mt-4 page-content">
 
  <c:if test="${not empty param.error}">
    <div class="alert alert-danger alert-dismissible fade show shadow-sm rounded-4" role="alert">
      <i class="fa-solid fa-triangle-exclamation me-2"></i> <strong>Lỗi:</strong> ${param.error}
      <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>
  </c:if>

  <c:if test="${not empty param.message}">
    <div class="alert alert-success alert-dismissible fade show shadow-sm rounded-4" role="alert">
      <i class="fa-solid fa-circle-check me-2"></i> <strong>Thành công:</strong> ${param.message}
      <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>
  </c:if>

  <jsp:include page="${view}" />
</div>
<footer class="bg-dark text-white p-2 mt-2">
  <div class="container text-center"><i class="fa-regular fa-copyright me-2"></i>PS46876 - Trần Hửu Hào</div>
</footer>
</body>
</html>