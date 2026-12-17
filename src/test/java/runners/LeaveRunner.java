package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/leave",
        glue = "stepDefinitions",
        tags = "@Leave",
        plugin = {
                "pretty",
                "html:target/cucumber/leave.html",
                "rerun:target/rerun/leave.txt",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        }
)
public class LeaveRunner extends AbstractTestNGCucumberTests {
}