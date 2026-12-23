package br.com.lanchonete.smashpoint.service.produto;

import br.com.lanchonete.smashpoint.dto.requests.ProdutoRequestDto;
import br.com.lanchonete.smashpoint.dto.responses.ProdutoResponseDto;
import br.com.lanchonete.smashpoint.exception.ProdutoExistenteNoBancoException;
import br.com.lanchonete.smashpoint.model.Produto;
import br.com.lanchonete.smashpoint.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
@RequiredArgsConstructor
public class CadastrarProduto {

    private final ProdutoRepository produtoRepository;

    public ProdutoResponseDto cadastrar(ProdutoRequestDto dto){

        if (produtoRepository.existsByNome(dto.nome())){
            throw new ProdutoExistenteNoBancoException("Produto existente");
        }

        Produto produto = new Produto(dto.nome(),dto.descricao(),dto.categoria(), dto.preco());
        Produto produtoSalvo = produtoRepository.save(produto);

        return ProdutoResponseDto.fromEntity(produtoSalvo);
    }


}
