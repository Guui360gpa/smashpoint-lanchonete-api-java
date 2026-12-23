package br.com.lanchonete.smashpoint.service.cliente;

import br.com.lanchonete.smashpoint.dto.responses.ClienteResponseDto;
import br.com.lanchonete.smashpoint.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListarClientes {

    private final ClienteRepository clienteRepository;

    public List<ClienteResponseDto> listar(){
        return clienteRepository.findAll().stream()
                .map(ClienteResponseDto::fromEntity)
                .toList();
    }
}
