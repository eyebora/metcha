package io.github.eyebora.metcha.api.support.meta;

import java.lang.annotation.Annotation;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;

import io.github.eyebora.metcha.api.support.model.InDto;
import io.github.eyebora.metcha.api.support.model.InSvo;
import io.github.eyebora.metcha.api.support.model.OutDto;
import io.github.eyebora.metcha.api.support.model.OutSvo;

/** 애플리케이션 패키지의 DTO·SVO(최상위 record)와 필드 메타 정보를 모아 둔다. */
@Component
public class MetaRegistry {

	/** 모델 종류. */
	public enum Kind {
		IN_DTO(InDto.class), OUT_DTO(OutDto.class), IN_SVO(InSvo.class), OUT_SVO(OutSvo.class);

		final Class<? extends Annotation> annotation;

		Kind(Class<? extends Annotation> annotation) {
			this.annotation = annotation;
		}

		public boolean isDto() {
			return this == IN_DTO || this == OUT_DTO;
		}
	}

	/** 모델 하나. */
	public record Model(Class<?> type, Kind kind, List<FieldMeta> fields) {

		public String name() {
			return type.getSimpleName();
		}

		/** 프레임워크(support 패키지)가 쓰는 모델인지. 메타 API 목록에서 뺀다. */
		public boolean isFramework() {
			return type.getPackageName().contains(".support.");
		}
	}

	private final Map<String, Model> models;

	public MetaRegistry(BeanFactory beanFactory) {
		this.models = scan(AutoConfigurationPackages.get(beanFactory));
	}

	public List<Model> models() {
		return List.copyOf(models.values());
	}

	public Optional<Model> find(String simpleName) {
		return Optional.ofNullable(models.get(simpleName));
	}

	public Optional<Model> find(Class<?> type) {
		return find(type.getSimpleName()).filter(m -> m.type() == type);
	}

	private static Map<String, Model> scan(List<String> packages) {
		ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false) {
			@Override
			protected boolean isCandidateComponent(AnnotatedBeanDefinition definition) {
				return definition.getMetadata().isIndependent() && !definition.getMetadata().hasEnclosingClass();
			}
		};
		for (Kind kind : Kind.values()) {
			scanner.addIncludeFilter(new AnnotationTypeFilter(kind.annotation, false));
		}
		Map<String, Model> result = new LinkedHashMap<>();
		packages.stream()
			.flatMap(p -> scanner.findCandidateComponents(p).stream())
			.map(d -> ClassUtils.resolveClassName(d.getBeanClassName(), MetaRegistry.class.getClassLoader()))
			.sorted(Comparator.comparing(Class::getSimpleName))
			.forEach(type -> {
				Kind kind = kindOf(type);
				Model previous = result.put(type.getSimpleName(), new Model(type, kind, FieldMeta.of(type)));
				if (previous != null) {
					throw new IllegalStateException("모델 이름이 겹칩니다: " + previous.type() + ", " + type);
				}
			});
		return result;
	}

	private static Kind kindOf(Class<?> type) {
		for (Kind kind : Kind.values()) {
			if (type.isAnnotationPresent(kind.annotation)) {
				return kind;
			}
		}
		throw new IllegalArgumentException(type.getName());
	}
}
