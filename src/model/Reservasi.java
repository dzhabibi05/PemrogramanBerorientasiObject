package model;

public class Reservasi {
    private Tamu tamu;
    private Kamar kamar;
    private int lama;

    public Reservasi(Tamu tamu, Kamar kamar, int lama) {
        this.tamu = tamu;
        this.kamar = kamar;
        this.lama = lama;
        // Kurangi jumlah kamar tersedia
        kamar.setJumlahTersedia(kamar.getJumlahTersedia() - 1);
    }

    public double totalBayar() {
        return kamar.hitungHarga(lama);
    }

    public String getDetail() {
        return "Tamu: " + tamu.getNama() +
                "\nKamar: " + kamar.getNomor() +
                "\nLama: " + lama + " malam" +
                "\nTotal Bayar: Rp" + totalBayar();
    }
}
