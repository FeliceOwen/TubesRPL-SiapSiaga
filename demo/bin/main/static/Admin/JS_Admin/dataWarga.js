let selectedDeleteForm = null;

const deletePopup = document.getElementById('deletePopup');
const tombolHapus = document.querySelectorAll('.btn-delete');
const tombolBatal = document.querySelector('.btn-cancel');
const tombolKonfirmasi = document.querySelector('.btn-confirm-delete');

// Buka popup hapus
function opendeletePopup(form) {
    selectedDeleteForm = form;
    deletePopup.style.display = 'flex';
}

// Tutup popup hapus
function closedeletePopup() {
    selectedDeleteForm = null;
    deletePopup.style.display = 'none';
}

// Konfirmasi hapus
function confirmDelete() {
    if (selectedDeleteForm !== null) {
        selectedDeleteForm.submit();
    }
}

// Event listener
tombolHapus.forEach(tombol => {
    tombol.addEventListener('click', function () {
        opendeletePopup(this.closest('form'));
    });
});

tombolBatal.addEventListener('click', closedeletePopup);
tombolKonfirmasi.addEventListener('click', confirmDelete);