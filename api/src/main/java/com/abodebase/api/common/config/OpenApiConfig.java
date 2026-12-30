package com.abodebase.api.common.config;

import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tidies the OpenAPI document for types with subtypes chosen by a "type"
 * field, such as BlockRequest (ADR-0017).
 *
 * springdoc describes the parent as "one of" its subtypes, and each subtype as
 * "the parent plus its own fields". That loop makes openapi-typescript give up
 * and accept any value. This turns each subtype into a complete shape of its
 * own (the parent's fields, its own fields, and "type" fixed to its name), and
 * leaves the parent as only the choice between them. The website then gets a
 * union it can narrow by "type". Records that implement an interface (such as
 * PublishedBlock) have no "type" field of their own, so it is added the same way.
 *
 * It also mends fields that hold another object or null, such as an image
 * block's image before a file is chosen (see nullableReferences).
 */
@Configuration
public class OpenApiConfig {

    private static final String REF_PREFIX = "#/components/schemas/";

    // swagger-models hands out its schema map with raw types.
    @Bean
    @SuppressWarnings("rawtypes")
    public OpenApiCustomizer flattenSubtypes() {
        return openApi -> {
            if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
                return;
            }
            Map<String, Schema> schemas = openApi.getComponents().getSchemas();

            for (Schema<?> parent : new ArrayList<>(schemas.values())) {
                if (parent.getDiscriminator() == null
                    || parent.getDiscriminator().getMapping() == null
                    || parent.getOneOf() == null) {
                    continue;
                }
                flatten(parent, schemas);
            }
        };
    }

    /**
     * springdoc writes a field marked nullable that holds another schema as
     * "type": "null" beside the "$ref", which says the field is always null.
     * OpenAPI 3.1 says "this object or null" as a oneOf of the two, so the
     * website's type becomes ImageResponse | null.
     */
    @Bean
    @SuppressWarnings({"rawtypes", "unchecked"})
    public OpenApiCustomizer nullableReferences() {
        return openApi -> {
            if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
                return;
            }
            for (Schema<?> schema : openApi.getComponents().getSchemas().values()) {
                Map<String, Schema> fields = schema.getProperties();
                if (fields == null) {
                    continue;
                }
                for (Map.Entry<String, Schema> field : fields.entrySet()) {
                    Schema value = field.getValue();
                    if (value.get$ref() == null
                        || value.getTypes() == null
                        || !value.getTypes().contains("null")) {
                        continue;
                    }
                    Schema reference = new Schema<>().specVersion(value.getSpecVersion());
                    reference.set$ref(value.get$ref());
                    Schema nothing = new Schema<>()
                        .specVersion(value.getSpecVersion())
                        .types(new LinkedHashSet<>(Set.of("null")));
                    Schema either = new Schema<>().specVersion(value.getSpecVersion());
                    either.setOneOf(List.of(reference, nothing));
                    field.setValue(either);
                }
            }
        };
    }

    // ============================================
    // Helpers
    // ============================================

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void flatten(Schema<?> parent, Map<String, Schema> schemas) {
        String typeField = parent.getDiscriminator().getPropertyName();
        Map<String, Schema> parentFields =
            parent.getProperties() == null ? Map.of() : parent.getProperties();
        List<String> parentRequired =
            parent.getRequired() == null ? List.of() : parent.getRequired();

        for (Map.Entry<String, String> entry : parent.getDiscriminator().getMapping().entrySet()) {
            String typeName = entry.getKey();
            String childName = entry.getValue().substring(REF_PREFIX.length());
            Schema child = schemas.get(childName);
            if (child == null) {
                continue;
            }

            // A subtype of a class is "the parent plus its own part" (allOf); a
            // record implementing an interface is already a shape of its own.
            Schema own = child;
            if (child.getAllOf() != null) {
                own = null;
                for (Object part : child.getAllOf()) {
                    if (((Schema) part).get$ref() == null) {
                        own = (Schema) part;
                    }
                }
                if (own == null) {
                    continue;
                }
            }

            Map<String, Schema> fields = new LinkedHashMap<>(parentFields);
            if (own.getProperties() != null) {
                fields.putAll(own.getProperties());
            }
            Schema fixedType = new Schema<>()
                .specVersion(own.getSpecVersion())
                .types(new LinkedHashSet<>(Set.of("string")));
            fixedType.setEnum(List.of(typeName));
            fields.put(typeField, fixedType);

            Set<String> required = new LinkedHashSet<>(parentRequired);
            if (child.getRequired() != null) {
                required.addAll(child.getRequired());
            }
            if (own.getRequired() != null) {
                required.addAll(own.getRequired());
            }
            required.add(typeField);

            own.setProperties(fields);
            own.setRequired(new ArrayList<>(required));
            own.types(new LinkedHashSet<>(Set.of("object")));
            schemas.put(childName, own);
        }

        // The parent is now only the choice between its subtypes.
        parent.setProperties(null);
        parent.setRequired(null);
        parent.setTypes(null);
        parent.setType(null);
    }
}
