package berkahjaya.model;

import java.util.Date;

public class Penjualan {
    private int    idJual;
    private Date   tglTransaksi;
    private String idCustomer;
    private String idBarang;
    private int    jumlahBeli;
    private double totalBayar;
    private int    idUser;

    // Join fields untuk laporan
    private String namaCustomer;
    private String namaBarang;
    private String namaUser;
    private double hargaJual;

    public Penjualan() {}

    public Penjualan(Date tglTransaksi, String idCustomer, String idBarang,
                     int jumlahBeli, double totalBayar, int idUser) {
        this.tglTransaksi = tglTransaksi;
        this.idCustomer   = idCustomer;
        this.idBarang     = idBarang;
        this.jumlahBeli   = jumlahBeli;
        this.totalBayar   = totalBayar;
        this.idUser       = idUser;
    }

    public int    getIdJual()       { return idJual; }
    public Date   getTglTransaksi() { return tglTransaksi; }
    public String getIdCustomer()   { return idCustomer; }
    public String getIdBarang()     { return idBarang; }
    public int    getJumlahBeli()   { return jumlahBeli; }
    public double getTotalBayar()   { return totalBayar; }
    public int    getIdUser()       { return idUser; }
    public String getNamaCustomer() { return namaCustomer; }
    public String getNamaBarang()   { return namaBarang; }
    public String getNamaUser()     { return namaUser; }
    public double getHargaJual()    { return hargaJual; }

    public void setIdJual(int idJual)             { this.idJual       = idJual; }
    public void setTglTransaksi(Date tgl)         { this.tglTransaksi = tgl; }
    public void setIdCustomer(String idCustomer)  { this.idCustomer   = idCustomer; }
    public void setIdBarang(String idBarang)      { this.idBarang     = idBarang; }
    public void setJumlahBeli(int jumlahBeli)     { this.jumlahBeli   = jumlahBeli; }
    public void setTotalBayar(double totalBayar)  { this.totalBayar   = totalBayar; }
    public void setIdUser(int idUser)             { this.idUser       = idUser; }
    public void setNamaCustomer(String nama)      { this.namaCustomer = nama; }
    public void setNamaBarang(String nama)        { this.namaBarang   = nama; }
    public void setNamaUser(String nama)          { this.namaUser     = nama; }
    public void setHargaJual(double harga)        { this.hargaJual    = harga; }
}
