package com.example.ms_campuslab_catalog.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.example.ms_campuslab_catalog.entity.Resource;

@Component
public class KafkaCatalogProducer {

    public static final String TOPIC = "campuslab.catalog.events";
    private static final Logger log = LoggerFactory.getLogger(KafkaCatalogProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaCatalogProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /** Crear o modificar un recurso: publica su estado actual. */
    public void publishUpsert(Resource r) {
        ResourceEventDto event = new ResourceEventDto(
                UUID.randomUUID().toString(),
                "RESOURCE_UPSERT",
                r.getCode(),
                r.getName(),
                r.getCategory() == null ? null : String.valueOf(r.getCategory()),
                r.getStock(),
                r.getIsAvailable(),
                LocalDateTime.now().toString());
        send(r.getCode(), event.toJson());
    }

    /** Eliminar un recurso: un mensaje con valor nulo (tombstone) borra la key al compactar. */
    public void publishDeleted(String code) {
        send(code, null);
    }

    private void send(String key, String value) {
        try {
            kafkaTemplate.send(TOPIC, key, value).whenComplete((result, ex) -> {
                if (ex != null) {
                    log.warn("No se pudo publicar el evento del recurso {}: {}", key, ex.getMessage());
                } else {
                    log.info("Evento publicado: recurso={} partition={} offset={}", key,
                            result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                }
            });
        } catch (Exception e) {
            log.warn("Kafka no disponible, evento del recurso {} no publicado: {}", key, e.getMessage());
        }
    }
}
