package br.com.lanchonete.smashpoint.service.cliente;

import br.com.lanchonete.smashpoint.dto.requests.ClienteRequestDto;
import br.com.lanchonete.smashpoint.dto.responses.ClienteResponseDto;
import br.com.lanchonete.smashpoint.exception.ClienteExistenteNoBancoException;
import br.com.lanchonete.smashpoint.model.Cliente;
import br.com.lanchonete.smashpoint.repository.ClienteRepository;
import br.com.lanchonete.smashpoint.util.CpfUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class CadastrarCliente {

    private final ClienteRepository clienteRepository;

    public ClienteResponseDto cadastrar(ClienteRequestDto dto){
        String cpf = CpfUtils.normalizar(dto.cpf());

        if (clienteRepository.existsByCpf(cpf)){
            throw new ClienteExistenteNoBancoException("Cliente existente");
        }

        Cliente cliente = (dto.nome() == null || dto.nome().isBlank())
                ? new Cliente(cpf)
                : new Cliente(dto.nome(), cpf);
        Cliente clienteSalvo = clienteRepository.save(cliente);

        return ClienteResponseDto.fromEntity(clienteSalvo);
    }
}
