package br.com.negraoipr.MailTestImpl.repositories;

import br.com.negraoipr.MailTestImpl.entities.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface FuncionarioRepository extends JpaRepository<Funcionario, UUID> {

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END " +
            "FROM Funcionario f JOIN f.endereco e " +
            "WHERE e.contato = :contato")
    boolean existsByEnderecoContato(@Param("contato") String contato);

    List<Funcionario> findAllByMasterUserId(UUID masterUserId);
}
