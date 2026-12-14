# TubesRPL - SiapSiaga
Siap Siaga merupakan aplikasi berbasis web yang dirancang untuk mendukung proses pelaporan, verifikasi, pemantauan, penyebaran informasi kejadian bencana, serta pemantauan penanganan bencana dalam satu platform. Sistem ini digunakan oleh tiga jenis pengguna, yaitu Warga, Petugas, dan Admin. 
Warga dapat membuat, memperbarui, dan membatalkan laporan bencana, melihat riwayat laporan, serta memperoleh informasi melalui pengumuman dan statistik bencana. Petugas bertanggung jawab untuk memverifikasi laporan yang masuk, memperbarui status laporan, mencatat proses penanganan bencana, serta membuat dan mempublikasikan pengumuman resmi. Sementara itu, Admin bertugas mengelola data sistem melalui proses import data petugas serta melihat seluruh laporan bencana yang masuk.

**Instalation**

Lakukan git clone untuk repo ini pada folder yang anda inginkan

Buka folder pada VS Code 

Masuk ke folder demo pada terminal dengan mengetikkan 'cd demo'

Lakukan build dengan './gradlew build'

Jalankan aplikasi dengan './gradlew bootRun'

Jalankan SQL Server Management Studio 

Lakukan new query menggunakan SiapSiaga.sql

**Cara melakukan White Box Testing**

Buka TambahLaporanWargaTest.java di TubesRPL-SiapSiaga\demo\src\test\java\com\example\demo\TambahLaporanWargaTest.java

Lakukan running dengan klik Run pada VS Code

Tunggu hasilnya 
