package com.estudo.consignado;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Garante que a arquitetura hexagonal se mantenha ao longo do tempo:
 * as dependências apontam sempre para dentro (infrastructure → application → domain).
 */
class HexagonalArchitectureTest {

	private static final String ROOT = "com.estudo.consignado";
	private static final String DOMAIN = ROOT + ".domain..";
	private static final String APPLICATION = ROOT + ".application..";
	private static final String INFRASTRUCTURE = ROOT + ".infrastructure..";

	private static JavaClasses classes;

	@BeforeAll
	static void importClasses() {
		classes = new ClassFileImporter()
				.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
				.importPackages(ROOT);
	}

	@Test
	@DisplayName("domínio é Java puro: sem Spring, JPA, Hibernate, Jackson ou OpenAPI")
	void domainIsFrameworkFree() {
		noClasses().that().resideInAPackage(DOMAIN)
				.should().dependOnClassesThat().resideInAnyPackage(
						"org.springframework..",
						"jakarta.persistence..",
						"org.hibernate..",
						"com.fasterxml.jackson..",
						"org.openapitools..")
				.because("regras de negócio não devem conhecer framework")
				.allowEmptyShould(true)
				.check(classes);
	}

	@Test
	@DisplayName("domínio não depende de application nem de infrastructure")
	void domainDependsOnlyOnItself() {
		noClasses().that().resideInAPackage(DOMAIN)
				.should().dependOnClassesThat().resideInAnyPackage(APPLICATION, INFRASTRUCTURE)
				.because("o núcleo não pode conhecer casos de uso nem adapters")
				.allowEmptyShould(true)
				.check(classes);
	}

	@Test
	@DisplayName("application não depende de infrastructure")
	void applicationIsInwardFacing() {
		noClasses().that().resideInAPackage(APPLICATION)
				.should().dependOnClassesThat().resideInAnyPackage(INFRASTRUCTURE)
				.because("casos de uso dependem apenas de portas, implementadas pelos adapters")
				.allowEmptyShould(true)
				.check(classes);
	}

	@Test
	@DisplayName("portas são interfaces")
	void portsAreInterfaces() {
		classes().that().resideInAPackage(ROOT + ".application.port..")
				.should().beInterfaces()
				.because("portas definem contratos sem implementação")
				.allowEmptyShould(true)
				.check(classes);
	}

	@Test
	@DisplayName("adapter de entrada não conhece adapter de saída (e vice-versa)")
	void adaptersAreIndependent() {
		noClasses().that().resideInAPackage(ROOT + ".infrastructure.adapter.in..")
				.should().dependOnClassesThat().resideInAPackage(ROOT + ".infrastructure.adapter.out..")
				.because("cada adapter deve ser plugável de forma independente")
				.allowEmptyShould(true)
				.check(classes);

		noClasses().that().resideInAPackage(ROOT + ".infrastructure.adapter.out..")
				.should().dependOnClassesThat().resideInAPackage(ROOT + ".infrastructure.adapter.in..")
				.allowEmptyShould(true)
				.check(classes);
	}
}
