package model;

public class Kamar {
    protected int nomor;
    protected double harga;
    protected int jumlahTersedia;
    protected int jumlahTotal;

    public Kamar(int nomor, double harga) {
        this.nomor = nomor;
        this.harga = harga;
        this.jumlahTersedia = 5;
        this.jumlahTotal = 5;
    }

    public Kamar(int nomor, double harga, int jumlahTotal) {
        this.nomor = nomor;
        this.harga = harga;
        this.jumlahTersedia = jumlahTotal;
        this.jumlahTotal = jumlahTotal;
    }

    public double hitungHarga(int malam) {
        return harga * malam;
    }

    public String getInfo() {
        return "Kamar " + nomor + " - Rp" + harga + " (Tersedia: " + jumlahTersedia + "/" + jumlahTotal + ")";
    }

    public int getNomor() {
        return nomor;
    }

    public double getHarga() {
        return harga;
    }

    public int getJumlahTersedia() {
        return jumlahTersedia;
    }

    public void setJumlahTersedia(int jumlahTersedia) {
        this.jumlahTersedia = jumlahTersedia;
    }

    public int getJumlahTotal() {
        return jumlahTotal;
    }

    public void setJumlahTotal(int jumlahTotal) {
        this.jumlahTotal = jumlahTotal;
    }

    public boolean isAvailable() {
        return jumlahTersedia > 0;
    }
}
