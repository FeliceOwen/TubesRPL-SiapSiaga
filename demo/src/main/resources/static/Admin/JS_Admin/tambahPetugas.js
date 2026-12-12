document.addEventListener("DOMContentLoaded", async function () {
    const WILAYAH_API = "https://www.emsifa.com/api-wilayah-indonesia/v2";
    const kota = document.getElementById("kotaLokasiKerja");

    try {
        // Ambil seluruh provinsi
        const resProvinsi = await fetch(WILAYAH_API + "/provinces.json");

        if (!resProvinsi.ok) {
            throw new Error("Gagal mengambil provinsi");
        }

        const jsonProvinsi = await resProvinsi.json();

        // Ambil Kabupaten/Kota dari seluruh provinsi
        const hasil = await Promise.all(
            jsonProvinsi.data.map(async function (provinsi) {
                const res = await fetch(
                    WILAYAH_API + "/regencies/" + provinsi.id + ".json"
                );

                if (!res.ok) {
                    throw new Error("Gagal mengambil Kabupaten/Kota");
                }

                const json = await res.json();
                return json.data;
            })
        );

        // Ambil hanya wilayah bertipe Kota
        const semuaKota = hasil.flat().filter(function (wilayah) {
            return wilayah.name.startsWith("Kota ");
        });

        // Urutkan berdasarkan nama kota
        semuaKota.sort(function (a, b) {
            return a.name.localeCompare(b.name);
        });

        // Masukkan daftar kota ke dropdown
        semuaKota.forEach(function (wilayah) {
            const namaKota = wilayah.name.replace(/^Kota\s+/, "");

            const option = document.createElement("option");
            option.value = namaKota;
            option.textContent = namaKota;

            kota.appendChild(option);
        });

    } catch (err) {
        console.error("Gagal memuat Kabupaten/Kota:", err);
        kota.innerHTML = '<option value="">Gagal memuat data</option>';
    }
});
