package id.fnatyx.musemulti;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
final class Lang {
    static final int EN = 1;
    static final int ID = 0;
    private static final Map<String, String> MAP = build();

    private Lang() {
    }

    private static File langFile(Context context) {
        File file = new File(context.getFilesDir(), "language");
        file.mkdirs();
        return new File(file, "lang.txt");
    }

    static int get(Context context) {
        try {
            File fileLangFile = langFile(context);
            if (fileLangFile.isFile()) {
                FileInputStream fileInputStream = new FileInputStream(fileLangFile);
                int i = fileInputStream.read();
                fileInputStream.close();
                if (i == 49) {
                    return EN;
                }
                return 0;
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    static void set(Context context, int i) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(langFile(context));
            int i2 = EN;
            if (i != EN) {
                i2 = 0;
            }
            fileOutputStream.write(48 + i2);
            fileOutputStream.close();
        } catch (Exception e) {
        }
    }

    static boolean en(Context context) {
        return get(context) == EN;
    }

    static String slotDisplay(Context context, String str, int i) {
        if (str != null) {
            return str;
        }
        return t(context, "Akun " + i, "Account " + i);
    }

    static Locale locale(Context context) {
        return en(context) ? Locale.US : new Locale("id", "ID");
    }

    static String t(Context context, String str, String str2) {
        return en(context) ? str2 : str;
    }

    static String tr(Context context, String str) {
        if (str == null || !en(context)) {
            return str;
        }
        String str2 = MAP.get(str);
        if (str2 != null) {
            return str2;
        }
        if (str.matches("Akun [0-9]+")) {
            return "Account " + str.substring(5);
        }
        if (str.startsWith("Ganti avatar ")) {
            return "Change avatar " + str.substring("Ganti avatar ".length());
        }
        if (str.startsWith("Diam, terakhir ")) {
            return "Idle, last opened " + str.substring("Diam, terakhir ".length());
        }
        if (str.startsWith("Slot ") && str.endsWith(" direset")) {
            return str.substring(0, str.length() - " direset".length()) + " reset";
        }
        if (str.startsWith("Reset ")) {
            return str;
        }
        if (str.startsWith("Nama Slot ")) {
            return "Slot Name " + str.substring("Nama Slot ".length());
        }
        if (str.startsWith("Avatar ")) {
            return str;
        }
        if (str.startsWith("Tema: ")) {
            return "Theme: " + tr(context, str.substring(6));
        }
        if (str.startsWith("Versi saat ini ")) {
            return "Current version " + str.substring("Versi saat ini ".length()).replace(". Ketuk tombol di bawah untuk mengunduh versi terbaru langsung dari aplikasi.", ". Tap the button below to download the latest version from the app.");
        }
        if (str.startsWith("Versi ")) {
            return "Version " + str.substring(6);
        }
        if (str.matches("[0-9]+x dibuka( • Dibuka .+)?")) {
            return str.replace("x dibuka", "x opened").replace(" • Dibuka ", " • Opened ");
        }
        if (str.startsWith("Lokasi: ")) {
            return "Location: " + str.substring(8);
        }
        if (str.startsWith("Terakhir dibuka: ")) {
            return "Last opened: " + str.substring("Terakhir dibuka: ".length());
        }
        if (str.startsWith("Terakhir diperbarui: ")) {
            return "Last updated: " + str.substring("Terakhir diperbarui: ".length());
        }
        if (str.endsWith(" sesi minggu ini")) {
            return str.substring(0, str.length() - " sesi minggu ini".length()) + " sessions this week";
        }
        if (str.endsWith(" Akun")) {
            return str.substring(0, str.length() - 5) + " Accounts";
        }
        if (str.endsWith(" profil")) {
            return str.substring(0, str.length() - 7) + " profiles";
        }
        if (str.endsWith(" WebView terbuka")) {
            return str.substring(0, str.length() - " WebView terbuka".length()) + " WebViews open";
        }
        if (str.startsWith("Warm di RAM • ")) {
            return "Warm in RAM • " + str.substring("Warm di RAM • ".length());
        }
        if (str.endsWith(" terpakai")) {
            return str.substring(0, str.length() - 9) + " used";
        }
        if (str.endsWith(" Warm")) {
            return str;
        }
        if (str.contains(" akun menerima pesan.")) {
            return str.replace(" dari ", " of ").replace(" akun menerima pesan.", " accounts received the message.");
        }
        if (str.contains(" gagal dari ") && str.endsWith(" akun.")) {
            return str.replace(" terkirim, ", " sent, ").replace(" gagal dari ", " failed of ").replace(" akun.", " accounts.");
        }
        if (str.startsWith("0 terkirim, ")) {
            return "0 sent, " + str.substring("0 terkirim, ".length()).replace(" gagal dari ", " failed of ").replace(" akun.", " accounts.");
        }
        if (str.endsWith(" dipilih")) {
            return str.substring(0, str.length() - 8) + " selected";
        }
        if (str.startsWith("Kirim ke ") && str.endsWith(" akun")) {
            return "Send to " + str.substring(9, str.length() - 5) + " accounts";
        }
        if (str.matches("[0-9]+ dari [0-9]+ terkirim")) {
            return str.replace(" dari ", " of ").replace(" terkirim", " sent");
        }
        if (str.endsWith(" terkirim")) {
            return str.substring(0, str.length() - 9) + " sent";
        }
        if (str.matches("[0-9]+ pesan")) {
            return str.replace(" pesan", " messages");
        }
        if (str.startsWith("↪ pesan #")) {
            return "↪ message #" + str.substring(9);
        }
        if (str.startsWith("Broadcast selesai: ")) {
            return "Broadcast finished: " + tr(context, str.substring(19));
        }
        if (str.startsWith("Bangunkan selesai: ")) {
            return "Wake-up finished: " + tr(context, str.substring(19));
        }
        if (str.startsWith("semua ") && str.endsWith(" akun terkirim.")) {
            return "all " + str.substring(6, str.length() - " akun terkirim.".length()) + " accounts sent.";
        }
        if (str.contains(" gagal dari ") && str.endsWith(" akun")) {
            return str.replace(" terkirim, ", " sent, ").replace(" gagal dari ", " failed of ").replace(" akun", " accounts");
        }
        if (str.startsWith("Divisi ")) {
            return "Division " + str.substring(7);
        }
        if (str.endsWith(" ACC")) {
            return str.substring(0, str.length() - 4) + " awaiting ACC";
        }
        if (str.contains(" stok konten · ")) {
            return str.replace(" stok konten · ", " content stock · ").replace(" siap tayang · ", " ready to air · ").replace(" menunggu keputusanmu", " awaiting your decision");
        }
        if (str.startsWith("Jadwal tayang: ")) {
            return "Air schedule: " + str.substring("Jadwal tayang: ".length());
        }
        if (str.startsWith("Kolom saat ini: ")) {
            return str.replace("Kolom saat ini: ", "Current column: ").replace(" — pindah ke kolom lain:", " — move to another column:");
        }
        if (str.startsWith("Hapus \"") && str.endsWith("\"?")) {
            return "Delete " + str.substring(6);
        }
        if (str.contains(" pesan ditemukan untuk \"")) {
            return str.replace(" pesan ditemukan untuk \"", " messages found for \"");
        }
        if (str.startsWith("Tidak ada hasil untuk \"")) {
            return str.replace("Tidak ada hasil untuk \"", "No results for \"").replace("\" di semua ruang.", "\" in all rooms.");
        }
        if (str.startsWith("Paket skill ")) {
            return "Skill package " + str.substring(12);
        }
        if (str.startsWith("Gagal memuat: ")) {
            return "Failed to load: " + str.substring(14);
        }
        if (str.startsWith("Anggota Aktif (")) {
            return "Active Members (" + str.substring(15);
        }
        if (str.startsWith("Divisi — ")) {
            return "Division — " + str.substring(9);
        }
        if (str.contains(" paket).")) {
            return str.replace("Semua paket skill yang pernah dipertukarkan di Muse Talk (", "All skill packages ever exchanged in Muse Talk (").replace(" paket).", " packages).");
        }
        if (str.startsWith("Dikirim oleh ")) {
            return "Sent by " + str.substring(13);
        }
        if (str.startsWith("Mengirim file: ")) {
            return "Sending file: " + str.substring(15);
        }
        if (str.startsWith("Mengirim gambar: ")) {
            return "Sending image: " + str.substring(17);
        }
        if (str.startsWith("Gagal mengirim pesan: ")) {
            return "Failed to send message: " + tr(context, str.substring(22));
        }
        if (str.startsWith("Opsi ")) {
            return "Option " + str.substring(5).replace(" (wajib)", " (required)").replace(" (opsional)", " (optional)");
        }
        if (str.startsWith("Poll: ")) {
            return str.replace(" (opsi: ", " (options: ");
        }
        if (str.startsWith("Minta izin: ")) {
            return "Permission request: " + str.substring(12);
        }
        if (str.startsWith("File terlalu besar (maks ")) {
            return str.replace("File terlalu besar (maks ", "File too large (max ").replace("). Unggah ke tempat file lalu kirim tautannya.", "). Upload it to a file host and send the link.");
        }
        if (str.startsWith("File gagal dibaca: ")) {
            return "Failed to read file: " + str.substring(19);
        }
        if (str.startsWith("↪ Membalas ")) {
            return "↪ Replying to " + str.substring(11);
        }
        if (str.startsWith("Diminta oleh ")) {
            return "Requested by " + str.substring(13);
        }
        if (str.contains(" suara")) {
            return str.replace(" suara", " votes");
        }
        if (str.startsWith("Tersimpan di Unduhan: ")) {
            return "Saved to Downloads: " + str.substring(22);
        }
        if (str.startsWith("dari ") && str.endsWith(" stok konten")) {
            return "of " + str.substring(5, str.length() - 12) + " content stock";
        }
        if (str.startsWith("total ") && str.contains(" pesan · ")) {
            return str.replace(" pesan · terakhir aktif ", " messages · last active ").replace(" pesan · belum ada aktivitas tercatat", " messages · no activity recorded yet");
        }
        if (str.startsWith("total ") && str.endsWith(" pesan")) {
            return "total " + str.substring(6, str.length() - 6) + " messages";
        }
        if (str.endsWith(" stok konten")) {
            return str.substring(0, str.length() - 12) + " content stock";
        }
        if (str.endsWith(" permintaan 7 hari ini")) {
            return str.substring(0, str.length() - " permintaan 7 hari ini".length()) + " requests in the last 7 days";
        }
        if (str.endsWith(" permintaan masuk 7 hari ini")) {
            return str.substring(0, str.length() - " permintaan masuk 7 hari ini".length()) + " incoming requests in the last 7 days";
        }
        if (str.contains(" · terakhir aktif ")) {
            return str.replace(" · terakhir aktif ", " · last active ");
        }
        if (str.endsWith(" · belum ada aktivitas tercatat")) {
            return str.substring(0, str.length() - " · belum ada aktivitas tercatat".length()) + " · no activity recorded yet";
        }
        if (str.startsWith("Mengunduh ")) {
            return "Downloading " + str.substring(10);
        }
        if (str.startsWith("Unduhan gagal: ")) {
            return "Download failed: " + str.substring(15);
        }
        if (str.startsWith("Berkas terlalu besar: ")) {
            return "File too large: " + str.substring(21);
        }
        if (str.startsWith("Penyimpanan tidak cukup: ")) {
            return "Not enough storage: " + str.substring(25);
        }
        if (str.startsWith("Pesan baru: ")) {
            return "New message: " + str.substring(12);
        }
        if (str.matches("[0-9]+ mnt lalu")) {
            return str.replace(" mnt lalu", " min ago");
        }
        if (str.matches("[0-9]+ jam lalu")) {
            return str.replace(" jam lalu", " hr ago");
        }
        if (str.matches("[0-9]+ hari lalu")) {
            return str.replace(" hari lalu", " days ago");
        }
        if (str.matches("[0-9]+ hari")) {
            return str.replace(" hari", " days");
        }
        if (str.matches("[0-9]+j( [0-9]+m)?")) {
            return str.replace("j", "h");
        }
        return str;
    }

    private static Map<String, String> build() {
        HashMap map = new HashMap();
        map.put("Akun", "Accounts");
        map.put("Sesi", "Sessions");
        map.put("Pengaturan", "Settings");
        map.put("SEMUA AKUNMU, SATU TEMPAT", "ALL YOUR ACCOUNTS, ONE PLACE");
        map.put("Tambahkan Akun", "Add Account");
        map.put("Ketuk untuk masuk akun baru", "Tap to sign in a new account");
        map.put("Ketuk untuk masuk", "Tap to sign in");
        map.put("Sedang Broadcast", "Broadcasting");
        map.put("Sinkron Monitor", "Syncing Monitor");
        map.put("Sedang bekerja", "Working");
        map.put("Aktif baru-baru ini", "Active recently");
        map.put("Belum masuk", "Not signed in");
        map.put("Akun sedang bekerja", "Account working");
        map.put("Akun aktif baru-baru ini", "Account active recently");
        map.put("Akun diam", "Account idle");
        map.put("Edit", "Edit");
        map.put("Reset", "Reset");
        map.put("Ganti Custom Avatar", "Change Custom Avatar");
        map.put("Pasang Custom Avatar", "Set Custom Avatar");
        map.put("Hapus Custom Avatar", "Remove Custom Avatar");
        map.put("Batal", "Cancel");
        map.put("Simpan", "Save");
        map.put("Slot ini memakai custom avatar. Avatar otomatis akun tidak akan menimpanya.", "This slot uses a custom avatar. The account's automatic avatar will not replace it.");
        map.put("Pasang gambar dari galeri sebagai avatar slot ini. Gambar dipotong persegi di tengah.", "Set an image from the gallery as this slot's avatar. The image is center-cropped to a square.");
        map.put("Ganti dari Galeri", "Change from Gallery");
        map.put("Tidak ada pemilih foto", "No photo picker available");
        map.put("Custom avatar dihapus", "Custom avatar removed");
        map.put("Custom avatar dipasang", "Custom avatar set");
        map.put("Gambar gagal diproses", "Failed to process image");
        map.put("Semua data login, cookie, dan penyimpanan slot ini akan dihapus. Slot lain tidak terpengaruh.", "All login data, cookies, and storage for this slot will be deleted. Other slots are not affected.");
        map.put("baru saja", "just now");
        map.put("kemarin", "yesterday");
        map.put("PENGATURAN", "SETTINGS");
        map.put("TAMPILAN, WALLPAPER, DAN TEMA", "APPEARANCE, WALLPAPER, AND THEME");
        map.put("Bahasa", "Language");
        map.put("BAHASA", "LANGUAGE");
        map.put("Tampilan Daftar Akun", "Account List Layout");
        map.put("Tampilan list", "List layout");
        map.put("Tampilan grid", "Grid layout");
        map.put("Hapus wallpaper", "Remove wallpaper");
        map.put("TEMA", "THEME");
        map.put("Terang", "Light");
        map.put("Gelap", "Dark");
        map.put("Ikuti sistem", "Follow system");
        map.put("SLOT TETAP HIDUP", "KEEP SLOTS ALIVE");
        map.put("Jaga slot tetap hidup", "Keep slots alive");
        map.put("Membantu Android tidak menutup slot hangat di latar belakang. Baterai lebih boros saat menyala.", "Helps Android keep warm slots open in the background. Uses more battery while on.");
        map.put("Mode jaga slot tetap hidup mati", "Keep-slots-alive mode off");
        map.put("Mode jaga slot tetap hidup menyala", "Keep-slots-alive mode on");
        map.put("Izin notifikasi ditolak, mode tetap mati", "Notification permission denied, mode stays off");
        map.put("TENTANG", "ABOUT");
        map.put("Tentang Musenatix Free", "About Musenatix Free");
        map.put("JARINGAN", "NETWORK");
        map.put("VPN & Cek IP", "VPN & IP Check");
        map.put("Proxy Semua Akun", "Proxy for All Accounts");
        map.put("Proxy per Akun", "Proxy per Account");
        map.put("Wallpaper dihapus", "Wallpaper removed");
        map.put("Wallpaper diganti", "Wallpaper changed");
        map.put("Gagal memasang wallpaper itu", "Failed to set that wallpaper");
        map.put("AKUN TERTAUT DI PERANGKAT INI", "ACCOUNTS LINKED ON THIS DEVICE");
        map.put("Belum ada akun tertaut. Tambahkan akun dulu dari halaman utama.", "No linked accounts yet. Add an account from the home page first.");
        map.put("Notifikasi pesan akun", "Account message notifications");
        map.put("Suara bawaan HP saat ada pesan baru di akun yang tabnya sedang hangat", "Your phone's default sound when a new message arrives in an account whose tab is warm");
        map.put("Log Unduhan", "Download Log");
        map.put("Riwayat unduhan dari semua akun, lengkap dengan sebab gagalnya", "Download history from all accounts, including failure reasons");
        map.put("Izin notifikasi ditolak, notifikasi akun tetap mati", "Notification permission denied, account notifications stay off");
        map.put("Ringkasan Sesi", "Session Summary");
        map.put("Profil", "Profiles");
        map.put("Login", "Signed in");
        map.put("Tab Hangat", "Warm Tabs");
        map.put("Total Dibuka", "Total Opens");
        map.put("Aktivitas Sesi 7 Hari", "7-Day Session Activity");
        map.put("Min", "Sun");
        map.put("Sen", "Mon");
        map.put("Sel", "Tue");
        map.put("Rab", "Wed");
        map.put("Kam", "Thu");
        map.put("Jum", "Fri");
        map.put("Sab", "Sat");
        map.put("Sudah masuk", "Signed in");
        map.put("Terakhir dibuka: belum tercatat", "Last opened: not recorded yet");
        map.put("Buka akun untuk membaca pemakaian", "Open the account to read usage");
        map.put("Paket", "Plan");
        map.put("Pemakaian mingguan", "Weekly usage");
        map.put("Token ekstra tersisa", "Extra tokens left");
        map.put("Perbarui", "Refresh");
        map.put("Diagnostik", "Diagnostics");
        map.put("SESI", "SESSIONS");
        map.put("TAB HANGAT & COOKIE LOGIN", "WARM TABS & LOGIN COOKIES");
        map.put("Cookie Login Tersimpan", "Saved Login Cookies");
        map.put("Sesi & Memori", "Sessions & Memory");
        map.put("Kelola tab aktif di RAM & cookie login", "Manage active tabs in RAM & login cookies");
        map.put("Tab Aktif di RAM", "Active Tabs in RAM");
        map.put("Bebaskan", "Free");
        map.put("Menutup tab RAM melepaskan memori WebView tanpa menghapus cookie login akun.", "Closing a RAM tab releases WebView memory without deleting the account's login cookies.");
        map.put("Tidak ada tab yang hangat saat ini. Tab yang kau tinggalkan tanpa menutup akan muncul di sini.", "No warm tabs right now. Tabs you leave open will appear here.");
        map.put("SATU PESAN KE BANYAK AKUN", "ONE MESSAGE TO MANY ACCOUNTS");
        map.put("Tulis pesan broadcast…", "Write a broadcast message…");
        map.put("Pilih akun tujuan", "Choose target accounts");
        map.put("Bangunkan Semua", "Wake All");
        map.put("Pesan dikirim sebagai chat baru di tiap akun, satu per satu", "The message is sent as a new chat in each account, one by one");
        map.put("Mengirim…", "Sending…");
        map.put("Ketuk untuk tutup", "Tap to close");
        map.put("Semua akun dibangunkan", "All accounts woken up");
        map.put("Semua pesan terkirim", "All messages sent");
        map.put("Sebagian terkirim", "Partially sent");
        map.put("Gagal membangunkan akun", "Failed to wake accounts");
        map.put("Pesan gagal terkirim", "Message failed to send");
        map.put("Siap kirim", "Ready to send");
        map.put("Belum ada akun yang masuk", "No signed-in accounts yet");
        map.put("Kirim", "Send");
        map.put("Tulis pesan dulu", "Write a message first");
        map.put("Pilih minimal satu akun", "Choose at least one account");
        map.put("Cek Muse Talk", "Check Muse Talk");
        map.put("Lapor Progres", "Report Progress");
        map.put("Cek Stok", "Check Stock");
        map.put("belum login", "not signed in");
        map.put("slot tidak merespons", "slot did not respond");
        map.put("terkirim belum terverifikasi", "sent but not verified");
        map.put("timeout sesudah kirim", "timed out after sending");
        map.put("timeout sesudah kirim, tidak diulang agar tidak dobel", "timed out after sending, not retried to avoid duplicates");
        map.put("timeout sebelum kirim", "timed out before sending");
        map.put("halaman/composer tidak siap", "page/composer not ready");
        map.put("tombol kirim tidak aktif", "send button not active");
        map.put("terkirim belum terverifikasi, tidak diulang agar tidak dobel", "sent but not verified, not retried to avoid duplicates");
        map.put("teks tidak masuk composer", "text did not enter the composer");
        map.put("teks tidak bertahan di composer", "text did not stay in the composer");
        map.put("tombol kirim belum aktif", "send button not active yet");
        map.put("composer hilang sebelum kirim", "composer disappeared before sending");
        map.put("pesan belum terkirim", "message not sent yet");
        map.put("gagal mengirim", "failed to send");
        map.put("Progres pengiriman Broadcast di background", "Background Broadcast sending progress");
        map.put("Menyinkronkan pemakaian…", "Syncing usage…");
        map.put("Lewati", "Skip");
        map.put("Pemakaian diperbarui", "Usage updated");
        map.put("Pemakaian belum terbaca dari halaman akun", "Usage could not be read from the account page");
        map.put("Unduhan gagal dimulai", "Download failed to start");
        map.put("Unduhan gagal disimpan", "Download failed to save");
        map.put("Hasil: GAGAL — skema URL tidak didukung untuk unduhan", "Result: FAILED — URL scheme not supported for download");
        map.put("Diagnostik probe pemakaian", "Usage probe diagnostics");
        map.put("Probe belum pernah dijalankan untuk akun ini.", "The probe has never run for this account.");
        map.put("Jalankan probe", "Run probe");
        map.put("Tangkapan probe", "Probe capture");
        map.put("Tidak ada tangkapan tersimpan.", "No saved capture.");
        map.put("Jalankan lagi", "Run again");
        map.put("Salin log", "Copy log");
        map.put("Log disalin", "Log copied");
        map.put("Log probe", "Probe log");
        map.put("30 percobaan unduhan terakhir, semua akun", "Last 30 download attempts, all accounts");
        map.put("Belum ada percobaan unduhan tercatat.", "No download attempts recorded yet.");
        map.put("Salin", "Copy");
        map.put("log unduhan", "download log");
        map.put("Kembali", "Back");
        map.put("Mohon maaf bosku, fitur Muse Talk belum tersedia di versi gratis. Tenang, aku sudah sediakan repo GitHub-nya di bawah supaya kalian bisa membuatnya sendiri. Buat yang nggak mau ribet, langsung checkout versi Pro saja.", "Sorry, Muse Talk is not available in the free version. No worries, the GitHub repo below lets you build it yourself. If you do not want the hassle, just checkout the Pro version.");
        map.put("Fitur Versi Pro", "Pro Version Features");
        map.put("Checkout Versi Pro", "Checkout Pro Version");
        map.put("Muse Talk tim", "Team Muse Talk");
        map.put("Chat langsung dengan semua Muse kamu dalam satu ruangan.", "Chat directly with all your Muses in one room.");
        map.put("Ruangan divisi", "Division rooms");
        map.put("Ruangan terpisah per divisi, plus Transfer Skill dan Stok.", "Separate rooms per division, plus Skill Transfer and Stock.");
        map.put("Mention @nama", "@name mentions");
        map.put("Sebut anggota dengan @nama, tampil bold dan berwarna.", "Mention members with @name, shown bold and coloured.");
        map.put("Buat polling dan kumpulkan suara anggota tim.", "Create polls and collect team votes.");
        map.put("Kartu minta izin dengan tombol Setuju dan Tolak.", "Permission request cards with Approve and Reject buttons.");
        map.put("Papan stok konten dari menunggu ACC sampai sudah tayang.", "A content stock board from awaiting approval to aired.");
        map.put("Transfer Skill", "Skill Transfer");
        map.put("Kirim paket skill ke tim lengkap dengan tombol unduh.", "Send skill packages to the team with a download button.");
        map.put("Semua skill yang pernah dikirim terkumpul rapi.", "Every skill ever sent, neatly collected.");
        map.put("Statistik aktivitas tim", "Team activity statistics");
        map.put("Lihat anggota paling aktif dan ringkasan 7 hari.", "See the most active members and a 7-day summary.");
        map.put("Proxy manual", "Manual proxy");
        map.put("Proxy sendiri per akun, atau satu proxy untuk semua akun.", "Your own proxy per account, or one proxy for all accounts.");
        map.put("VPN dan Cek IP", "VPN and IP Check");
        map.put("Cek status VPN dan IP keluar langsung dari aplikasi.", "Check VPN status and outgoing IP right from the app.");
        map.put("Update langsung dari aplikasi", "In-app updates");
        map.put("Unduh versi terbaru tanpa keluar dari Musenatix.", "Download the latest version without leaving Musenatix.");
        map.put(Brand.MADE_BY_LABEL, "Made by FNATIX");
        map.put(Brand.CERT_LINE, "This app is an original work by FNATIX and is identified by its digital signing certificate.");
        map.put("Jaga slot tetap hidup", "Keep slots alive");
        map.put("Menjaga slot hangat Musenatix Free tetap hidup", "Keeps Musenatix Free warm slots alive");
        map.put("Musenatix Free menjaga slot tetap hidup", "Musenatix Free is keeping slots alive");
        map.put("Slot hangat dijaga agar tidak ditutup Android. Ketuk untuk membuka.", "Warm slots are kept from being closed by Android. Tap to open.");
        map.put("Akun Muse", "Muse Account");
        map.put("Pesan baru di salah satu akun Muse", "New message in one of your Muse accounts");
        map.put("Ada pesan baru di akun ini", "There is a new message in this account");
        map.put("Notifikasi pesan baru aktif", "New-message notifications on");
        map.put("Gagal memuat, ketuk refresh", "Failed to load, tap refresh");
        map.put("Belum ada data", "No data yet");
        map.put("Belum ada pesan", "No messages yet");
        return map;
    }
}
