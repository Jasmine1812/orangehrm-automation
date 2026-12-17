package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        // Dấu @ = đọc danh sách scenario fail (dạng file.feature:dòng) do plugin rerun ghi ra
        features = {"@target/rerun/login.txt", "@target/rerun/pim.txt", "@target/rerun/admin.txt",
                "@target/rerun/leave.txt", "@target/rerun/myInfo.txt"},
        glue = "stepDefinitions",
        // Không khai báo tags: file rerun đã chỉ đúng từng scenario cần chạy
        plugin = {
                "pretty",
                "html:target/cucumber/rerun.html",
                // Ghi cùng thư mục allure-results: Allure gộp lần chạy lại vào tab Retries của test đó
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        }
)
public class RerunFailedRunner extends AbstractTestNGCucumberTests {
}