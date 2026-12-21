package com.abodebase.api;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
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

    // ============================================
    // Domains
    // ============================================

    private static final String ROOT = "com.abodebase.api";

    @ArchTest
    static final ArchRule codeIsPackagedByDomain =
        classes()
            .that().resideInAPackage(ROOT + "..")
            .and().resideOutsideOfPackage(ROOT)
            .should().resideInAnyPackage(
                ROOT + ".*.controller..",
                ROOT + ".*.service..",
                ROOT + ".*.repository..",
                ROOT + ".*.entity..",
                ROOT + ".*.dto..",
                ROOT + ".*.config..",
                ROOT + ".*.exception..",
                ROOT + ".*.validation.."
            )
            .because("every class belongs to one domain and one layer, so it is clear who owns it");

    @ArchTest
    static final ArchRule domainsDoNotUseEachOthersInternals =
        classes()
            .that().resideInAPackage(ROOT + "..")
            .should(notUseAnotherDomainsEntitiesOrRepositories())
            .because("domains share data by ID and through services (ADR-0011)");

    // A class may use entities and repositories only from its own domain.
    private static ArchCondition<JavaClass> notUseAnotherDomainsEntitiesOrRepositories() {

        return new ArchCondition<>("not use another domain's entities or repositories") {

            @Override
            public void check(JavaClass item, ConditionEvents events) {

                String domain = domainOf(item.getPackageName());

                for (Dependency dependency : item.getDirectDependenciesFromSelf()) {

                    String targetPackage =
                        dependency.getTargetClass().getPackageName();

                    if (!targetPackage.startsWith(ROOT + ".")) {
                        continue;
                    }

                    String layer = layerOf(targetPackage);
                    boolean internal =
                        layer.equals("entity") || layer.equals("repository");

                    if (internal && !domainOf(targetPackage).equals(domain)) {
                        events.add(SimpleConditionEvent.violated(
                            dependency,
                            dependency.getDescription()
                        ));
                    }
                }
            }
        };
    }

    // "com.abodebase.api.auth.service" -> "auth"; the root package -> ""
    private static String domainOf(String packageName) {

        String[] parts = segmentsAfterRoot(packageName);

        return parts.length > 0 ? parts[0] : "";
    }

    // "com.abodebase.api.auth.service" -> "service"
    private static String layerOf(String packageName) {

        String[] parts = segmentsAfterRoot(packageName);

        return parts.length > 1 ? parts[1] : "";
    }

    private static String[] segmentsAfterRoot(String packageName) {

        if (!packageName.startsWith(ROOT + ".")) {
            return new String[0];
        }

        return packageName.substring(ROOT.length() + 1).split("\\.");
    }
}
