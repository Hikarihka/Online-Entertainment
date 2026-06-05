<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- Thêm CSS hover cho thẻ video -->
<style>
    .video-card { transition: transform 0.3s ease, box-shadow 0.3s ease; }
    .video-card:hover { transform: translateY(-3px); box-shadow: 0 10px 15px rgba(0,0,0,0.1) !important; cursor: pointer; }
</style>

<div class="row">

    <!-- Cột bên trái: Video chính -->
    <div class="col-md-8">
        <div class="card mb-4 border-0 rounded-4 shadow overflow-hidden">
            <div class="card-body p-0">
                <div class="ratio ratio-16x9">
                    <iframe src="https://www.youtube.com/embed/${video.id}" title="YouTube video player" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>
                </div>
            </div>
            
            <div class="card-body bg-white pb-0">
                <p class="card-text mt-3 text-secondary">Link: ${video.id}</p>
                <h4 class="card-title fw-bold mb-2">${video.title}</h4>
                
                <p class="text-muted small fw-medium mb-3">
                    <i class="fa-solid fa-eye text-secondary me-1"></i> ${video.views} lượt <xem></xem>
                </p>
                
                <p class="card-text mt-3 text-secondary">${video.description}</p>
            </div>
            
            <div class="card-footer bg-white border-0 text-end pb-3 pt-0">
                <form action="${pageContext.request.contextPath}/favorites" method="post" class="d-inline">
                    <input type="hidden" name="videoId" value="${video.id}">
                    <input type="hidden" name="returnUrl" value="/detail?id=${video.id}">
                    <button class="btn ${likedMap[video.id] ? 'btn-danger' : 'btn-outline-danger'} rounded-pill px-4 shadow-sm" type="submit">
                        <i class="fa-solid fa-heart"></i> <c:choose><c:when test="${likedMap[video.id]}">Unlike</c:when><c:otherwise>Like</c:otherwise></c:choose>
                    </button>
                </form>
                <c:choose>
                    <c:when test="${empty currentUser}">
                        <a class="btn btn-info text-white rounded-pill px-4 shadow-sm ms-2" href="${pageContext.request.contextPath}/login">
                            <i class="fa-solid fa-share-nodes"></i> Share
                        </a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-info text-white rounded-pill px-4 shadow-sm ms-2" href="#share-box">
                            <i class="fa-solid fa-share-nodes"></i> Share
                        </a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div id="share-box" class="card mt-3 border-0 rounded-4 shadow-sm">
            <div class="card-body bg-white">
                <h5 class="fw-bold mb-2"><i class="fa-solid fa-paper-plane text-primary me-2"></i>Chia sẻ video</h5>
                <p class="text-secondary small mb-3">Nhập email người nhận, hệ thống sẽ lưu lịch sử chia sẻ cho tài khoản đang đăng nhập.</p>
                <c:choose>
                    <c:when test="${empty currentUser}">
                        <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Đăng nhập để chia sẻ</a>
                    </c:when>
                    <c:otherwise>
                        <form action="${pageContext.request.contextPath}/share/send" method="post" class="row g-2">
                            <input type="hidden" name="videoId" value="${video.id}">
                            <input type="hidden" name="returnUrl" value="/detail?id=${video.id}">
                            <div class="col-12 col-md-9">
                                <input type="email" class="form-control" name="emails" placeholder="example@gmail.com, friend@gmail.com">
                            </div>
                            <div class="col-12 col-md-3 d-grid">
                                <button type="submit" class="btn btn-primary">
                                    <i class="fa-solid fa-paper-plane me-2"></i>Gửi
                                </button>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- Cột bên phải: Danh sách video khác -->
    <div class="col-md-4">
        <h5 class="fw-bold text-dark mb-3">
            <i class="fa-solid fa-fire text-danger"></i> Đề xuất cho bạn
        </h5>
        <div class="d-flex flex-column gap-3">
            <c:forEach var="v" items="${videos}">
                <c:if test="${v.id != video.id}">
                    <!-- Card video -->
                    <div class="card shadow-sm border-0 rounded-4 overflow-hidden video-card">
                        <div class="row g-0">
                            <!-- Poster -->
                            <div class="col-5">
                                <a href="${pageContext.request.contextPath}/detail?id=${v.id}">
                                    <img src="${v.poster}" class="img-fluid h-100 object-fit-cover" alt="Poster">
                                </a>
                            </div>
                            <!-- Title -->
                            <div class="col-7">
                                <div class="card-body p-3 bg-white h-100 d-flex align-items-center">
                                    <a href="${pageContext.request.contextPath}/detail?id=${v.id}" class="text-decoration-none">
                                        <h6 class="card-title text-dark fw-bold mb-0">${v.title}</h6>
                                    </a>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:if>
            </c:forEach>
        </div>
    </div>
</div>
