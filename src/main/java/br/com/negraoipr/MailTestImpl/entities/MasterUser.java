package br.com.negraoipr.MailTestImpl.entities;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "master_user")
@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
@Builder
public class MasterUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "master_user_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;     // [LEGENDA]: Chave primária utilizando UUID (mais seguro contra ataques de enumeração que o ID sequencial).

    @Column(name = "primeiro_nome", nullable = false, length = 50)
    private String primeiroNome;

    @Column(name = "ultimo_nome", nullable = false, length = 50)
    private String ultimoNome;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Column(name = "data_registro", updatable = false, nullable = false)
    @CreationTimestamp
    private LocalDateTime dataRegistro;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "endereco_id")
    private Endereco endereco;


}
