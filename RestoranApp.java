import java.util.ArrayList;
import java.util.Scanner;

// Class untuk merepresentasikan entitas Menu
class MenuItem {
    String nama;
    double harga;
    String kategori; // Makanan / Minuman

    public MenuItem(String nama, double harga, String kategori) {
        this.nama = nama;
        this.harga = harga;
        this.kategori = kategori;
    }
}

// Class untuk merepresentasikan entitas Pesanan
class PesananItem {
    MenuItem menu;
    int qty;

    public PesananItem(MenuItem menu, int qty) {
        this.menu = menu;
        this.qty = qty;
    }

    public double hitungSubtotal() {
        return menu.harga * qty;
    }
}

public class RestoranApp {
    // Penggunaan Array standar untuk menyimpan daftar menu utama
    static MenuItem[] daftarMenu = new MenuItem[100];
    static int jumlahMenu = 0;
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Inisialisasi data menu awal
        daftarMenu[jumlahMenu++] = new MenuItem("Nasi Goreng", 25000, "Makanan");
        daftarMenu[jumlahMenu++] = new MenuItem("Ayam Bakar", 30000, "Makanan");
        daftarMenu[jumlahMenu++] = new MenuItem("Es Teh", 5000, "Minuman");
        daftarMenu[jumlahMenu++] = new MenuItem("Jus Jeruk", 10000, "Minuman");

        String inputUtama;
        // Struktur Perulangan: do-while
        do {
            System.out.println("\n=== RESTORAN SEDERHANA ===");
            System.out.println("1. Pesan Makanan/Minuman");
            System.out.println("2. Kelola Menu (Admin)");
            System.out.println("3. Keluar");
            System.out.print("Pilih menu utama (1-3): ");
            inputUtama = scanner.nextLine();

            // Struktur Keputusan: switch-case
            switch (inputUtama) {
                case "1":
                    menuPemesanan();
                    break;
                case "2":
                    menuAdmin();
                    break;
                case "3":
                    System.out.println("Terima kasih telah menggunakan aplikasi ini!");
                    break;
                default:
                    System.out.println("Pilihan tidak valid. Silakan coba lagi.");
            }
        } while (!inputUtama.equals("3"));
    }

    // --- FITUR 1: PEMESANAN & STRUK ---
    static void menuPemesanan() {
        // Menggunakan ArrayList untuk menyimpan keranjang pesanan secara dinamis
        ArrayList<PesananItem> keranjang = new ArrayList<>();

        // Struktur Perulangan: while
        while (true) {
            tampilkanMenu();
            System.out.print("\nMasukkan NAMA MENU yang ingin dipesan (atau ketik 'selesai'): ");
            String input = scanner.nextLine();

            // Struktur Keputusan: if (String method)
            if (input.equalsIgnoreCase("selesai")) {
                break;
            }

            MenuItem menuPilihan = null;
            // Struktur Perulangan: for
            for (int i = 0; i < jumlahMenu; i++) {
                if (daftarMenu[i].nama.equalsIgnoreCase(input)) {
                    menuPilihan = daftarMenu[i];
                    break;
                }
            }

            // Validasi menu tidak ditemukan, loop akan mengulang
            if (menuPilihan == null) {
                System.out.println(">> Menu tidak ditemukan. Silakan input kembali.");
                continue; 
            }

            int qty = 0;
            // Nested while untuk memastikan input jumlah angka yang benar
            while (true) {
                System.out.print("Masukkan jumlah pesanan: ");
                try {
                    qty = Integer.parseInt(scanner.nextLine());
                    if (qty > 0) {
                        break; 
                    } else {
                        System.out.println(">> Jumlah harus lebih dari 0.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println(">> Input harus berupa angka.");
                }
            }

            keranjang.add(new PesananItem(menuPilihan, qty));
            System.out.println(">> " + menuPilihan.nama + " berhasil ditambahkan ke pesanan.\n");
        }

        if (!keranjang.isEmpty()) {
            cetakStruk(keranjang);
        }
    }

    static void cetakStruk(ArrayList<PesananItem> keranjang) {
        System.out.println("\n====================== STRUK PESANAN ======================");
        System.out.printf("%-20s %-5s %-12s %-15s\n", "Item", "Qty", "Harga", "Total");
        System.out.println("-----------------------------------------------------------");

        double totalBiaya = 0;
        boolean adaMinuman = false;
        double hargaSatuMinuman = 0;

        // Struktur Perulangan: for-each
        for (PesananItem p : keranjang) {
            double subtotalItem = p.hitungSubtotal();
            totalBiaya += subtotalItem;
            System.out.printf("%-20s x%-4d Rp %-9.0f Rp %-10.0f\n", p.menu.nama, p.qty, p.menu.harga, subtotalItem);

            // Cek jika kategori minuman (untuk promo BOGO)
            // Struktur Keputusan: nested if
            if (p.menu.kategori.equalsIgnoreCase("Minuman")) {
                if (!adaMinuman) {
                    adaMinuman = true;
                    hargaSatuMinuman = p.menu.harga; // Ambil harga minuman untuk digratiskan (BOGO)
                }
            }
        }

        System.out.println("-----------------------------------------------------------");
        System.out.printf("%-42s Rp %.0f\n", "Subtotal:", totalBiaya);

        double totalSetelahDiskon = totalBiaya;

        // Aturan: Diskon 10% jika lebih dari Rp 100.000
        if (totalBiaya > 100000) {
            double diskon = totalBiaya * 0.10;
            System.out.printf("%-42s Rp -%.0f\n", "Diskon 10% (Pesanan > 100rb):", diskon);
            totalSetelahDiskon -= diskon;
        }

        // Aturan: Promo BOGO minuman jika lebih dari Rp 50.000
        if (totalBiaya > 50000 && adaMinuman) {
            System.out.printf("%-42s Rp -%.0f\n", "Promo BOGO Minuman (1 Gratis):", hargaSatuMinuman);
            totalSetelahDiskon -= hargaSatuMinuman;
        }

        // Proteksi agar total tidak negatif
        if (totalSetelahDiskon < 0) totalSetelahDiskon = 0;

        double pajak = totalSetelahDiskon * 0.10; // Pajak 10% dari harga setelah diskon
        double biayaPelayanan = 20000;

        System.out.printf("%-42s Rp %.0f\n", "Pajak (10%):", pajak);
        System.out.printf("%-42s Rp %.0f\n", "Biaya Pelayanan:", biayaPelayanan);
        
        double grandTotal = totalSetelahDiskon + pajak + biayaPelayanan;
        System.out.println("===========================================================");
        System.out.printf("%-42s Rp %.0f\n", "TOTAL BAYAR:", grandTotal);
        System.out.println("===========================================================");
    }

    // --- FITUR 2: MANAJEMEN MENU (ADMIN) ---
    static void menuAdmin() {
        while (true) {
            System.out.println("\n--- Manajemen Menu ---");
            System.out.println("1. Tambah Menu");
            System.out.println("2. Ubah Harga Menu");
            System.out.println("3. Hapus Menu");
            System.out.println("4. Kembali ke Menu Utama");
            System.out.print("Pilih opsi: ");
            String opsi = scanner.nextLine();

            // Struktur Keputusan: if, else if
            if (opsi.equals("1")) {
                tambahMenu();
            } else if (opsi.equals("2")) {
                ubahMenu();
            } else if (opsi.equals("3")) {
                hapusMenu();
            } else if (opsi.equals("4")) {
                break; // Kembali ke parent menu
            } else {
                System.out.println(">> Pilihan tidak valid!");
            }
        }
    }

    static void tampilkanMenu() {
        System.out.println("\n=== DAFTAR MENU ===");
        for (int i = 0; i < jumlahMenu; i++) {
            System.out.printf("%d. %-15s - Rp %.0f (%s)\n", (i + 1), daftarMenu[i].nama, daftarMenu[i].harga, daftarMenu[i].kategori);
        }
    }

    static void tambahMenu() {
        if (jumlahMenu >= daftarMenu.length) {
            System.out.println(">> Kapasitas menu penuh!");
            return;
        }
        System.out.print("Masukkan nama menu baru: ");
        String nama = scanner.nextLine();
        
        double harga = 0;
        while (true) {
            System.out.print("Masukkan harga: ");
            try {
                harga = Double.parseDouble(scanner.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println(">> Input harga harus berupa angka.");
            }
        }

        String kategori = "";
        while (true) {
            System.out.print("Masukkan kategori (Makanan / Minuman): ");
            kategori = scanner.nextLine();
            if (kategori.equalsIgnoreCase("Makanan") || kategori.equalsIgnoreCase("Minuman")) {
                break;
            }
            System.out.println(">> Kategori tidak valid. Harus 'Makanan' atau 'Minuman'.");
        }

        daftarMenu[jumlahMenu++] = new MenuItem(nama, harga, kategori);
        System.out.println(">> Menu berhasil ditambahkan.");
    }

    static void ubahMenu() {
        tampilkanMenu();
        int index = -1;
        while (true) {
            System.out.print("\nMasukkan NOMOR menu yang ingin diubah (atau ketik '0' untuk batal): ");
            String input = scanner.nextLine();
            if (input.equals("0")) return;

            try {
                index = Integer.parseInt(input) - 1;
                // Validasi input index
                if (index >= 0 && index < jumlahMenu) {
                    break;
                } else {
                    System.out.println(">> Nomor menu di luar daftar! Silakan coba lagi.");
                }
            } catch (NumberFormatException e) {
                System.out.println(">> Harap masukkan angka yang valid!");
            }
        }

        // Loop Konfirmasi
        while (true) {
            System.out.print("Yakin ingin mengubah harga " + daftarMenu[index].nama + "? (Ya/Tidak): ");
            String konfirmasi = scanner.nextLine();
            
            if (konfirmasi.equalsIgnoreCase("Ya")) {
                System.out.print("Masukkan harga baru: ");
                try {
                    double hargaBaru = Double.parseDouble(scanner.nextLine());
                    daftarMenu[index].harga = hargaBaru;
                    System.out.println(">> Harga berhasil diubah.");
                    break;
                } catch (NumberFormatException e) {
                    System.out.println(">> Input harga harus berupa angka.");
                }
            } else if (konfirmasi.equalsIgnoreCase("Tidak")) {
                System.out.println(">> Perubahan dibatalkan.");
                break;
            } else {
                System.out.println(">> Input tidak valid. Ketik 'Ya' atau 'Tidak'.");
            }
        }
    }

    static void hapusMenu() {
        tampilkanMenu();
        int index = -1;
        while (true) {
            System.out.print("\nMasukkan NOMOR menu yang ingin dihapus (atau ketik '0' untuk batal): ");
            String input = scanner.nextLine();
            if (input.equals("0")) return;

            try {
                index = Integer.parseInt(input) - 1;
                // Validasi input index
                if (index >= 0 && index < jumlahMenu) {
                    break;
                } else {
                    System.out.println(">> Nomor menu di luar daftar! Silakan coba lagi.");
                }
            } catch (NumberFormatException e) {
                System.out.println(">> Harap masukkan angka yang valid!");
            }
        }

        // Loop Konfirmasi
        while (true) {
            System.out.print("Yakin ingin menghapus " + daftarMenu[index].nama + "? (Ya/Tidak): ");
            String konfirmasi = scanner.nextLine();
            
            if (konfirmasi.equalsIgnoreCase("Ya")) {
                // Proses menghapus menu dari Array standar (menggeser index)
                for (int i = index; i < jumlahMenu - 1; i++) {
                    daftarMenu[i] = daftarMenu[i + 1];
                }
                daftarMenu[jumlahMenu - 1] = null; // Kosongkan index terakhir
                jumlahMenu--;
                System.out.println(">> Menu berhasil dihapus.");
                break;
            } else if (konfirmasi.equalsIgnoreCase("Tidak")) {
                System.out.println(">> Penghapusan dibatalkan.");
                break;
            } else {
                System.out.println(">> Input tidak valid. Ketik 'Ya' atau 'Tidak'.");
            }
        }
    }
}