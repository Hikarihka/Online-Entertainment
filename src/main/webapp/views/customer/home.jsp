<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- Thêm CSS nhỏ ở đầu file -->
<style>
    .video-card { transition: transform 0.3s ease, box-shadow 0.3s ease; }
    .video-card:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1) !important; }
</style>

<div class="row justify-content-center mb-4">
    <div class="col-lg-6 col-md-8">
        <form action="${pageContext.request.contextPath}/index" method="get" class="d-flex gap-2">
            <input type="text"
                   name="keyword"
                   class="form-control"
                   placeholder="Tìm video theo tiêu đề..."
                   value="${keyword}">
            <button class="btn btn-dark" type="submit">Tìm</button>
        </form>
    </div>
</div>

<div class="row">
    <c:forEach var="video" items="${videos}">
        <div class="col-md-4 mb-3">
            <div class="card h-100 shadow-sm border-0 rounded-4 overflow-hidden video-card">
                <a href="${pageContext.request.contextPath}/detail?id=${video.id}">
                    <img src="${video.poster}" class="card-img-top" alt="Poster">
                </a>
                <div class="card-body bg-white">
                    <a href="${pageContext.request.contextPath}/detail?id=${video.id}" class="text-decoration-none text-dark">
                        <h6 class="card-title fw-bold mb-1">${video.title}</h6>
                    </a>
                    <p class="card-text text-muted small mb-0">
                        <i class="fa-regular fa-eye"></i> ${video.views} lượt xem
                    </p>
                </div>
                <div class="card-footer bg-white border-0 text-end pb-3">
                    <form action="${pageContext.request.contextPath}/favorites" method="post" class="d-inline">
                        <input type="hidden" name="videoId" value="${video.id}">
                        <input type="hidden" name="returnUrl" value="/index?keyword=${keyword}">
                        <button class="btn ${likedMap[video.id] ? 'btn-danger' : 'btn-outline-danger'} btn-sm rounded-pill px-3" type="submit">
                            <i class="fa-solid fa-heart"></i> <c:choose><c:when test="${likedMap[video.id]}">Unlike</c:when><c:otherwise>Like</c:otherwise></c:choose>
                        </button>
                    </form>
                    <c:choose>
                        <c:when test="${empty currentUser}">
                            <a class="btn btn-outline-primary btn-sm rounded-pill px-3" href="${pageContext.request.contextPath}/login">
                                <i class="fa-solid fa-share-nodes"></i> Share
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a class="btn btn-outline-primary btn-sm rounded-pill px-3" href="${pageContext.request.contextPath}/detail?id=${video.id}#share-box">
                                <i class="fa-solid fa-share-nodes"></i> Share
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </c:forEach>
</div>

<!-- Phân trang  -->
<nav aria-label="Page navigation" class="mt-2 mb-2 d-flex justify-content-center">
    <ul class="pagination shadow-sm rounded-pill overflow-hidden">
        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
            <a class="page-link text-dark fw-bold px-3 border-0" href="${pageContext.request.contextPath}/index?page=1&keyword=${keyword}">&laquo; First</a>
        </li>
        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
            <a class="page-link text-dark fw-bold px-3 border-0" href="${pageContext.request.contextPath}/index?page=${currentPage - 1}&keyword=${keyword}">&lsaquo; Prev</a>
        </li>

        <c:forEach var="i" begin="1" end="${totalPages}">
            <li class="page-item ${i == currentPage ? 'active' : ''}">
                <a class="page-link ${i == currentPage ? 'bg-dark border-dark text-white' : 'text-dark'} fw-bold px-3 border-0" href="${pageContext.request.contextPath}/index?page=${i}&keyword=${keyword}">${i}</a>
            </li>
        </c:forEach>

        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
            <a class="page-link text-dark fw-bold px-3 border-0" href="${pageContext.request.contextPath}/index?page=${currentPage + 1}&keyword=${keyword}">Next &rsaquo;</a>
        </li>
        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
            <a class="page-link text-dark fw-bold px-3 border-0" href="${pageContext.request.contextPath}/index?page=${totalPages}&keyword=${keyword}">Last &raquo;</a>
        </li>
    </ul>
</nav>