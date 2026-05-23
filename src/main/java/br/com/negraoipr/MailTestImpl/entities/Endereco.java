package br.com.negraoipr.MailTestImpl.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;


@Entity
@Table(name = "endereco")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Endereco implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "contato", nullable = false, unique = true)
    private String contato;

    @Column(name = "logradouro")
    private String logradouro;

    @Column(name = "bairro")
    private String bairro;

    @Column(name = "cidade")
    private String cidade;

    @Column(name = "UF")
    private String uf;

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof Endereco endereco)) return false;

        return getId().equals(endereco.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

}
