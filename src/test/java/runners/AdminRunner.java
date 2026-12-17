package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/admin",
        glue = "stepDefinitions",
        tags = "@Admin",
        plugin = {
                "pretty",
                "html:target/cucumber/admin.html",
                "rerun:target/rerun/admin.txt",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        }
)
public class AdminRunner extends AbstractTestNGCucumberTests {
}