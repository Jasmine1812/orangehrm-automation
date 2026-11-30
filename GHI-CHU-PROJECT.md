# OrangeHRM Automation Framework

Framework automation test cho OrangeHRM: Java + Selenium + Cucumber (chạy bằng TestNG).
Quy tắc chi tiết (các tầng, cây thư mục, thứ tự dựng, checklist review): xem skill
`.claude/skills/orangehrm-automation-framework/SKILL.md`. Luôn đọc skill đó trước khi hướng dẫn hoặc review.

## Cách làm việc với tôi
- Trả lời bằng tiếng Việt.
- Tôi muốn **tự gõ code để nhớ lâu**. Mặc định: giải thích việc cần làm, tên class/hàm, lý do,
  và chỉ đưa khung code ngắn. **Không tự sửa hay tạo file code** trừ khi tôi yêu cầu rõ ("viết full", "sửa giúp").
- Khi viết code có giải thích: đặt **comment ở dòng ngay trước** dòng code cần giải thích (không đặt sau).
- Được phép tự chạy lệnh để kiểm tra: `mvn clean compile`, `mvn test`, chạy hàm `main` tạm, `git status`, `git log`,
  đọc stack trace. Khi gặp lỗi: tìm nguyên nhân, giải thích, rồi đề xuất cách sửa để tôi tự sửa.
- Không tự commit hay push. Khi một bước xong, nhắc tôi commit theo format:
  `OrangeHRM - <chức năng> - <test case hoặc mô tả>`.
- Sau mỗi bước, cập nhật mục "Tiến độ" bên dưới (trong file GHI-CHU-PROJECT.md này).

## Môi trường
- Ubuntu, JDK 25 (Temurin), IntelliJ IDEA, Maven.
- Target duy nhất: site demo chính thức https://opensource-demo.orangehrmlive.com (Admin / admin123).
  Không dựng OrangeHRM local. Site dùng chung: không dựa vào dữ liệu có sẵn, test tự tạo và tự dọn dữ liệu.

## Quy ước trong project này
- Package ngắn theo sơ đồ của thầy: `config`, `driver`, `commons`, `pageObjects`, `pageUIs`, `models`, `utilities`
  (src/main/java); `context`, `runners`, `stepDefinitions` (src/test/java).
- Version đang dùng (pom.xml): Selenium 4.54.0, Cucumber 7.34.9 (giữ dòng 7 để khớp allure-cucumber7-jvm),
  TestNG 7.12.0, Allure 2.35.6, Log4j2 2.26.1, DataFaker 2.7.0, Jackson 2.23.0,
  maven-compiler-plugin 3.14.1, maven-surefire-plugin 3.5.6 (chạy testng.xml).
- Không dùng WebDriverManager (dùng Selenium Manager), không implicit wait, không Thread.sleep.

## Tiến độ (cập nhật 27/11/2026)
- [x] Bước 1: project Maven, `.gitignore`, `pom.xml`, `testng.xml` (suite rỗng). Đã commit.
- [x] Bước 2: `src/main/resources/config.properties` (url, browser, headless, admin.username, admin.password,
      timeout.short, timeout.long) + `config/ConfigReader` (ưu tiên -D, getInt, getBoolean).
- [x] Bước 3: `driver/BrowserList` (CHROME, FIREFOX, EDGE) + `driver/DriverFactory`
      (ThreadLocal, initDriver, getDriver, quitDriver, killDriverProcesses, options tắt password manager, headless).
      Chrome chạy được.
- [ ] **Đang vướng:** Firefox báo `SessionNotCreatedException ... Response code 400` khi chạy `main` tạm trong
      DriverFactory. Nghi do Firefox cài bằng snap trên Ubuntu. Việc đầu tiên: kiểm tra `which firefox`,
      `snap list firefox`, đọc message đầy đủ, rồi đề xuất cách sửa. Edge chưa thử.
- [ ] Dọn: `src/test/java` còn package `com.orangehrm` thừa (từ lúc tạo project) — xóa nếu rỗng.
      Xóa các hàm `main` tạm trong ConfigReader/DriverFactory nếu còn.
- [ ] Bước 4: `commons/BasePage` (`getByLocator` + các hàm bọc Selenium, explicit wait lấy timeout từ config),
      `commons/GlobalConstants`.
- [ ] Bước 5: Login chạy trọn luồng (PageUI, PageObject, PageGenerator, feature, Steps, Runner, Hooks, TestContext, ScenarioContext).
- [ ] Bước 6–9: theo skill.
