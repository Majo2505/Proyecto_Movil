from pages.base_page import BasePage

PRIMERA_TARJETA = "Respiración guiada"
ULTIMA_TARJETA = "Partido improvisado"


class SuggestionsPage(BasePage):
    def wait_loaded(self):
        self.visible_text("Sugerencias para tu descanso")
        self.visible_text(PRIMERA_TARJETA)
        return self
