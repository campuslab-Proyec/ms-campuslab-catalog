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

    /** Compactado: Kafka conserva solo el último mensaje de cada key (el stock actual de cada recurso). */
    @Bean
    public NewTopic catalogEvents() {
        return TopicBuilder.name("campuslab.catalog.events")
                .partitions(3).replicas(3)
                .compact()
                .config("min.insync.replicas", "2")
                .build();
    }

    @Bean
    public NewTopic catalogEventsDlt() {
        return TopicBuilder.name("campuslab.catalog.events.DLT")
                .partitions(3).replicas(3)
                .config("min.insync.replicas", "2")
                .build();
    }
}
