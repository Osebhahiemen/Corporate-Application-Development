
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.Test

class ArchitectureTest {

    @Test
    fun `customers module must not depend on orders domain`() {
        val importedClasses =
            ClassFileImporter().importPackages("com.example")

        val rule = noClasses()
            .that()
            .resideInAPackage("..customers..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..orders.domain..")

        rule.check(importedClasses)
    }

    @Test
    fun `orders module must not depend on customers domain`() {
        val importedClasses =
            ClassFileImporter().importPackages("com.example")

        val rule = noClasses()
            .that()
            .resideInAPackage("..orders..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..customers.domain..")

        rule.check(importedClasses)
    }
}
