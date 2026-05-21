package com.ecm.clot_api.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductTypeSchemaInitializer {

    private final JdbcTemplate jdbcTemplate;

    @EventListener(ApplicationReadyEvent.class)
    public void ensureProductTypeSchema() {
        ensureProductTypesTable();
        migrateLegacyGenderData();
    }

    private void ensureProductTypesTable() {
        try {
            Boolean productsTableExists = jdbcTemplate.queryForObject(
                    """
                            SELECT EXISTS (
                                SELECT 1
                                FROM information_schema.tables
                                WHERE table_schema = 'public'
                                  AND table_name = 'products'
                            )
                            """,
                    Boolean.class
            );

            if (!Boolean.TRUE.equals(productsTableExists)) {
                log.warn("products table not found; skipping product_types initialization");
                return;
            }

            jdbcTemplate.execute(
                    """
                            CREATE TABLE IF NOT EXISTS product_types (
                                product_id BIGINT NOT NULL,
                                product_type VARCHAR(10) NOT NULL,
                                PRIMARY KEY (product_id, product_type),
                                CONSTRAINT fk_product_types_product
                                    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
                            )
                            """
            );
            jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_product_types_type ON product_types(product_type)");
        } catch (Exception ex) {
            log.warn("Could not ensure product_types table: {}", ex.getMessage());
        }
    }

    private void migrateLegacyGenderData() {
        try {
            Boolean genderColumnExists = jdbcTemplate.queryForObject(
                    """
                            SELECT EXISTS (
                                SELECT 1
                                FROM information_schema.columns
                                WHERE table_schema = 'public'
                                  AND table_name = 'products'
                                  AND column_name = 'gender'
                            )
                            """,
                    Boolean.class
            );

            if (!Boolean.TRUE.equals(genderColumnExists)) {
                return;
            }

            jdbcTemplate.execute(
                    """
                            INSERT INTO product_types (product_id, product_type)
                            SELECT normalized.product_id, normalized.product_type
                            FROM (
                                SELECT
                                    p.product_id,
                                    CASE LOWER(TRIM(p.gender))
                                        WHEN 'male' THEN 'men'
                                        WHEN 'men' THEN 'men'
                                        WHEN 'female' THEN 'women'
                                        WHEN 'women' THEN 'women'
                                        WHEN 'kids' THEN 'kids'
                                        ELSE NULL
                                    END AS product_type
                                FROM products p
                                WHERE p.gender IS NOT NULL
                                  AND TRIM(p.gender) <> ''
                            ) normalized
                            WHERE normalized.product_type IS NOT NULL
                            ON CONFLICT DO NOTHING
                            """
            );
        } catch (Exception ex) {
            log.warn("Could not migrate legacy products.gender into product_types: {}", ex.getMessage());
        }
    }
}
