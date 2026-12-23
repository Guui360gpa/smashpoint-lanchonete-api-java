package br.com.lanchonete.smashpoint.service.cliente;

import br.com.lanchonete.smashpoint.dto.responses.ClienteResponseDto;
import br.com.lanchonete.smashpoint.exception.ClienteNaoEncontradoException;
import br.com.lanchonete.smashpoint.model.Cliente;
import br.com.lanchonete.smashpoint.repository.ClienteRepository;
import br.com.lanchonete.smashpoint.util.CpfUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BuscarClientePorCpf {

    private final ClienteRepository clienteRepository;

    public ClienteResponseDto buscar(String cpf){
        Cliente cliente = clienteRepository.findByCpf(CpfUtils.normalizar(cpf))
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));

        return ClienteResponseDto.fromEntity(cliente);
    }
}
