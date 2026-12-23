package br.com.lanchonete.smashpoint.service.produto;

import br.com.lanchonete.smashpoint.dto.responses.ProdutoResponseDto;
import br.com.lanchonete.smashpoint.model.Status;
import br.com.lanchonete.smashpoint.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ListarProdutosInativos {

    private final ProdutoRepository produtoRepository;

    public List<ProdutoResponseDto> listar (){
        return produtoRepository.findByStatus(Status.DESATIVADO).stream()
                .map(ProdutoResponseDto::fromEntity)
                .toList();
    }
}
