package br.ufes.inf.dwws.medhub.patient.domain;

import br.ufes.inf.labes.jbutler.ejb.persistence.PersistentObjectSupport;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import br.ufes.inf.dwws.medhub.validation.CPF;
import jakarta.validation.constraints.Email;

import java.time.LocalDate;

@Entity
@Table(name = "Patients")
public class Patient extends PersistentObjectSupport {

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false)
    private String name;

    @NotBlank
    @CPF
    @Size(max = 14)  // Formato: 000.000.000-00
    @Column(nullable = false, unique = true)
    private String cpf;
    // teste: 529.982.247-25

    @NotBlank
    @Email
    @Size(max = 150)
    @Column(nullable = false)
    private String email;

    @NotNull
    @Past
    @Column(nullable = false)
    private LocalDate birthDate;

    @Size(max = 20)
    private String phone;

    @Size(max = 9)
    private String cep;

    @Size(max = 200)
    private String street;

    @Size(max = 100)
    private String neighborhood;

    @Size(max = 100)
    private String city;

    @Size(max = 2)
    private String state;

    public Patient() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getEmail() { return email; }
    public void setEmail(String email) {this.email = email; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getNeighborhood() { return neighborhood; }
    public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    @Override
    public String toString() {
        return name + " (CPF: " + cpf + ")";
    }
}
