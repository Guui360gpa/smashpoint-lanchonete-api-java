package br.com.lanchonete.smashpoint.repository;

import br.com.lanchonete.smashpoint.model.Pedido;
import br.com.lanchonete.smashpoint.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido,Long> {

    List<Pedido> findByStatus(Status status);

    boolean existsByClienteCpfAndStatus(String cpf, Status status);

    // intervalo semiaberto [inicio, fim): inclui o início e exclui o fim
    @Query("SELECT p FROM Pedido p WHERE p.status = :status AND p.dataDesativacao >= :inicio AND p.dataDesativacao < :fim")
    List<Pedido> findByStatusAndDataDesativacaoNoPeriodo(
            @Param("status") Status status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}
