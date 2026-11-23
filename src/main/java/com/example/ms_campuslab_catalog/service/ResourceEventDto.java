package com.example.ms_campuslab_catalog.service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Evento de recurso del tópico campuslab.catalog.events (compactado).
 * La key es el código del recurso; un mensaje con valor nulo (tombstone) significa que el recurso fue eliminado.
 */
public record ResourceEventDto(
        String eventId,
        String type,
        String code,
        String name,
        String category,
        Integer stock,
        Boolean isAvailable,
        String occurredAt) {

    public String toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("eventId", eventId);
        m.put("type", type);
        m.put("code", code);
        m.put("name", name);
        m.put("category", category);
        m.put("stock", stock);
        m.put("isAvailable", isAvailable);
        m.put("occurredAt", occurredAt);
        return JsonUtil.toJson(m);
    }

    public static ResourceEventDto fromJson(String json) {
        if (json == null) {
            throw new IllegalArgumentException("El evento de recurso viene vacío");
        }
        Map<String, Object> m;
        try {
            m = JsonUtil.parse(json);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("El evento no es JSON válido: " + e.getMessage());
        }
        Object stock = m.get("stock");
        Object avail = m.get("isAvailable");
        ResourceEventDto dto = new ResourceEventDto(s(m, "eventId"), s(m, "type"), s(m, "code"), s(m, "name"),
                s(m, "category"),
                stock instanceof Number n ? Integer.valueOf(n.intValue()) : null,
                avail instanceof Boolean b ? b : null,
                s(m, "occurredAt"));
        if (dto.code() == null) {
            throw new IllegalArgumentException("Al evento de recurso le falta code");
        }
        return dto;
    }

    private static String s(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : String.valueOf(v);
    }
}
