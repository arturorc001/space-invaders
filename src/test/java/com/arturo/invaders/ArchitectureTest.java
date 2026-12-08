package com.arturo.invaders;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "com.arturo.invaders", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domain_no_depende_de_javafx =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAPackage("javafx..");

    @ArchTest
    static final ArchRule domain_no_depende_de_otras_capas =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage("..ui..", "..audio..", "..persistence..");

    @ArchTest
    static final ArchRule domain_no_lee_el_reloj =
            noClasses().that().resideInAPackage("..domain..")
                    .should().callMethod(System.class, "currentTimeMillis")
                    .orShould().callMethod(System.class, "nanoTime")
                    .orShould().callMethod(Instant.class, "now")
                    .orShould().callMethod(LocalDateTime.class, "now")
                    .orShould().callMethod(LocalDate.class, "now")
                    .orShould().callMethod(Clock.class, "systemUTC");

    @ArchTest
    static final ArchRule domain_no_usa_random_directamente =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().areAssignableTo(Random.class);
}
