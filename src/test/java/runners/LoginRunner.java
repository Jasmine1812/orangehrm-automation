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
                // Ghi lại scenario fail để RerunFailedRunner chạy lại
                "rerun:target/rerun/login.txt",
                // Allure ghi kết quả từng scenario/step vào target/allure-results
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        }
)
public class LoginRunner extends AbstractTestNGCucumberTests {
}