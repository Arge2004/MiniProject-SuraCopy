package com.sura.client_service.service;

import com.sura.client_service.config.RabbitMQConfig;
import com.sura.client_service.dto.ClienteRegistroDTO;
import com.sura.client_service.entity.Cliente;
import com.sura.events.ClienteRegistradoEvent;
import com.sura.client_service.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public Cliente registrarCliente(ClienteRegistroDTO dto) {
        log.info("Iniciando registro de cliente con documento: {}", dto.documento());

        // Validar que no exista un cliente con el mismo documento
        if (clienteRepository.existsByDocumento(dto.documento())) {
            throw new RuntimeException("Ya existe un cliente con el documento: " + dto.documento());
        }

        // Validar que no exista un cliente con el mismo email
        if (clienteRepository.existsByEmail(dto.email())) {
            throw new RuntimeException("Ya existe un cliente con el email: " + dto.email());
        }

        // Mapear DTO a entidad
        Cliente cliente = new Cliente();
        cliente.setNombre(dto.nombre());
        cliente.setDocumento(dto.documento());
        cliente.setEmail(dto.email());
        cliente.setTelefono(dto.telefono());
        cliente.setEstado("INGRESADO");

        // Guardar cliente
        Cliente clienteGuardado = clienteRepository.save(cliente);
        log.info("Cliente guardado exitosamente con ID: {}", clienteGuardado.getId());

        // Crear y publicar evento
        ClienteRegistradoEvent evento = new ClienteRegistradoEvent(
            clienteGuardado.getId(),
            clienteGuardado.getNombre(),
            clienteGuardado.getDocumento(),
            clienteGuardado.getEmail(),
            clienteGuardado.getFechaCreacion()
        );

        try {
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.CLIENT_EVENTS_EXCHANGE,
                "cliente.registrado",
                evento
            );
            log.info("Evento ClienteRegistrado publicado exitosamente para cliente ID: {}",
                    clienteGuardado.getId());
        } catch (Exception e) {
            log.error("Error al publicar evento para cliente ID: {}", clienteGuardado.getId(), e);
            // En un escenario real, aquí podrías decidir si hacer rollback o no
            // Por ahora, solo logueamos el error pero no fallamos la transacción
        }

        return clienteGuardado;
    }

    @Transactional(readOnly = true)
    public Cliente obtenerClientePorId(UUID id) {
        log.info("Buscando cliente con ID: {}", id);

        return clienteRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    }
}
