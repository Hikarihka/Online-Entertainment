<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="row justify-content-center">
    <div class="col-12 col-lg-8 col-xl-7">
        <div class="card shadow border-0 rounded-4 overflow-hidden">
            <div class="card-header bg-success-subtle py-3">
                <h4 class="fw-bold mb-0">Edit Profile</h4>
            </div>
            <div class="card-body p-4">
                <form action="${pageContext.request.contextPath}/account" method="post" class="row g-3">
                    <input type="hidden" name="action" value="saveProfile">
                    <div class="col-md-6">
                        <label class="form-label fw-medium">Username?</label>
                        <input type="text" class="form-control form-control-lg" value="${sessionScope.user.id}" readonly>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-medium">Password?</label>
                        <input type="password" class="form-control form-control-lg" value="******" readonly>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-medium">Fullname?</label>
                        <input type="text" name="fullname" class="form-control form-control-lg" value="${sessionScope.user.fullname}">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-medium">Email Address?</label>
                        <input type="email" name="email" class="form-control form-control-lg" value="${sessionScope.user.email}">
                    </div>
                    <div class="col-12 text-end">
                        <button type="submit" class="btn btn-warning btn-lg px-4 fw-bold">Update</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>