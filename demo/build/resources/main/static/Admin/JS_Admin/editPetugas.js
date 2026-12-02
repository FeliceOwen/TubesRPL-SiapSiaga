// Pop-up Simpan
function openSaveModal() {
    document.getElementById("saveModal").style.display = "flex";
}

function closeSaveModal() {
    document.getElementById("saveModal").style.display = "none";
}

function confirmSave() {
    document.getElementById("editForm").submit();
}


// Pop-up Hapus
function openDeleteModal() {
    document.getElementById("deleteModal").style.display = "flex";
}

function closeDeleteModal() {
    document.getElementById("deleteModal").style.display = "none";
}

function confirmDelete() {
    document.getElementById("deleteForm").submit();
}
