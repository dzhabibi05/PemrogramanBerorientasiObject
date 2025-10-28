package model;
import java.util.ArrayList;

public class Hotel {
    private ArrayList<Kamar> daftarKamar = new ArrayList<>();

    public void tambahKamar(Kamar kamar) {
        daftarKamar.add(kamar);
    }

    public ArrayList<Kamar> getDaftarKamar() {
        return daftarKamar;
    }
}
