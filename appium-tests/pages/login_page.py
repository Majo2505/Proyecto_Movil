from pages.base_page import BasePage


class LoginPage(BasePage):
    def wait_loaded(self):
        self.visible("login_email")
        self.visible("login_password")
        self.visible("login_submit")
        return self

    def enter_email(self, email):
        self.type_into("login_email", email)

    def enter_password(self, password):
        self.type_into("login_password", password)

    def submit(self):
        try:
            self.driver.hide_keyboard()
        except Exception:
            pass
        self.tap("login_submit")

    def login(self, email, password):
        self.enter_email(email)
        self.enter_password(password)
        self.submit()

    def error_text(self):
        return self.visible("login_error").text
