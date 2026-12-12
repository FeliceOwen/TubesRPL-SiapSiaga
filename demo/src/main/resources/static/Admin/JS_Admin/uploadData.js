document.addEventListener("DOMContentLoaded", function () {
    const form = document.querySelector(".import-form");
    const jenisData = document.getElementById("jenisData");
    const file = document.getElementById("file");
    const tombolImport = document.querySelector(".btn-import");

    function cekForm() {
        if (jenisData.value !== "" && file.files.length > 0) {
            tombolImport.disabled = false;
        } else {
            tombolImport.disabled = true;
        }
    }

    jenisData.addEventListener("change", cekForm);
    file.addEventListener("change", cekForm);

    cekForm();
});
