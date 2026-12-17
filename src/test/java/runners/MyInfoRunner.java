package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/myInfo",
        glue = "stepDefinitions",
        tags = "@MyInfo",
        plugin = {
                "pretty",
                "html:target/cucumber/myInfo.html",
                "rerun:target/rerun/myInfo.txt",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        }
)
public class MyInfoRunner extends AbstractTestNGCucumberTests {
}