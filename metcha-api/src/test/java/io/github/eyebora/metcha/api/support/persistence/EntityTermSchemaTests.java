package io.github.eyebora.metcha.api.support.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.metamodel.mapping.AttributeMapping;
import org.hibernate.persister.entity.EntityPersister;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.util.ReflectionUtils;

import io.github.eyebora.metcha.api.support.meta.Field;
import io.github.eyebora.metcha.api.support.meta.TermSpec;
import jakarta.persistence.EntityManagerFactory;

/**
 * 모든 Entity 필드의 {@code @Field} 용어와 실제 DB 컬럼(Flyway가 만든 스키마)이 정확히 같은지 검사한다.
 *
 * <ul>
 * <li>TEXT, CODE: {@code varchar(용어 길이)}</li>
 * <li>DATE(문자열): {@code varchar(형식 길이)}, LocalDate면 {@code date}</li>
 * <li>NUMBER: {@code numeric(전체, 소수)}. (19,0)은 bigint, (10,0)은 integer, (5,0)은 smallint도 된다.</li>
 * <li>DATETIME: {@code timestamp with time zone}, UUID: {@code uuid}, BOOLEAN: {@code boolean}</li>
 * <li>required = true이면 not null, 아니면 null 허용</li>
 * </ul>
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({ JpaAuditingConfig.class, EntityTermSchemaTests.SystemClock.class })
class EntityTermSchemaTests {

	@TestConfiguration(proxyBeanMethods = false)
	static class SystemClock {

		@Bean
		java.time.Clock clock() {
			return java.time.Clock.systemUTC();
		}
	}

	@Autowired
	EntityManagerFactory emf;

	@Autowired
	JdbcClient jdbc;

	@Test
	void columnsMatchTerms() {
		List<String> problems = new ArrayList<>();
		int checked = 0;
		SessionFactoryImplementor sf = emf.unwrap(SessionFactoryImplementor.class);
		for (var entityType : sf.getMetamodel().getEntities()) {
			Class<?> javaType = entityType.getJavaType();
			EntityPersister persister = sf.getMappingMetamodel().getEntityDescriptor(javaType);
			List<AttributeMapping> attributes = new ArrayList<>();
			for (int i = 0; i < persister.getNumberOfAttributeMappings(); i++) {
				attributes.add(persister.getAttributeMapping(i));
			}
			attributes.add(persister.getIdentifierMapping() instanceof AttributeMapping id ? id : null);
			for (AttributeMapping attribute : attributes) {
				if (attribute == null) {
					continue;
				}
				java.lang.reflect.Field javaField = ReflectionUtils.findField(javaType, attribute.getAttributeName());
				Field meta = (javaField != null) ? javaField.getAnnotation(Field.class) : null;
				if (meta == null) {
					problems.add(javaType.getSimpleName() + "." + attribute.getAttributeName() + ": @Field 없음");
					continue;
				}
				String[] tableAndColumn = new String[2];
				attribute.forEachSelectable((i, s) -> {
					tableAndColumn[0] = s.getContainingTableExpression();
					tableAndColumn[1] = s.getSelectionExpression();
				});
				String where = javaType.getSimpleName() + "." + attribute.getAttributeName() + " (" + tableAndColumn[0] + "."
						+ tableAndColumn[1] + ")";
				String problem = check(meta, javaField.getType(), tableAndColumn[0], tableAndColumn[1]);
				if (problem != null) {
					problems.add(where + ": " + problem);
				}
				checked++;
			}
		}
		assertThat(checked).isPositive();
		assertThat(problems).as("Entity 용어와 DB 컬럼이 다릅니다").isEmpty();
	}

	private String check(Field meta, Class<?> javaType, String table, String column) {
		List<Map<String, Object>> rows = jdbc.sql("""
				select data_type, character_maximum_length, numeric_precision, numeric_scale, is_nullable
				from information_schema.columns
				where lower(table_name) = lower(?) and lower(column_name) = lower(?)""")
			.params(table, column)
			.query()
			.listOfRows();
		if (rows.size() != 1) {
			return "DB 컬럼이 없습니다";
		}
		Map<String, Object> row = rows.get(0);
		String dataType = String.valueOf(row.get("data_type")).toLowerCase(Locale.ROOT);
		Number charLength = (Number) row.get("character_maximum_length");
		Number precision = (Number) row.get("numeric_precision");
		Number scale = (Number) row.get("numeric_scale");
		boolean nullable = "YES".equalsIgnoreCase(String.valueOf(row.get("is_nullable")));

		TermSpec spec = meta.value().spec();
		String expected = switch (spec.type()) {
			case TEXT, CODE -> "character varying(" + spec.length() + ")";
			case DATE -> (javaType == String.class) ? "character varying(" + spec.length() + ")" : "date";
			case NUMBER -> "numeric(" + spec.precision() + "," + spec.scale() + ")";
			case DATETIME -> "timestamp with time zone";
			case UUID -> "uuid";
			case BOOLEAN -> "boolean";
		};
		String actual = switch (dataType) {
			case "character varying" -> dataType + "(" + charLength + ")";
			case "numeric", "decimal" -> "numeric(" + precision + "," + scale + ")";
			case "bigint" -> "numeric(19,0)";
			case "integer" -> "numeric(10,0)";
			case "smallint" -> "numeric(5,0)";
			default -> dataType;
		};
		if (!expected.equals(actual)) {
			return "용어 " + meta.value() + "는 " + expected + "인데 DB는 " + row.get("data_type")
					+ (charLength != null ? "(" + charLength + ")" : "");
		}
		if (meta.required() == nullable) {
			return meta.required() ? "required인데 DB가 null을 허용합니다" : "required가 아닌데 DB가 not null입니다";
		}
		return null;
	}
}
