from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

import config


def by_tag(tag):
    return (AppiumBy.ANDROID_UIAUTOMATOR, f'new UiSelector().resourceId("{tag}")')


class BasePage:
    def __init__(self, driver):
        self.driver = driver
        self.wait = WebDriverWait(driver, config.EXPLICIT_WAIT)

    def visible(self, tag):
        return self.wait.until(EC.visibility_of_element_located(by_tag(tag)))

    def present(self, tag):
        return len(self.driver.find_elements(*by_tag(tag))) > 0

    def gone(self, tag):
        return self.wait.until(EC.invisibility_of_element_located(by_tag(tag)))

    def tap(self, tag):
        self.visible(tag).click()

    def type_into(self, tag, text):
        field = self.visible(tag)
        field.click()
        field.send_keys(text)
