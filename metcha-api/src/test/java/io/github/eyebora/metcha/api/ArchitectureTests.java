package io.github.eyebora.metcha.api;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import io.github.eyebora.metcha.api.support.model.InDto;
import io.github.eyebora.metcha.api.support.model.InSvo;
import io.github.eyebora.metcha.api.support.model.OutDto;
import io.github.eyebora.metcha.api.support.model.OutSvo;
import io.github.eyebora.metcha.api.support.persistence.BaseEntity;
import io.github.eyebora.metcha.api.support.version.ApiController;

/**
 * 계층과 DTO/SVO 규칙을 검사한다. 규칙 설명은 README.md의 "계층 구조와 DTO·SVO 규칙"을 본다.
 *
 * <pre>
 * Controller ─ InDto.toSvo() ─▶ Service(InSvo) ─▶ OutSvo ─ OutDto.from() ─▶ 응답
 *                                    └ ServiceImpl ─▶ Dao ─▶ Entity
 * </pre>
 */
@AnalyzeClasses(packages = "io.github.eyebora.metcha.api", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTests {

	static final String BASE_PACKAGE = "io.github.eyebora.metcha.api";

	static final List<Class<? extends Annotation>> MODELS = List.of(InDto.class, OutDto.class, InSvo.class, OutSvo.class);

	// --- 모델 타입: 애너테이션 ↔ 이름 ↔ record ---

	@ArchTest
	static final ArchRule inDtoNaming = modelRule(InDto.class, ".*InDto(V\\d+)?");

	@ArchTest
	static final ArchRule outDtoNaming = modelRule(OutDto.class, ".*OutDto(V\\d+)?");

	@ArchTest
	static final ArchRule inSvoNaming = modelRule(InSvo.class, ".*InSvo");

	@ArchTest
	static final ArchRule outSvoNaming = modelRule(OutSvo.class, ".*OutSvo");

	@ArchTest
	static final ArchRule namedModelsAreAnnotated = classes()
		.that().haveNameMatching(".*\\.[^.$]*((InDto|OutDto)(V\\d+)?|InSvo|OutSvo)")
		.and().areNotAnnotations()
		.should(beAnnotatedWithMatchingModelAnnotation())
		.because("이름이 InDto/OutDto/InSvo/OutSvo로 끝나면 같은 이름의 애너테이션을 붙인다");

	// --- 의존 방향 ---

	@ArchTest
	static final ArchRule svoDoesNotDependOnWeb = noClasses()
		.that().areAnnotatedWith(InSvo.class).or().areAnnotatedWith(OutSvo.class)
		.should().dependOnClassesThat().areAnnotatedWith(InDto.class)
		.orShould().dependOnClassesThat().areAnnotatedWith(OutDto.class)
		.orShould().dependOnClassesThat().resideInAnyPackage("org.springframework.web..", "jakarta.servlet..")
		.because("SVO는 API 버전과 웹 계층을 몰라야 한다");

	@ArchTest
	static final ArchRule serviceDoesNotDependOnDto = noClasses()
		.that().haveSimpleNameEndingWith("Service").or().haveSimpleNameEndingWith("ServiceImpl")
		.should().dependOnClassesThat().areAnnotatedWith(InDto.class)
		.orShould().dependOnClassesThat().areAnnotatedWith(OutDto.class)
		.because("Service는 InSvo를 받고 OutSvo를 돌려준다");

	// --- Controller ---

	@ArchTest
	static final ArchRule controllerSignatures = methods()
		.that().areDeclaredInClassesThat().areAnnotatedWith(ApiController.class)
		.and().areMetaAnnotatedWith(RequestMapping.class)
		.should(useProjectTypes(InDto.class, OutDto.class))
		.because("컨트롤러는 InDto로 받고 OutDto로 돌려준다");

	// --- Service ---

	@ArchTest
	static final ArchRule servicesAreInterfaces = classes()
		.that().haveSimpleNameEndingWith("Service").and().resideInAPackage(BASE_PACKAGE + "..")
		.should().beInterfaces()
		.because("Service는 인터페이스, 구현은 ServiceImpl이다");

	@ArchTest
	static final ArchRule serviceImpls = classes()
		.that().haveSimpleNameEndingWith("ServiceImpl")
		.should().beAnnotatedWith(Service.class)
		.andShould(implementTheirServiceInterface());

	@ArchTest
	static final ArchRule serviceSignatures = methods()
		.that().areDeclaredInClassesThat().haveSimpleNameEndingWith("Service")
		.and().areDeclaredInClassesThat().areInterfaces()
		.should(useProjectTypes(InSvo.class, OutSvo.class))
		.because("Service는 InSvo를 받고 OutSvo를 돌려준다");

	// --- Entity, Dao ---

	@ArchTest
	static final ArchRule entities = classes()
		.that().areAnnotatedWith(jakarta.persistence.Entity.class)
		.should().haveSimpleNameEndingWith("Entity")
		.andShould().beAssignableTo(BaseEntity.class)
		.because("JPA Entity는 BaseEntity(UUIDv7 PK)를 상속한 {리소스}Entity 이름의 일반 클래스다");

	@ArchTest
	static final ArchRule entitiesHideDeletedRows = classes()
		.that().areAnnotatedWith(jakarta.persistence.Entity.class)
		.should(haveNotDeletedRestriction())
		.because("논리 삭제된 행은 조회에서 빠져야 한다: @SQLRestriction(BaseEntity.NOT_DELETED)");

	@ArchTest
	static final ArchRule noPhysicalDelete = noClasses()
		.that().resideInAPackage(BASE_PACKAGE + "..")
		.should().callMethodWhere(new com.tngtech.archunit.base.DescribedPredicate<>("Repository delete*") {
			@Override
			public boolean test(com.tngtech.archunit.core.domain.JavaMethodCall call) {
				return call.getName().startsWith("delete")
						&& call.getTargetOwner().isAssignableTo(Repository.class);
			}
		})
		.because("삭제는 entity.delete()로 하는 논리 삭제다. DAO의 delete*는 행을 물리적으로 지운다");

	@ArchTest
	static final ArchRule namedEntitiesAreEntities = classes()
		.that().haveSimpleNameEndingWith("Entity").and().resideInAPackage(BASE_PACKAGE + "..")
		.and().areNotAnnotatedWith(jakarta.persistence.MappedSuperclass.class)
		.should().beAnnotatedWith(jakarta.persistence.Entity.class);

	@ArchTest
	static final ArchRule daos = classes()
		.that().haveSimpleNameEndingWith("Dao").and().resideInAPackage(BASE_PACKAGE + "..")
		.should().beInterfaces()
		.andShould().beAssignableTo(Repository.class)
		.because("Dao는 Spring Data 리포지토리 인터페이스다");

	@ArchTest
	static final ArchRule daoOnlyUsedByServiceImpl = classes()
		.that().haveSimpleNameEndingWith("Dao").and().resideInAPackage(BASE_PACKAGE + "..")
		.should().onlyHaveDependentClassesThat().haveSimpleNameEndingWith("ServiceImpl")
		.because("Dao는 ServiceImpl만 호출한다");

	@ArchTest
	static final ArchRule modelsDoNotDependOnPersistence = noClasses()
		.that().areAnnotatedWith(InDto.class).or().areAnnotatedWith(OutDto.class)
		.or().areAnnotatedWith(InSvo.class).or().areAnnotatedWith(OutSvo.class)
		.or().areAnnotatedWith(ApiController.class)
		.should().dependOnClassesThat().areAnnotatedWith(jakarta.persistence.Entity.class)
		.orShould().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..", "org.springframework.data..")
		.because("Entity와 Dao는 ServiceImpl 안에서만 다루고, 밖으로는 OutSvo로 바꿔 내보낸다");

	// --- helpers ---

	static ArchRule modelRule(Class<? extends Annotation> annotation, String namePattern) {
		return classes()
			.that().areAnnotatedWith(annotation)
			.should().haveNameMatching(".*\\.[^.$]*" + namePattern.substring(2))
			.andShould(beRecords())
			.because("@" + annotation.getSimpleName() + " 타입은 이름이 " + namePattern + "인 record다");
	}

	static ArchCondition<JavaClass> beRecords() {
		return new ArchCondition<>("be records") {
			@Override
			public void check(JavaClass item, ConditionEvents events) {
				boolean ok = item.reflect().isRecord();
				events.add(new SimpleConditionEvent(item, ok, item.getName() + " is not a record"));
			}
		};
	}

	static ArchCondition<JavaClass> beAnnotatedWithMatchingModelAnnotation() {
		return new ArchCondition<>("be annotated with the model annotation matching their name") {
			@Override
			public void check(JavaClass item, ConditionEvents events) {
				String expected = item.getSimpleName().replaceFirst(".*(InDto|OutDto|InSvo|OutSvo)(V\\d+)?$", "$1");
				boolean ok = MODELS.stream()
					.filter(a -> a.getSimpleName().equals(expected))
					.anyMatch(item::isAnnotatedWith);
				events.add(new SimpleConditionEvent(item, ok, item.getName() + " is not annotated with @" + expected));
			}
		};
	}

	/** 프로젝트 타입인 파라미터는 in 애너테이션, 프로젝트 타입인 반환값은 out 애너테이션이 붙어 있어야 한다. */
	static ArchCondition<JavaMethod> useProjectTypes(Class<? extends Annotation> in, Class<? extends Annotation> out) {
		return new ArchCondition<>("take @" + in.getSimpleName() + " and return @" + out.getSimpleName()) {
			@Override
			public void check(JavaMethod method, ConditionEvents events) {
				Stream<JavaClass> badParams = method.getRawParameterTypes().stream()
					.filter(ArchitectureTests::isProjectType)
					.filter(t -> !t.isAnnotatedWith(in));
				badParams.forEach(t -> events.add(SimpleConditionEvent.violated(method,
						method.getFullName() + " takes " + t.getSimpleName() + ", not @" + in.getSimpleName())));

				JavaClass ret = method.getRawReturnType();
				if (isProjectType(ret) && !ret.isAnnotatedWith(out)) {
					events.add(SimpleConditionEvent.violated(method,
							method.getFullName() + " returns " + ret.getSimpleName() + ", not @" + out.getSimpleName()));
				}
			}
		};
	}

	static ArchCondition<JavaClass> implementTheirServiceInterface() {
		return new ArchCondition<>("implement the interface named without Impl") {
			@Override
			public void check(JavaClass item, ConditionEvents events) {
				String expected = item.getSimpleName().replaceFirst("Impl$", "");
				boolean ok = item.getRawInterfaces().stream().anyMatch(i -> i.getSimpleName().equals(expected));
				events.add(new SimpleConditionEvent(item, ok, item.getName() + " does not implement " + expected));
			}
		};
	}

	static ArchCondition<JavaClass> haveNotDeletedRestriction() {
		return new ArchCondition<>("have @SQLRestriction(BaseEntity.NOT_DELETED)") {
			@Override
			public void check(JavaClass item, ConditionEvents events) {
				org.hibernate.annotations.SQLRestriction r = item.reflect()
					.getAnnotation(org.hibernate.annotations.SQLRestriction.class);
				boolean ok = r != null && BaseEntity.NOT_DELETED.equals(r.value());
				events.add(new SimpleConditionEvent(item, ok,
						item.getName() + " is not annotated with @SQLRestriction(BaseEntity.NOT_DELETED)"));
			}
		};
	}

	static boolean isProjectType(JavaClass type) {
		return type.getPackageName().startsWith(BASE_PACKAGE);
	}
}
