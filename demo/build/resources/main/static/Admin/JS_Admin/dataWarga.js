let selectedDeleteForm = null;

// Pop-up Hapus
function openDeleteModal(form) {
    selectedDeleteForm = form;
    document.getElementById("deleteModal").style.display = "flex";
}

function closeDeleteModal() {
    selectedDeleteForm = null;
    document.getElementById("deleteModal").style.display = "none";
}

function confirmDelete() {
    if (selectedDeleteForm !== null) {
        selectedDeleteForm.submit();
    }
}
