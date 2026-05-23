package br.com.negraoipr.MailTestImpl.repositories;

import br.com.negraoipr.MailTestImpl.entities.MasterUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface MasterUserRepository extends JpaRepository<MasterUser, UUID> {

    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END " +
            "FROM MasterUser m JOIN m.endereco e " +
            "WHERE e.contato = :contato")
    boolean existsByEnderecoContato(@Param("contato") String contato);
}
