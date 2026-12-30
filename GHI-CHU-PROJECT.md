# OrangeHRM Automation Framework

Framework automation test cho OrangeHRM: Java + Selenium + Cucumber (chạy bằng TestNG).
Quy tắc chi tiết (các tầng, cây thư mục, thứ tự dựng, checklist review): xem skill
`.claude/skills/orangehrm-automation-framework/SKILL.md`. Luôn đọc skill đó trước khi hướng dẫn hoặc review.

## Cách làm việc với tôi
- Trả lời bằng tiếng Việt.
- Tôi muốn **tự gõ code để nhớ lâu**. Mặc định: giải thích việc cần làm, tên class/hàm, lý do,
  và hiển thị code trọn file hoặc cả khung trong câu trả lời để tôi tự gõ.
  **Không tự sửa hay tạo file code** trừ khi tôi yêu cầu rõ ("gõ giúp", "sửa giúp").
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

## Tiến độ (cập nhật 30/12/2026)
- [x] Bước 1: project Maven, `.gitignore`, `pom.xml`, `testng.xml` (suite rỗng). Đã commit.
- [x] Bước 2: `src/main/resources/config.properties` (url, browser, headless, admin.username, admin.password,
      timeout.short, timeout.long) + `config/ConfigReader` (ưu tiên -D, getInt, getBoolean).
- [x] Bước 3: `driver/BrowserList` (CHROME, FIREFOX, EDGE) + `driver/DriverFactory`
      (ThreadLocal, initDriver, getDriver, quitDriver, options tắt password manager, headless).
      Chrome chạy được.
      Firefox snap: trỏ `firefox.binary` trong config (đọc bằng `ConfigReader.getOptional`). Đã commit (e8654c4).
      Firefox: người dùng báo xong bước 3, Claude chưa tự chạy lại. Edge chưa thử trên máy này (không thấy lệnh microsoft-edge).
- [x] Dọn: đã xóa package `com.orangehrm` thừa và các hàm `main` tạm.
- [x] Bước 4: `commons/GlobalConstants` (SHORT_TIMEOUT, LONG_TIMEOUT, PROJECT_PATH, UPLOAD_PATH) + `commons/BasePage`
      (`getByLocator`, wait, click/sendKey, text/giá trị, list, custom dropdown, checkbox/radio, JS/scroll, upload).
      Đã chạy thử Chrome + Firefox headless trên site demo. Chưa thử: Edge, upload nhiều file, tiền tố `class=`. Đã commit (c2c64c8).
      Lưu ý: `getListElementSize` không chờ, phải chờ bảng/list load xong rồi mới gọi (từng trả 0 khi gọi sớm).
      Firefox snap không đọc được file upload ở /tmp, để file trong project.
- [x] Bước 5: Login chạy trọn luồng (PageUI, PageObject, PageGenerator, feature, Steps, Runner, Hooks, TestContext,
      ScenarioContext). `mvn clean test` 4/4 pass trên Chrome + Firefox headless. Edge chưa thử. Đã commit (3fa9996).
- [x] `DriverFactory.killDriverProcesses` đổi `pkill -f` sang `pkill -x` (tránh kill nhầm). Đã chạy lại 4/4. Đã commit (3fa9996).
- [x] Bước 6: Allure + log4j2, chụp ảnh khi fail, chạy lại test fail (03/12/2026). Chưa commit.
    - A. Log4j2: `log4j-slf4j2-impl` (pom), `src/main/resources/log4j2.xml` (Console + `logs/orangehrm.log`),
      logger trong `DriverFactory` và `Hooks`.
    - B. Allure: `allure.properties` (`target/allure-results`), plugin trong `LoginRunner`, `Hooks` chụp ảnh khi fail
      (`@After(order = 1)`, đóng browser ở `order = 0`). Allure CLI 2.46.2 ở `~/tools/allure-2.46.2` (PATH trong ~/.bashrc).
    - C. `RerunFailedRunner` đọc `@target/rerun/login.txt`, không có trong testng.xml.
      Chạy: `mvn clean test` rồi `mvn test -Dtest=RerunFailedRunner` (không `clean`).
    - Đã chạy Chrome headless: ép fail Login_01 bằng `-Dadmin.password=WrongPass` thì có ảnh trong Allure,
      file rerun ghi `login.feature:8`, chạy lại pass, Allure gộp vào Retries. File rerun rỗng thì runner chạy 0 test, không lỗi.
      Chưa chạy lại Firefox cho bước này.
    - Bước 8: hook dọn dữ liệu cần `order` > 0 (chạy trước khi đóng browser); thêm file rerun mỗi module vào `RerunFailedRunner`.
- [x] Bước 7: `commons/BasePageUI` + hàm component và menu trong `BasePage` (07/12/2026). Chưa commit.
    - BasePage thêm: `waitForListElementInvisible`, `waitForLoadingSpinnerInvisible`, `getPageHeaderText`,
      `openSidebarMenu`/`openTopbarMenu(String, Class<T>)`, textbox/dropdown/radio theo label (public),
      textbox theo name (protected), `clickToButtonByText`, `getSuccessToastMessage`, `getFieldErrorMessageByLabel`.
    - Chuyển trang (`clickAndWaitForPageLoad`): chờ element cũ stale, rồi chờ tiêu đề, rồi chờ tất cả spinner
      (Dashboard có 6 spinner nên phải chờ cả list).
    - Xóa `DashboardPageUI`; `LoginSteps` dùng `getPageHeaderText()`. `mvn clean test` 4/4 pass (Chrome headless).
    - Locator đã thử trên site demo, trừ toast (kiểm ở Bước 8). Hàm component chưa có test gọi, Bước 8 là lần chạy thật đầu.
    - Lưu ý: My Info có 2 nút Save (`clickToButtonByText` bấm nút đầu); label có dấu `'` làm hỏng XPath, dùng locator riêng.
    - Để sau: checkbox theo label, nút gạt "Create Login Details" (PIM), menu con topbar (Leave).
- [x] Login_01 đến Login_05 theo bảng tính "OrangeHRM - Test Cases" (09/12/2026).
    - Login_01 thêm kiểm URL chứa `/dashboard/index`; Login_02 thêm kiểm "vẫn ở trang login" (`isLoginButtonDisplayed`).
    - Login_04 Logout: `logoutToSystem(Class<T>)` trong BasePage + `USER_DROPDOWN`, `USER_DROPDOWN_LINK_BY_TEXT` trong BasePageUI.
    - Login_05 mở thẳng URL Dashboard khi chưa đăng nhập: `openPageUrl` chuyển sang public.
    - `mvn clean test` 6/6 pass (Chrome headless). Chưa chạy Firefox, Edge.
    - Bảng tính: cột Trạng thái Login_01 đến Login_05 đã đổi sang Pass (theo lần chạy Chrome headless).
    - Còn lệch với bảng tính: Login_02 trong code có thêm dòng sai username (bảng tính chỉ có sai mật khẩu).
- [x] Bước 8 - PIM_01 đến PIM_08 theo bảng tính (10/12/2026). Đã commit (30f5b78).
    - Mới: `models/Employee` (record, `withLastName`, `fullName`), `models/SystemUser`, `utilities/DataFakerHelper`
      (họ + 4 chữ số để không trùng tên; Employee Id "E" + 8 số theo thời gian; username "user" + 8 số).
    - PIM: `AddEmployeePageObject`, `PersonalDetailsPageObject`, `EmployeeListPageObject` + `AddEmployeePageUI`, `EmployeeListPageUI`;
      `PimSteps`, `pim.feature`, `PimRunner`; testng.xml có thêm PIM; `RerunFailedRunner` đọc thêm `pim.txt`.
    - BasePage thêm: `waitForUrlContains`, `waitForTextboxValueNotEmpty`, `waitForFormLoaderInvisible`, `getFieldErrorMessageByName`,
      `getInfoToastMessage`, `selectItemInAutocompleteByLabel`, `isRecordsFoundTextDisplayed`, `getTableCellTextByColumnName`.
    - Hooks: chụp ảnh `order = 2`, xóa nhân viên `@cleanupEmployee` `order = 1` (đăng xuất qua URL `/auth/logout`, đăng nhập Admin,
      tìm theo Employee Id, không còn dòng thì bỏ qua), đóng browser `order = 0`. Xóa nhân viên thì user đăng nhập bị xóa theo.
    - Đặc điểm site (đã thử bằng probe): toast Save hiện khi còn ở Add Employee, ~2,6 giây sau mới sang Personal Details;
      ô ở Personal Details rỗng trước rồi mới có dữ liệu; `.oxd-form-loader` che form ~2 giây (click bị chặn);
      tiêu đề cột bảng có chữ ẩn "AscendingDescending" nên dùng `starts-with`; xóa/nhập Employee Id có thể hiện toast lỗi "Invalid Parameter" (vô hại).
    - `mvn clean test -Dcucumber.filter.tags="@PIM"` 8/8 pass (Chrome headless). Chưa chạy Firefox, Edge; chưa chạy cả suite Login + PIM cùng lúc.
    - Lưu ý: `isRecordsFoundTextDisplayed` dùng shortWait (5 giây), site chậm có thể fail sai.
    - Bảng tính: cột Trạng thái PIM_01 đến PIM_08 đã đổi sang Pass (15/12/2026, theo lần chạy Chrome headless 10/12).
- [x] Bước 8 - Admin_01 đến MyInfo_04 theo bảng tính (17/12/2026). Người dùng yêu cầu Claude viết code luôn. Đã commit, đã push (e58e690, 1b3ffff, 56c68e0, f41639e).
    - `mvn clean test -Dheadless=true` 31/31 pass (Login 6, PIM 8, Admin 6, Leave 7, My Info 4; Chrome headless, ~13 phút).
      Chưa chạy Firefox, Edge.
    - Dùng chung: `stepDefinitions/commons/CommonSteps` (success/info toast, search result, lỗi nhiều ô theo label, menu không hiển thị);
      PimSteps thêm "A new employee with a login account has been added with password".
    - BasePage thêm: `clickToElement` thử lại 1 lần khi stale, `isElementTextDisplayed` + `isFieldErrorMessageDisplayedByLabel`
      (chờ đúng text: lỗi từ server, số dư phép), `inputToTextareaByLabel`, `isSidebarMenuUndisplayed`, `openTopbarSubMenu`,
      `openEmployeeTab`; `getTableCellTextByColumnName` chờ nhãn "...Found" trước khi đọc.
    - Admin: `SystemUsersPageObject`, `AddUserPageObject`, `EditUserPageObject`, `SystemUsersPageUI`; `SystemUser` thêm userRole, status.
    - Leave: 6 page object + 3 PageUI; `utilities/DateHelper` (ngày làm việc kế tiếp, định dạng `date.format=yyyy-dd-MM` trong config,
      chữ Leave Period theo năm); `models/LeaveRequest`; Leave_06/07 nhân viên tự nộp đơn rồi Admin đăng nhập lại để duyệt.
    - My Info: `MyInfoPersonalDetailsPageObject`, `MyInfoContactDetailsPageObject`, `utilities/JsonHelper`, `models/PersonalDetails`,
      `testData/myInfo.json`, `uploadFiles/sample.pdf`. MyInfo_02, 03 dùng Admin (không lưu gì); 01, 04 dùng user ESS do test tạo.
    - Lệch bảng tính: MyInfo_01 bỏ Date of Birth (ô bị khóa với user ESS). Leave_01 cột Days hiện "10" (không phải "10.00").
    - Đặc điểm site: định dạng ngày yyyy-dd-mm; tên không có tên đệm hiển thị 2 dấu cách ("First  Last") nên locator theo tên dùng normalize-space;
      lỗi "Already exists" của Username và số dư phép cập nhật sau vài giây; Leave List lọc trạng thái bằng chip (mặc định Pending Approval).
    - Sửa sau review (17/12/2026, Claude sửa theo yêu cầu, chưa commit): `DateHelper` bỏ cả ngày lễ của site (`leave.holidays` trong config,
      lấy từ API holidays của site, dạng MM-dd); hàm chờ text (`getElementTextAfterWait`, `getFieldErrorMessageByLabelAfterWait`)
      trả text thực tế thay cho boolean, step dùng assertEquals; hằng `SystemUser.ROLE_ESS`, `STATUS_ENABLED`,
      `LeaveRequest.STATUS_PENDING_APPROVAL` thay chữ viết cứng trong step; `getLeaveComment` đổi tên `getShortComment`;
      `openLeaveListPage` (LeaveSteps) đổi tên `openLeaveModule`; Entitlements chờ trang một lần trong step; xóa comment thừa ở PimSteps.
      Đã chạy lại 18/12/2026: `mvn clean test -Dheadless=true` 31/31 pass (Chrome headless, ~14 phút), file rerun rỗng.
      Bảng tính: cột Trạng thái Admin_01 đến MyInfo_04 đã đổi sang Pass (18/12/2026).
    - Còn giới hạn: chạy ngày 31/12 thì ngày nghỉ sang năm sau, số dư ở Assign Leave tính theo kỳ hiện tại nên Leave_02/07 có thể fail. Đã sửa ở Bước 17.
      `removeAllStatusChips` dùng `getListElementSize` (không chờ): chip chưa vẽ thì còn chip Pending Approval, test vẫn đúng vì lọc theo tên + ngày.
- [x] Bước 9: chuyển verify sang giai đoạn 2 (không bật song song).
    - Đã commit phần sửa sau review (e37f839, 18/12/2026).
    - [x] 9A (18/12/2026, Claude sửa theo yêu cầu, đã commit e3636dc): `Hooks.verifyAllSoftAssertions` `@After(order = 3)` gọi `assertAll()`
      một lần (chạy trước chụp ảnh 2, dọn dữ liệu 1, đóng browser 0); 6 class Steps có `private SoftAssert verify()`,
      đổi hết `Assert.xxx` sang `verify().xxx`, bỏ `assertAll()` trong step, bỏ `import org.testng.Assert`.
      Ép fail Login_03 (mong đợi "RequiredX"): báo cả 2 lỗi một lần, có ảnh, file rerun ghi đúng dòng, browser vẫn đóng.
      Lỗi in 2 lần trong log (Cucumber + TestNG cùng báo). Ảnh là màn hình cuối scenario. Chưa ép fail scenario có `@cleanupEmployee`.
      Cả suite: 30/31 pass, Leave_06 fail vì nhân viên vừa tạo bị người khác xóa trên site demo (ESS đăng nhập "Invalid credentials",
      hook dọn báo không còn nhân viên); `RerunFailedRunner` chạy lại pass.
    - 9B chạy song song: người dùng quyết định không làm (18/12/2026). Suite chạy tuần tự (~14 phút);
      `DriverFactory` đã dùng ThreadLocal nếu sau này cần bật.
- [x] Bước 10: chạy cả suite trên Firefox (18/12/2026). Edge: máy chưa cài, chưa chạy.
    - `mvn clean test -Dbrowser=firefox -Dheadless=true`: 30/31 (~17 phút), Admin_05 fail: click ô Status bị `.oxd-form-loader` che.
      Nguyên nhân: trang danh sách cũng có ô lọc "Status"; sau khi bấm bút chì, `waitForFormLoaderInvisible` qua ngay vì loader chưa kịp hiện.
    - Sửa (Claude sửa, chưa commit): `EditUserPageObject.selectItemInStatusDropdown` chờ URL `/admin/saveSystemUser/`, chờ ô Username
      có giá trị, rồi mới chờ loader. Admin_05 Firefox 3/3 pass; `@Admin` Chrome 6/6 pass.
    - Bài học: chờ loader "biến mất" không đủ nếu loader chưa kịp xuất hiện; chờ dấu hiệu dữ liệu đã tải (ô có giá trị).
- [x] Bước 11: review cuối cả project theo checklist trong skill (18/12/2026). Không phải sửa gì.
    - Đạt: không sleep/implicit wait, step không gọi Selenium, page object không assert/findElement, PageUI đúng chỗ,
      không import thừa, không hằng PageUI thừa, dependency trong pom đều dùng.
    - Người dùng quyết định giữ nguyên: 6 hàm BasePage chưa gọi (`getAllItemsInCustomDropdown`, `getElementAttributeValue`,
      `getPageTitle`, `scrollToElement`, `uncheckToCheckbox`, `waitForElementInvisible`); `.idea/` vẫn được git theo dõi.
- [x] Bước 12: README.md (18/12/2026, người dùng yêu cầu Claude viết, chưa commit): giới thiệu, công nghệ, cấu trúc thư mục,
      kiến trúc tầng + thứ tự hook, cấu hình, cách chạy (theo tag, đổi browser, rerun), Allure/log, dữ liệu test, giới hạn đã biết.
      Đã thử lệnh `-Dcucumber.filter.tags="@smoke"`: chạy đúng 15 test (Chrome headless), 14/15 pass. Leave_06 fail vì site demo
      đang reset ("No leave types defined", hook dọn không đăng nhập Admin được); `RerunFailedRunner` chạy lại pass.
- [x] Bước 13: GitHub Actions (24/12/2026, người dùng đổi quyết định "không làm" ngày 18/12, tự gõ). Đã commit, đã push (a7b48ae).
    - `.github/workflows/smoke.yml`: chạy `@smoke` trên Chrome headless khi push vào master (bỏ qua nếu chỉ sửa `.md`) hoặc bấm Run workflow;
      có test fail thì chạy `RerunFailedRunner`, fail cả 2 lần mới báo đỏ; lưu `allure-results` 7 ngày.
    - Lần chạy đầu trên GitHub pass (~9 phút), không phải chạy lại. Nhánh "Rerun failed" chưa được kiểm chứng trên GitHub.
- [x] Bước 14: sửa theo review của ChatGPT (25/12/2026, người dùng yêu cầu Claude sửa). Chưa commit.
    - `DriverFactory.initDriver`: `DRIVER.set(driver)` ngay sau khi tạo (trước maximize), lỗi maximize thì hook vẫn đóng được browser.
    - Bỏ `DriverFactory.killDriverProcesses` (`pkill -x` kill cả driver của project khác) và `@AfterAll` trong Hooks; chỉ dùng `driver.quit()`.
    - `Hooks.deleteEmployee(Scenario)`: xóa lỗi thì thêm `scenario.log("CẢNH BÁO: ...")` để hiện trong report, test vẫn không fail.
    - `BasePage.clickAndWaitForPageLoad`: thêm comment chỉ dùng cho link tải lại cả trang (OrangeHRM không phải SPA thuần).
    - Không sửa: ID theo mili giây (chỉ rủi ro khi chạy song song, chưa bật).
    - Skill: sửa mục DriverFactory và Hooks cho khớp.
    - `mvn clean test -Dheadless=true -Dcucumber.filter.tags="@smoke"` 15/15 pass (Chrome headless, ~7,5 phút), không còn `chromedriver` sót.
      Đã ép lỗi hook dọn để xem dòng cảnh báo trong Allure (28/12/2026, xem Bước 16).
- [x] Bước 15: chạy cả suite trên 3 browser, headless (25/12/2026, sau Bước 14).
    - Chrome 31/31 (~12 phút). Firefox 30/31 (~14 phút), rerun pass. Edge 159 30/31 (~13 phút), rerun pass. Edge chạy lần đầu trên máy này.
    - Firefox Leave_07 fail vì lỗi thật (không phải do Firefox): DataFaker sinh họ "O'Keefe", dấu `'` làm hỏng XPath tìm theo tên nhân viên
      (`InvalidSelectorException`). Xảy ra ngẫu nhiên với mọi browser. Đã sửa (Claude sửa theo yêu cầu, chưa commit):
      `DataFakerHelper.lettersOnly` bỏ ký tự không phải chữ cái ở first name và last name. Chạy lại Leave_07 Firefox: pass.
    - Edge Leave_05 fail do site: đăng nhập bằng user ESS vừa tạo, ảnh chụp ở trang Login báo "No User Found"; rerun pass.
      Có thể bổ sung sau: bước đăng nhập ESS chờ Dashboard để báo lỗi đúng chỗ.
    - Edge: cảnh báo CDP 159 (Selenium 4.54 hỗ trợ đến 158), không ảnh hưởng test.
- [x] Bước 16: chờ Dashboard sau khi đăng nhập ESS (28/12/2026, người dùng yêu cầu Claude sửa). Đã commit, đã push (4abdb5a).
    - `DashboardPageObject.waitForDashboardLoaded` (chờ URL `/dashboard/index`); gọi trong step "The user logs in with the new employee account"
      và 2 lần đăng nhập ở tiền điều kiện của Leave_06, Leave_07. Đăng nhập hỏng thì fail ngay tại bước đăng nhập.
    - Step mới "The user tries to log in with the new employee account" (không chờ) cho Admin_05, Admin_06 (mong đợi đăng nhập hỏng).
    - Chạy 10 scenario bị ảnh hưởng (Admin_02/05/06, PIM_03, Leave_04 đến 07, MyInfo_01/04): 10/10 pass (Chrome headless, ~7 phút).
      Cả suite (28/12/2026, Chrome headless): 31/31 pass, không phải rerun. Claude chạy 3 nhóm cùng lúc ở 3 bản sao project
      (Login + Admin, PIM + My Info, Leave), ~5 phút; framework vẫn chạy tuần tự. GitHub Actions `@smoke` của 4abdb5a: pass (~7 phút).
    - Ép đăng nhập ESS sai mật khẩu (Leave_05): fail đúng ở bước đăng nhập, lỗi ghi URL `/auth/login`, có ảnh trong Allure, nhân viên vẫn được xóa.
    - Ép lỗi hook dọn (PIM_01): test vẫn pass, Allure có dòng "CẢNH BÁO: không xóa được nhân viên ..." ở `deleteEmployee`, browser vẫn đóng.
      Code ép lỗi đã bỏ.
- [x] Bước 17: sửa 3 vấn đề sau review (28/12/2026, người dùng yêu cầu Claude sửa). Đã commit, đã push (79ed0c7).
    - Login_03 pass giả: `LoginPageObject.getFieldErrorMessage` gọi `getFieldErrorMessageByName` (đọc đúng lỗi dưới từng ô); bỏ `LoginPageUI.FIELD_ERROR_MESSAGE`.
      Đã thử chỉ bỏ trống Username: ô username trả "Required", ô password báo không có lỗi.
    - Hook dọn: `EmployeeListPageObject.isEmployeeFoundAfterSearch` chờ "(1) Record Found" hoặc "No Records Found" (`BasePage.waitForRecordsFoundText`, 15 giây);
      không thấy cả hai thì ném lỗi, hook ghi CẢNH BÁO. Bỏ `isEmployeeRowDisplayed`, `EMPLOYEE_ROW_BY_ID`.
    - Leave cuối năm: số dư ở Assign Leave tính theo kỳ chứa ngày nghỉ (đã thử trên site: đổi sau khi nhập đủ From và To), nên step
      "The user enters one working day of ... leave for the employee" nhập cả ngày rồi mới kiểm số dư, "The user submits the assigned leave" bấm Assign.
      Trang Apply chỉ hiện form khi kỳ hiện tại còn số dư (Leave_04/06/07 cũng fail ngày 31/12), nên tiền điều kiện cấp phép cho cả 2 kỳ
      (`DateHelper.getLeavePeriodsForNextWorkingDay`; ngày thường chỉ có 1 kỳ).
    - Giả lập hôm nay = 31/12/2026 trong bản sao project: trước sửa Leave_02/04/07 fail, sau sửa cả nhóm Leave 7/7 pass.
      Ngày thật: 31/31 pass (Chrome headless, 3 nhóm song song ở bản sao). Chưa chạy Firefox, Edge.
    - Bảng tính: cột "Các bước" của Leave_02 đã đổi thứ tự (nhập ngày rồi mới kiểm Leave Balance) cho khớp code.
- [x] Bước 18: sửa tiếp 5 vấn đề mức Vừa sau review (28/12/2026, người dùng yêu cầu Claude sửa). Đã commit, đã push (3b94e80), CI pass.
    - Đăng nhập Admin (`LoginSteps`) chờ Dashboard. `Hooks.deleteEmployee` cố ý không chờ: đăng nhập lại có thể về trang đang mở dở
      (PIM_04 về `/pim/addEmployee`), chờ Dashboard thì báo CẢNH BÁO sai.
    - "The user should be on the login page": `LoginPageObject.isLoginPageDisplayed` kiểm URL `/auth/login` + nút Login (thay `isLoginButtonDisplayed`).
    - `isRecordsFoundTextDisplayed` chờ 15 giây (LONG_TIMEOUT) thay vì 5.
    - Chờ form tải xong (đã đo trên site: lớp loading hiện cùng lúc với form): Contact Details và Apply chờ một ô hiện ra rồi mới chờ loading biến mất;
      Add Entitlements chờ Leave Period, Leave List chờ From Date được trang tự điền (trễ ~0,4 giây, có thể ghi đè giá trị test nhập);
      Add User chờ URL `/admin/saveSystemUser` (trang danh sách cũng có ô lọc "User Role").
    - `smoke.yml`: bước "Report flaky tests" ghi "Có test chập chờn" + danh sách scenario vào tóm tắt của GitHub Actions, job vẫn xanh nếu chạy lại pass.
      Mới thử script ở máy bằng file rerun giả, chưa thấy chạy thật trên GitHub (chỉ hiện khi có test fail).
    - Chrome headless: 31/31 pass (3 nhóm song song ở bản sao); thêm 6 scenario với mạng chậm giả lập (+600ms mỗi request): 6/6 pass.
      Sau khi sửa lại hook: chạy lại PIM_03, PIM_04, PIM_08 pass, không còn cảnh báo. Chưa chạy Firefox, Edge.
- [x] Bước 19: chạy lại Firefox, Edge và sửa lỗi chờ chuyển trang (28/12/2026, người dùng yêu cầu Claude sửa). Đã commit (17aae40).
    - Chạy code 3b94e80: Edge 31/31, Firefox 30/31 (Leave_01 fail, ô Employee Name trống ở Add Entitlements).
    - Nguyên nhân: `clickAndWaitForPageLoad` chờ link vừa bấm stale, nhưng link trong menu con biến mất ngay khi menu đóng, lúc trang cũ vẫn còn;
      test gõ vào trang Leave List cũ rồi trang mới tải làm ô trống. Lặp lại được trên Firefox, có thể xảy ra ở mọi browser.
    - Sửa: chờ thẻ `html` của trang cũ stale; click qua `clickToElement` (có thử lại khi stale).
    - Sau khi sửa: Chrome, Firefox, Edge đều 31/31 (headless, chạy song song ở bản sao project); lặp lại thao tác gây lỗi trên Firefox 44 lần không lỗi.
- [x] Bước 20: tài liệu thiết kế `docs/thiet-ke-framework.md` (29/12/2026, Claude viết). Đã commit (09a632c).
    - Gồm: mục tiêu, sơ đồ các tầng, quyết định thiết kế, vòng đời scenario, dữ liệu test, CI, kết quả PoC, thay đổi sau PoC, giới hạn, mở rộng.
    - README: bỏ 2 giới hạn đã cũ (Edge chưa chạy, lỗi ngày 31/12), thêm link tới tài liệu thiết kế.
    - Skill: mục Verify và bảng "Quyết định đã chốt" đổi sang giai đoạn 2 cho khớp code.
- [x] Bước 21: hướng dẫn sử dụng `docs/huong-dan-su-dung.md` (30/12/2026, người dùng yêu cầu Claude viết). Đã commit (f0794f2).
    - Gồm: cài đặt, cấu hình, chạy test, đọc báo cáo, viết test mới, lỗi thường gặp. README thêm link, sửa yêu cầu Maven 3.9+ thành 3.8+ (máy dùng 3.8.7).
    - Ví dụ "viết test mới" là module Directory, chỉ có trong tài liệu, chưa thêm vào project. Đã chạy ở bản sao: pass trên Chrome, Firefox, Edge (headless).
    - Đặc điểm site: ô Employee Name ở Directory không gợi ý khi gõ họ tên đầy đủ (gặp 1 lần), gõ họ rồi chọn đúng tên thì được.
    - Gõ sai tag thì Maven chạy 0 test mà vẫn BUILD SUCCESS.
- [x] Bước 22: báo cáo tổng kết `docs/bao-cao-tong-ket.md` (30/12/2026, người dùng yêu cầu Claude viết, cho task ngày 31/12). Chưa commit.
    - Gồm: tóm tắt, phạm vi, kết quả, đối chiếu kế hoạch, bài học, giới hạn, lộ trình áp dụng (viết chung, chưa gắn dự án; thời gian là ước lượng).
