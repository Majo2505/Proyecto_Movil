from pages.base_page import BasePage
from utils.pixels import background_color, brightness

CONFIRMAR_CIERRE = "¿Cerrar sesión?"
CERRAR_SESION = "Cerrar sesión"


class ProfilePage(BasePage):
    def wait_loaded(self):
        self.visible_text("Sesión iniciada")
        return self

    def open_schedule(self):
        self.tap("profile_schedule")

    def select_theme(self, mode):
        self.reveal(f"profile_theme_{mode}").click()

    def is_theme_selected(self, mode):
        radio = self.reveal(f"profile_theme_{mode}")
        return radio.get_attribute("checked") == "true" or radio.get_attribute("selected") == "true"

    def wait_theme_selected(self, mode):
        self.wait.until(lambda d: self.is_theme_selected(mode), message=f"el tema {mode} no quedó seleccionado")

    def background_brightness(self):
        return brightness(background_color(self.driver))

    def wait_background_lighter_than(self, level):
        self.wait.until(
            lambda d: self.background_brightness() > level,
            message=f"el fondo no superó el brillo {level}",
        )

    def wait_background_darker_than(self, level):
        self.wait.until(
            lambda d: self.background_brightness() < level,
            message=f"el fondo no bajó del brillo {level}",
        )

    def logout(self):
        self.reveal("profile_logout").click()
        self.visible_text(CONFIRMAR_CIERRE)
        self.tap_text(CERRAR_SESION)
