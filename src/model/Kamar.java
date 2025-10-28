package model;

public class Kamar {
    protected int nomor;
    protected double harga;
    protected boolean tersedia;

    public Kamar(int nomor, double harga) {
        this.nomor = nomor;
        this.harga = harga;
        this.tersedia = true;
    }

    public double hitungHarga(int malam) {
        return harga * malam;
    }

    public String getInfo() {
        return "Kamar " + nomor + " - Rp" + harga + " (" + (tersedia ? "Tersedia" : "Terisi") + ")";
    }

    public int getNomor() {
        return nomor;
    }

    public double getHarga() {
        return harga;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }
}
