from pages.base_page import BasePage

TABS = ("inicio", "sugerencias", "descubre", "social", "perfil")


class BottomBar(BasePage):
    def wait_loaded(self):
        for tab in TABS:
            self.visible(f"tab_{tab}")
        return self

    def open(self, tab):
        self.tap(f"tab_{tab}")

    def is_selected(self, tab):
        return self.visible(f"tab_{tab}").get_attribute("selected") == "true"

    def wait_selected(self, tab):
        self.wait.until(lambda d: self.is_selected(tab), message=f"la pestaña {tab} no quedó seleccionada")
