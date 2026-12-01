package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/login",
        // Package chứa Hooks và Steps, tự tìm cả package con
        glue = "stepDefinitions",
        tags = "@Login",
        plugin = {
                "pretty",
                "html:target/cucumber/login.html",
                // Ghi lại scenario fail để chạy lại ở Bước 6
                "rerun:target/rerun/login.txt"
        }
)
public class LoginRunner extends AbstractTestNGCucumberTests {
}