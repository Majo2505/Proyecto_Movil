from pages.base_page import BasePage

PRIMERA_TARJETA = "Deep Work"
ULTIMA_TARJETA = "Trote suave"


class SuggestionsPage(BasePage):
    def wait_loaded(self):
        self.visible_text("Sugerencias para tu descanso")
        self.visible_text(PRIMERA_TARJETA)
        return self
