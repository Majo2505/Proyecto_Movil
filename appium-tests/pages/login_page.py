from selenium.webdriver.support import expected_conditions as EC

from pages.base_page import BasePage, by_tag


class LoginPage(BasePage):
    def wait_loaded(self):
        self.visible("login_email")
        self.visible("login_password")
        self.visible("login_submit")
        return self

    def enter_email(self, email):
        if email:
            self.type_into("login_email", email)

    def enter_password(self, password):
        if password:
            self.type_into("login_password", password)

    def submit(self):
        self.hide_keyboard()
        self.wait.until(EC.element_to_be_clickable(by_tag("login_submit"))).click()

    def login(self, email, password):
        self.enter_email(email)
        self.enter_password(password)
        self.submit()

    def error_text(self):
        return self.visible("login_error").text

    def toggle_password(self):
        self.hide_keyboard()
        self.tap("login_toggle_password")

    def toggle_description(self):
        return self.inner_description(self.visible("login_toggle_password"))

    def password_text(self):
        return self.visible("login_password").text

    def wait_password_masked(self, password):
        self.wait.until(lambda d: self.password_text() != password, message="la clave sigue visible")

    def wait_password_shown(self, password):
        self.wait.until(lambda d: self.password_text() == password, message="la clave sigue oculta")
