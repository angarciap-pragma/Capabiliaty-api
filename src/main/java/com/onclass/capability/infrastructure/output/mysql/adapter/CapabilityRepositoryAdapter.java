package com.onclass.capability.infrastructure.output.mysql.adapter;

import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.infrastructure.output.mysql.entity.CapabilityEntity;
import com.onclass.capability.infrastructure.output.mysql.mapper.CapabilityEntityMapper;
import com.onclass.capability.infrastructure.output.mysql.repository.CapabilityReactiveRepository;
import io.r2dbc.spi.Row; // Importa Row, que representa una fila de resultado SQL en R2DBC.
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient; // Permite ejecutar SQL manual de forma reactiva.
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux; // Representa una secuencia reactiva de muchos elementos.
import reactor.core.publisher.Mono; // Representa una secuencia reactiva de cero o un elemento.

import java.util.Locale;

@Component
@Slf4j
@RequiredArgsConstructor
public class CapabilityRepositoryAdapter implements CapabilityRepositoryPort { // Implementa el puerto del dominio usando MySQL reactivo.

    private static final String ORDER_BY_NAME = "name";
    private static final String ORDER_BY_TECHNOLOGY_COUNT = """ 
            CASE
                WHEN technology_ids IS NULL OR technology_ids = '' THEN 0
                ELSE LENGTH(technology_ids) - LENGTH(REPLACE(technology_ids, ',', '')) + 1
            END
            """; // Calcula cuantas tecnologias hay contando comas dentro del String technology_ids.

    private final CapabilityReactiveRepository capabilityReactiveRepository;
    private final CapabilityEntityMapper capabilityEntityMapper;
    private final DatabaseClient databaseClient;

    @Override
    public Mono<Boolean> existsByNormalizedName(String normalizedName) { // Consulta si ya existe una capacidad con ese nombre normalizado.
        log.debug("Checking capability existence by normalizedName='{}'", normalizedName); // Registra el criterio consultado.
        return capabilityReactiveRepository.existsByNormalizedName(normalizedName.toLowerCase(Locale.ROOT)); // Normaliza a minusculas antes de consultar.
    }

    @Override
    public Mono<Capability> save(Capability capability) { // Persiste una capacidad en la base de datos.
        log.debug("Persisting capability with name='{}'", capability.getName()); // Registra el nombre a guardar.
        return capabilityReactiveRepository.save(capabilityEntityMapper.toEntity(capability)) // Convierte a entidad y guarda en el repositorio.
                .map(capabilityEntityMapper::toDomain) // Convierte la entidad guardada de regreso al dominio.
                .doOnSuccess(saved -> log.info("Capability persisted with id={}", saved.getId())); // Registra el id persistido exitosamente.
    }

    @Override
    public Flux<Capability> findPage(int page, int size, String sortBy, String direction) { // Consulta una pagina de capacidades ya ordenada.
        String orderByClause = resolveOrderBy(sortBy); // Traduce sortBy a una expresion SQL segura.
        String directionClause = resolveDirection(direction); // Traduce direction a ASC o DESC.
        long offset = (long) page * size; // Calcula desde que fila debe comenzar la consulta.

        String sql = """
                SELECT id, name, normalized_name, description, technology_ids
                FROM capabilities
                ORDER BY %s %s, name ASC
                LIMIT :limit OFFSET :offset
                """.formatted(orderByClause, directionClause); // Construye el SQL con orden dinamico controlado y paginacion.

        log.debug( // Registra los parametros usados en la consulta de paginacion.
                "Fetching capability page page={}, size={}, sortBy='{}', direction='{}'",
                page, size, sortBy, direction
        );

        return databaseClient.sql(sql) // Prepara la consulta SQL reactiva.
                .bind("limit", size) // Asigna el valor del parametro :limit.
                .bind("offset", offset) // Asigna el valor del parametro :offset.
                .map((row, metadata) -> capabilityEntityMapper.toDomain(toEntity(row))) // Convierte cada fila SQL en entidad y luego en dominio.
                .all(); // Devuelve todos los resultados como Flux<Capability>.
    }

    @Override
    public Mono<Long> count() { // Cuenta cuantas capacidades existen en total.
        return capabilityReactiveRepository.count(); // Delegada el conteo al repositorio reactivo base.
    }

    @Override
    public Mono<Capability> findById(Long id) {
        return capabilityReactiveRepository.findById(id)
                .map(capabilityEntityMapper::toDomain);
    }

    @Override
    public Flux<Capability> findAll() {
        return capabilityReactiveRepository.findAll()
                .map(capabilityEntityMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return capabilityReactiveRepository.deleteById(id);
    }

    private String resolveOrderBy(String sortBy) { // Convierte el criterio funcional en una expresion SQL permitida.
        return switch (sortBy) { // Evalua el campo de ordenamiento recibido.
            case "technologyCount" -> ORDER_BY_TECHNOLOGY_COUNT; // Ordena por cantidad de tecnologias calculada desde el String.
            case "name" -> ORDER_BY_NAME; // Ordena por la columna name.
            default -> throw new IllegalArgumentException("Unsupported sortBy: " + sortBy); // Rechaza valores no soportados.
        }; // Devuelve la expresion SQL que se usara en ORDER BY.
    }

    private String resolveDirection(String direction) { // Convierte la direccion funcional a una direccion SQL valida.
        return switch (direction.toLowerCase(Locale.ROOT)) { // Normaliza a minusculas antes de evaluar.
            case "asc" -> "ASC"; // Devuelve orden ascendente.
            case "desc" -> "DESC"; // Devuelve orden descendente.
            default -> throw new IllegalArgumentException("Unsupported direction: " + direction); // Rechaza valores no soportados.
        }; // Devuelve ASC o DESC para el ORDER BY.
    }

    private CapabilityEntity toEntity(Row row) { // Convierte una fila SQL cruda en un objeto CapabilityEntity.
        CapabilityEntity entity = new CapabilityEntity(); // Crea una instancia vacia de la entidad.
        entity.setId(row.get("id", Long.class)); // Lee la columna id y la asigna al campo id.
        entity.setName(row.get("name", String.class)); // Lee la columna name y la asigna al campo name.
        entity.setNormalizedName(row.get("normalized_name", String.class)); // Lee la columna normalized_name y la asigna al campo normalizedName.
        entity.setDescription(row.get("description", String.class)); // Lee la columna description y la asigna al campo description.
        entity.setTechnologyIds(row.get("technology_ids", String.class)); // Lee la columna technology_ids y la asigna al campo technologyIds.
        return entity; // Devuelve la entidad ya armada para que luego el mapper la pase a dominio.
    }
}
