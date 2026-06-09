package com.clawx.bridge.security.desensitize;

import com.clawx.bridge.security.context.UserContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * 针对 AI_AGENT 角色，利用 Jackson 树模型动态裁剪敏感字段。
 */
@Service
public class JsonDesensitizationService {

    /** 默认敏感 Key（可在管理后台按列扩展） */
    public static final Set<String> DEFAULT_SENSITIVE_KEYS = Set.of(
            "password", "secret", "amount_hidden", "id_card", "phone", "token", "apiKey"
    );

    private final ObjectMapper objectMapper;

    public JsonDesensitizationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 若当前角色为 AI_AGENT，则对结果做脱敏；否则原样返回。
     */
    public Object desensitizeIfNeeded(Object payload) {
        if (!UserContext.isAiAgent()) {
            return payload;
        }
        JsonNode tree = objectMapper.valueToTree(payload);
        JsonNode sanitized = sanitizeNode(tree, DEFAULT_SENSITIVE_KEYS);
        return objectMapper.convertValue(sanitized, Object.class);
    }

    public JsonNode sanitizeNode(JsonNode node, Set<String> sensitiveKeys) {
        if (node == null || node.isNull()) {
            return node;
        }
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                if (sensitiveKeys.contains(entry.getKey())) {
                    fields.remove();
                } else {
                    objectNode.set(entry.getKey(), sanitizeNode(entry.getValue(), sensitiveKeys));
                }
            }
            return objectNode;
        }
        if (node.isArray()) {
            ArrayNode arrayNode = (ArrayNode) node;
            for (int i = 0; i < arrayNode.size(); i++) {
                arrayNode.set(i, sanitizeNode(arrayNode.get(i), sensitiveKeys));
            }
            return arrayNode;
        }
        return node;
    }
}
