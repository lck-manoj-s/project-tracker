<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@include file="../layout/header.jsp" %>

<c:if test="${not empty successMessage}">
    <span id="flashSuccessMsg" data-message="${fn:escapeXml(successMessage)}" hidden></span>
    <script>
    document.addEventListener('DOMContentLoaded', function () {
        var el = document.getElementById('flashSuccessMsg');
        if (el) showToast(el.dataset.message, 'success');
    });
    </script>
</c:if>

<link rel="stylesheet" href="/css/lists.css">

<h4 class="mb-3"><i class="bi bi-person-check me-2"></i>Approvers</h4>

<%-- ── Status tabs + Add button (same row pattern as the MR and Task lists) ── --%>
<div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
    <div class="segmented" role="tablist">
        <a class="segmented-item ${status == '' ? 'active' : ''}" href="/approvers" role="tab">All</a>
        <a class="segmented-item ${status == 'active' ? 'active' : ''}" href="/approvers?status=active" role="tab">Active</a>
        <a class="segmented-item ${status == 'inactive' ? 'active' : ''}" href="/approvers?status=inactive" role="tab">Inactive</a>
    </div>
    <button type="button" class="btn btn-primary btn-sm add-btn" data-bs-toggle="modal" data-bs-target="#approverModal" data-mode="add">
        <i class="bi bi-plus-lg me-1"></i>Add Approver
    </button>
</div>

<%-- ── Filter ───────────────────────────────────────────────────────── --%>
<div class="filter-card list-filter p-3 mb-3">
    <form method="get" action="/approvers" class="row g-2 align-items-end">
        <div class="col-md-4">
            <label class="filter-label d-block">Search</label>
            <input type="text" name="q" value="${fn:escapeXml(q)}" class="form-control form-control-sm" placeholder="Name or user name"/>
        </div>
        <div class="col-auto d-flex gap-2">
            <button type="submit" class="btn btn-sm btn-outline-primary"><i class="bi bi-funnel me-1"></i>Filter</button>
            <a href="/approvers" class="btn btn-sm btn-outline-secondary"><i class="bi bi-x-circle me-1"></i>Clear</a>
        </div>
    </form>
</div>

<%-- ── Table ────────────────────────────────────────────────────────── --%>
<div class="card shadow-sm overflow-hidden">
    <div class="table-responsive">
        <table class="table table-hover table-bordered table-sm mb-0" id="approversTable">
            <thead>
                <tr>
                    <th>#</th>
                    <th>Name</th>
                    <th>User Name</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty approvers}">
                        <tr><td colspan="5" class="text-center text-muted py-3">
                            <i class="bi bi-inbox me-1"></i>${totalApprovers == 0 ? 'No approvers yet' : 'No approvers match this filter'}
                        </td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="ap" items="${approvers}">
                            <tr>
                                <td class="text-muted small align-middle">${ap.id}</td>
                                <td class="align-middle fw-semibold">${fn:escapeXml(ap.name)}</td>
                                <td class="align-middle">${fn:escapeXml(ap.userName)}</td>
                                <td class="align-middle">
                                    <span class="pill ${ap.active ? 'pill-green' : 'pill-gray'}">${ap.active ? 'Active' : 'Inactive'}</span>
                                </td>
                                <td class="align-middle">
                                    <button type="button" class="btn btn-sm btn-outline-secondary py-0 px-2"
                                            data-bs-toggle="modal" data-bs-target="#approverModal" data-mode="edit"
                                            data-id="${ap.id}" data-name="${fn:escapeXml(ap.name)}"
                                            data-username="${fn:escapeXml(ap.userName)}" data-active="${ap.active}">
                                        <i class="bi bi-pencil" style="font-size:.7rem;"></i> Edit
                                    </button>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%-- ── Add / Edit dialog ─────────────────────────────────────────────── --%>
<div class="modal fade" id="approverModal" tabindex="-1" aria-labelledby="approverModalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form method="post" action="/approvers/save" class="modal-content">
            <input type="hidden" name="id" id="apId"/>
            <div class="modal-header py-2">
                <h6 class="modal-title" id="approverModalTitle">Add Approver</h6>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <div class="mb-3">
                    <label class="filter-label d-block">Name</label>
                    <input type="text" name="name" id="apName" class="form-control form-control-sm" required maxlength="120"/>
                </div>
                <div class="mb-3">
                    <label class="filter-label d-block">User Name</label>
                    <input type="text" name="userName" id="apUserName" class="form-control form-control-sm" required maxlength="120"/>
                </div>
                <div class="form-check form-switch">
                    <input class="form-check-input" type="checkbox" name="active" value="true" id="apActive" checked/>
                    <label class="form-check-label" for="apActive">Active</label>
                </div>
                <div class="form-text mt-2">Inactive approvers are hidden from the MR form. Approvals they already gave are kept.</div>
            </div>
            <div class="modal-footer py-2">
                <button type="button" class="btn btn-sm btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                <button type="submit" class="btn btn-sm btn-primary">Save</button>
            </div>
        </form>
    </div>
</div>

<script>
document.getElementById('approverModal').addEventListener('show.bs.modal', function (e) {
    var btn = e.relatedTarget;
    var edit = btn && btn.dataset.mode === 'edit';
    document.getElementById('approverModalTitle').textContent = edit ? 'Edit Approver' : 'Add Approver';
    document.getElementById('apId').value       = edit ? btn.dataset.id : '';
    document.getElementById('apName').value     = edit ? btn.dataset.name : '';
    document.getElementById('apUserName').value = edit ? btn.dataset.username : '';
    document.getElementById('apActive').checked = edit ? btn.dataset.active === 'true' : true;
});
</script>

<%@include file="../layout/footer.jsp" %>
