import time

from appium.webdriver.common.appiumby import AppiumBy
from selenium.common.exceptions import NoSuchElementException, StaleElementReferenceException
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

import config


def selector(expression):
    return (AppiumBy.ANDROID_UIAUTOMATOR, f"new UiSelector(){expression}")


def by_tag(tag):
    return selector(f'.resourceId("{tag}")')


def by_tag_pattern(pattern):
    return selector(f'.resourceIdMatches("{pattern}")')


def by_text(text):
    return selector(f'.text("{text}")')


def by_description(description):
    return selector(f'.description("{description}")')


class BasePage:
    def __init__(self, driver):
        self.driver = driver
        self.wait = WebDriverWait(driver, config.EXPLICIT_WAIT)

    def visible(self, tag):
        return self.wait.until(EC.visibility_of_element_located(by_tag(tag)))

    def visible_text(self, text):
        return self.wait.until(EC.visibility_of_element_located(by_text(text)))

    def present(self, tag):
        return len(self.driver.find_elements(*by_tag(tag))) > 0

    def present_text(self, text):
        return len(self.driver.find_elements(*by_text(text))) > 0

    def gone(self, tag):
        return self.wait.until(EC.invisibility_of_element_located(by_tag(tag)))

    def gone_text(self, text):
        return self.wait.until(EC.invisibility_of_element_located(by_text(text)))

    def present_description(self, description):
        return len(self.driver.find_elements(*by_description(description))) > 0

    def tap_description(self, description):
        self.wait.until(EC.visibility_of_element_located(by_description(description))).click()

    def until(self, condition, message, timeout=None):
        WebDriverWait(self.driver, timeout or config.EXPLICIT_WAIT).until(lambda d: condition(), message=message)

    def tap(self, tag):
        self.visible(tag).click()

    def tap_text(self, text):
        self.visible_text(text).click()

    def type_into(self, tag, text):
        field = self.visible(tag)
        field.click()
        field.send_keys(text)

    def elements_matching(self, pattern):
        return self.driver.find_elements(*by_tag_pattern(pattern))

    def first_matching(self, pattern):
        return self.wait.until(EC.presence_of_element_located(by_tag_pattern(pattern)))

    def swipe(self, direction, percent=0.5):
        size = self.driver.get_window_size()
        self.driver.execute_script(
            "mobile: swipeGesture",
            {
                "left": 0,
                "top": int(size["height"] * 0.25),
                "width": size["width"],
                "height": int(size["height"] * 0.5),
                "direction": direction,
                "percent": percent,
            },
        )

    def scroll(self, direction, percent=0.8):
        size = self.driver.get_window_size()
        self.driver.execute_script(
            "mobile: scrollGesture",
            {
                "left": 0,
                "top": int(size["height"] * 0.45),
                "width": size["width"],
                "height": int(size["height"] * 0.4),
                "direction": direction,
                "percent": percent,
            },
        )

    def long_click(self, element, duration=1500):
        self.driver.execute_script("mobile: longClickGesture", {"elementId": element.id, "duration": duration})

    def scroll_into_view(self, expression, down_swipes=15, up_swipes=30):
        locator = selector(expression)
        for direction, swipes in (("up", down_swipes), ("down", up_swipes)):
            for _ in range(swipes):
                found = self.driver.find_elements(*locator)
                if found:
                    return found[0]
                self.swipe(direction)
        found = self.driver.find_elements(*locator)
        if found:
            return found[0]
        raise NoSuchElementException(f"no se encontró {expression}")

    def with_retries(self, action, attempts=3):
        for attempt in range(attempts):
            try:
                return action()
            except (NoSuchElementException, StaleElementReferenceException):
                if attempt == attempts - 1:
                    raise
                time.sleep(2)

    def reveal(self, tag):
        def find():
            found = self.driver.find_elements(*by_tag(tag))
            if found:
                return found[0]
            return self.scroll_into_view(f'.resourceId("{tag}")')

        return self.with_retries(find)

    def reveal_text(self, text):
        def find():
            found = self.driver.find_elements(*by_text(text))
            if found:
                return found[0]
            return self.scroll_into_view(f'.text("{text}")')

        return self.with_retries(find)

    def inner_text(self, element):
        return element.find_element(AppiumBy.CLASS_NAME, "android.widget.TextView").text

    def inner_description(self, element):
        return element.find_element(AppiumBy.XPATH, ".//*[@content-desc!='']").get_attribute("content-desc")

    def dialog_fields(self, count):
        locator = (AppiumBy.CLASS_NAME, "android.widget.EditText")
        self.wait.until(lambda d: len(d.find_elements(*locator)) >= count)
        return self.driver.find_elements(*locator)[:count]

    def fill(self, field, text):
        field.click()
        field.clear()
        field.send_keys(text)

    def hide_keyboard(self):
        try:
            if self.driver.is_keyboard_shown():
                self.driver.hide_keyboard()
        except Exception:
            pass
