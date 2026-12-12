// popup simpan
function openSaveModal() {
    document.getElementById("savePopup").style.display = "flex";
}
function closeSaveModal() {
    document.getElementById("savePopup").style.display = "none";
}
function confirmSave() {
    document.getElementById("editForm").submit();
}

// popup hapus
function openDeleteModal() {
    document.getElementById("deletePopup").style.display = "flex";
}
function closeDeleteModal() {
    document.getElementById("deletePopup").style.display = "none";
}
function confirmDelete() {
    document.getElementById("deleteForm").submit();
}

document.querySelector(".btn-submit").addEventListener("click", openSaveModal);
document.querySelector("#savePopup .btn-cancel").addEventListener("click", closeSaveModal);
document.querySelector(".btn-confirm-save").addEventListener("click", confirmSave);
document.querySelector(".btn-delete").addEventListener("click", openDeleteModal);
document.querySelector("#deletePopup .btn-cancel").addEventListener("click", closeDeleteModal);
document.querySelector(".btn-confirm-delete").addEventListener("click", confirmDelete);

document.addEventListener("DOMContentLoaded", async function () {
    const WILAYAH_API = "https://www.emsifa.com/api-wilayah-indonesia/v2";

    const kot = document.getElementById("kotaLokasiKerja");
    const kotaSaatIni = kot.dataset.current;

    try {

        // Ambil seluruh provinsi
        const resProvinsi = await fetch(WILAYAH_API + "/provinces.json");
        if (!resProvinsi.ok) throw new Error("Gagal mengambil provinsi");

        const jsonProvinsi = await resProvinsi.json();

        // Ambil Kabupaten/Kota dari semua provinsi
        const hasil = await Promise.all(
            jsonProvinsi.data.map(async function (provinsi) {
                const res = await fetch(
                    WILAYAH_API + "/regencies/" + provinsi.id + ".json"
                );

                if (!res.ok) throw new Error("Gagal mengambil Kabupaten/Kota");

                const json = await res.json();
                return json.data;
            })
        );

        // Ambil kota
        const semuakot = hasil.flat().filter(function (wilayah) {
            return wilayah.name.startsWith("Kota ");
        });

        // Urutkan berdasarkan nama
        semuakot.sort((a, b) => a.name.localeCompare(b.name));

        const kotaDatabase = kotaSaatIni.replace(/^Kota\s+/i, "").trim();

        // Masukkan ke dropdown
        semuakot.forEach(function (wilayah) {
            const namaKota = wilayah.name.replace(/^Kota\s+/, "");

            const option = document.createElement("option");
            option.value = namaKota;
            option.textContent = namaKota;

            if (namaKota.toLowerCase() === kotaDatabase.toLowerCase()) {
                option.selected = true;
            }

            kot.appendChild(option);
        });

        // Pilih kembali kota yang sebelumnya tersimpan
        kot.value = kotaDatabase;


    } catch (err) {
        console.error("Gagal memuat Kabupaten/Kota:", err);
        kot.innerHTML = '<option value="">Gagal memuat data</option>';
    }
});