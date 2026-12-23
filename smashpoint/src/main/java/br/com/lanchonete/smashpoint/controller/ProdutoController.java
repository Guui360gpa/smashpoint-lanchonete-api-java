package br.com.lanchonete.smashpoint.controller;

import br.com.lanchonete.smashpoint.dto.requests.ProdutoRequestDto;
import br.com.lanchonete.smashpoint.dto.responses.ProdutoResponseDto;
import br.com.lanchonete.smashpoint.service.produto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController{

    private final CadastrarProduto cadastrarProduto;
    private final ListarProdutosAtivos listarProdutosAtivos;
    private final ListarProdutosInativos listarProdutosInativos;
    private final BuscarProdutoPorId buscarProdutoPorId;
    private final BuscarProdutoPorNome buscarProdutoPorNome;
    private final DesativarProduto desativarProduto;
    private final AtivarProduto ativarProduto;

    @PostMapping
    public ResponseEntity<ProdutoResponseDto> cadastro(@Valid @RequestBody ProdutoRequestDto dto){
        ProdutoResponseDto produtoResponse = cadastrarProduto.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDto> busca(@PathVariable Long id){
        ProdutoResponseDto produtoResponse = buscarProdutoPorId.buscar(id);
        return ResponseEntity.ok(produtoResponse);
    }

    @GetMapping
    public ResponseEntity<ProdutoResponseDto> buscaPorNome(@RequestParam String nome){
        ProdutoResponseDto produtoResponse = buscarProdutoPorNome.buscar(nome);
        return ResponseEntity.ok(produtoResponse);
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<ProdutoResponseDto>> listaAtivo(){
        List<ProdutoResponseDto> produtoResponses = listarProdutosAtivos.listar();
        return ResponseEntity.ok(produtoResponses);
    }

    @GetMapping("/inativos")
    public ResponseEntity<List<ProdutoResponseDto>> listaInativo(){
        List<ProdutoResponseDto> produtoResponses = listarProdutosInativos.listar();
        return ResponseEntity.ok(produtoResponses);
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<ProdutoResponseDto> desativa(@PathVariable Long id){
        ProdutoResponseDto produtoResponse = desativarProduto.desativar(id);
        return ResponseEntity.ok(produtoResponse);
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<ProdutoResponseDto> ativa(@PathVariable Long id){
        ProdutoResponseDto produtoResponse = ativarProduto.ativar(id);
        return ResponseEntity.ok(produtoResponse);
    }
}
