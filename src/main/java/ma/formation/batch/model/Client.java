package ma.formation.batch.model;

public class Client {
    private Integer id;
    private String nom;
    private String email;
    private Integer age;

    public Client() {}

    public Client(Integer id, String nom, String email, Integer age) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.age = age;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    @Override
    public String toString() {
        return id + " - " + nom + " - " + email + " - " + age;
    }
}
