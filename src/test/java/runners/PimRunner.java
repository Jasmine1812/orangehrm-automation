package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/pim",
        glue = "stepDefinitions",
        tags = "@PIM",
        plugin = {
                "pretty",
                "html:target/cucumber/pim.html",
                "rerun:target/rerun/pim.txt",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        }
)
public class PimRunner extends AbstractTestNGCucumberTests {
}