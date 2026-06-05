<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<style>
    .favorite-card { transition: transform 0.25s ease, box-shadow 0.25s ease; }
    .favorite-card:hover { transform: translateY(-4px); box-shadow: 0 12px 24px rgba(0,0,0,0.08) !important; }
</style>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4">
    <div>
        <h2 class="fw-bold mb-1"><i class="fa-solid fa-heart text-danger me-2"></i>My Favorites</h2>
        <p class="text-secondary mb-0">Danh sách video bạn đã like sau khi đăng nhập.</p>
    </div>
    <a href="${pageContext.request.contextPath}/index" class="btn btn-outline-dark rounded-pill px-4 mt-3 mt-md-0">
        <i class="fa-solid fa-arrow-left me-2"></i>Quay lại trang chủ
    </a>
</div>

<c:if test="${empty favorites}">
    <div class="alert alert-light border rounded-4 shadow-sm p-4">
        <div class="d-flex align-items-center gap-3">
            <div class="fs-3 text-danger"><i class="fa-regular fa-heart"></i></div>
            <div>
                <div class="fw-semibold">Chưa có video yêu thích nào.</div>
                <div class="text-secondary">Hãy quay lại trang chủ và bấm Like để lưu video vào đây.</div>
            </div>
        </div>
    </div>
</c:if>

<div class="row g-3">
    <c:forEach var="favorite" items="${favorites}">
        <c:set var="video" value="${favorite.video}" />
        <div class="col-12 col-md-6 col-lg-4">
            <div class="card h-100 border-0 shadow-sm rounded-4 overflow-hidden favorite-card">
                <a href="${pageContext.request.contextPath}/detail?id=${video.id}">
                    <img src="${video.poster}" class="card-img-top" alt="Poster">
                </a>
                <div class="card-body bg-white">
                    <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                        <a href="${pageContext.request.contextPath}/detail?id=${video.id}" class="text-decoration-none text-dark">
                            <h6 class="card-title fw-bold mb-0">${video.title}</h6>
                        </a>
                        <span class="badge text-bg-danger rounded-pill">Liked</span>
                    </div>
                    <p class="card-text text-muted small mb-0">
                        <i class="fa-regular fa-eye"></i> ${video.views} lượt xem
                    </p>
                </div>
                <div class="card-footer bg-white border-0 d-flex justify-content-between align-items-center pb-3">
                    <form action="${pageContext.request.contextPath}/favorites" method="post" class="d-inline">
                        <input type="hidden" name="videoId" value="${video.id}">
                        <input type="hidden" name="returnUrl" value="/favorites">
                        <button class="btn btn-outline-danger btn-sm rounded-pill px-3" type="submit">
                            <i class="fa-solid fa-heart-crack me-1"></i>Bỏ thích
                        </button>
                    </form>
                    <a class="btn btn-outline-primary btn-sm rounded-pill px-3" href="${pageContext.request.contextPath}/detail?id=${video.id}#share-box">
                        <i class="fa-solid fa-share-nodes me-1"></i>Share
                    </a>
                </div>
            </div>
        </div>
    </c:forEach>
</div>