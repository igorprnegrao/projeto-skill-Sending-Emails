package br.com.negraoipr.MailTestImpl.entities;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "funcionario")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Funcionario {

    @Id
    @Column(name = "funcionario_id")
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_user_id", nullable = false)
    private MasterUser masterUser;

}
