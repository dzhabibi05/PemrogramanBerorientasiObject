package model;

public class KamarDeluxe extends Kamar {
    public KamarDeluxe(int nomor) {
        super(nomor, 500000);
    }

    @Override
    public double hitungHarga(int malam) {
        return (harga * malam) * 0.9; // diskon 10%
    }
}
