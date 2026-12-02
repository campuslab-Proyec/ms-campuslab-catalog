package com.example.ms_campuslab_catalog.Config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Topics como código: Spring los crea al arrancar si no existen (no modifica los que ya existen).
 * 3 particiones = hasta 3 consumidores del mismo grupo en paralelo; 3 réplicas con min.insync.replicas=2
 * tolera la caída de 1 broker sin perder mensajes ni dejar de aceptar escrituras.
 */
@Configuration
public class KafkaTopicConfig {

    /**
     * Compactado puro, sin retención por tiempo: Kafka conserva solo el último mensaje
     * de cada key (el stock actual de cada recurso), y ese último valor no caduca nunca.
     * Por eso no se añade la política 'delete': borraría el estado actual de un recurso
     * que lleve mucho tiempo sin cambios.
     */
    @Bean
    public NewTopic catalogEvents() {
        return TopicBuilder.name("campuslab.catalog.events")
                .partitions(3).replicas(3)
                .compact()
                .config("min.insync.replicas", "2")
                .build();
    }

    /**
     * El DLT sí es un log por tiempo: 14 días para poder revisar los mensajes
     * fallidos sin que el topic crezca sin límite.
     */
    @Bean
    public NewTopic catalogEventsDlt() {
        return TopicBuilder.name("campuslab.catalog.events.DLT")
                .partitions(3).replicas(3)
                .config("retention.ms", String.valueOf(14L * 24 * 60 * 60 * 1000))
                .config("min.insync.replicas", "2")
                .build();
    }
}
