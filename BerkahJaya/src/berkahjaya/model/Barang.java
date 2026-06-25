package berkahjaya.model;

public class Barang {
    private String  idBarang;
    private int     idKategori;
    private String  namaBarang;
    private String  satuan;
    private double  hargaJual;
    private int     stok;
    private String  namaKategori; // join field

    public Barang() {}

    public Barang(String idBarang, int idKategori, String namaBarang,
                  String satuan, double hargaJual, int stok) {
        this.idBarang   = idBarang;
        this.idKategori = idKategori;
        this.namaBarang = namaBarang;
        this.satuan     = satuan;
        this.hargaJual  = hargaJual;
        this.stok       = stok;
    }

    // Getters
    public String getIdBarang()    { return idBarang; }
    public int    getIdKategori()  { return idKategori; }
    public String getNamaBarang()  { return namaBarang; }
    public String getSatuan()      { return satuan; }
    public double getHargaJual()   { return hargaJual; }
    public int    getStok()        { return stok; }
    public String getNamaKategori(){ return namaKategori; }

    // Setters
    public void setIdBarang(String idBarang)      { this.idBarang   = idBarang; }
    public void setIdKategori(int idKategori)     { this.idKategori = idKategori; }
    public void setNamaBarang(String namaBarang)  { this.namaBarang = namaBarang; }
    public void setSatuan(String satuan)          { this.satuan     = satuan; }
    public void setHargaJual(double hargaJual)    { this.hargaJual  = hargaJual; }
    public void setStok(int stok)                 { this.stok       = stok; }
    public void setNamaKategori(String nama)      { this.namaKategori = nama; }

    @Override
    public String toString() { return idBarang + " - " + namaBarang; }
}
