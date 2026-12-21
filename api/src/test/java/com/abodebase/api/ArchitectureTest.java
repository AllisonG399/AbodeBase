package com.abodebase.api;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
    packages = "com.abodebase.api",
    importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

    // ============================================
    // Controllers
    // ============================================

    @ArchTest
    static final ArchRule controllersDoNotUseRepositories =
        noClasses()
            .that().resideInAPackage("..controller..")
            .should().dependOnClassesThat().resideInAPackage("..repository..")
            .because("controllers go through services, which hold the rules");

    @ArchTest
    static final ArchRule controllersDoNotUseEntities =
        noClasses()
            .that().resideInAPackage("..controller..")
            .should().dependOnClassesThat().resideInAPackage("..entity..")
            .because("services return DTOs, so entities and fields such as passwordHash never reach a response");
}
