package br.com.lanchonete.smashpoint.repository;

import br.com.lanchonete.smashpoint.model.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido,Long> {

    List<ItemPedido> findByPedidoId(Long idPedido);

}
