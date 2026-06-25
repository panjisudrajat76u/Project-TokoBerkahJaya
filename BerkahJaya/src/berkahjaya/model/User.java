package berkahjaya.model;

public class User {
    private int    idUser;
    private String username;
    private String password;
    private String namaLengkap;
    private String level;

    public User() {}

    public User(int idUser, String username, String namaLengkap, String level) {
        this.idUser      = idUser;
        this.username    = username;
        this.namaLengkap = namaLengkap;
        this.level       = level;
    }

    public int    getIdUser()      { return idUser; }
    public String getUsername()    { return username; }
    public String getPassword()    { return password; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getLevel()       { return level; }

    public void setIdUser(int idUser)           { this.idUser      = idUser; }
    public void setUsername(String username)    { this.username    = username; }
    public void setPassword(String password)    { this.password    = password; }
    public void setNamaLengkap(String nama)     { this.namaLengkap = nama; }
    public void setLevel(String level)          { this.level       = level; }
}
