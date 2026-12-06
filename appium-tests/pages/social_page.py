import re
import time

from selenium.common.exceptions import NoSuchElementException

from pages.base_page import BasePage

UNIRSE = "Unirse"
UNIDO = "Unido"


class SocialPage(BasePage):
    def wait_loaded(self):
        self.visible("social_fab")
        self.first_matching("social_join_.*")
        return self

    def first_activity_id(self):
        resource_id = self.first_matching("social_join_.*").get_attribute("resource-id")
        return resource_id.rsplit("_", 1)[-1]

    def button_text(self, activity_id):
        def read():
            button = self.reveal(f"social_join_{activity_id}")
            try:
                return self.inner_text(button)
            except NoSuchElementException:
                self.swipe("up", 0.3)
                raise

        return self.with_retries(read)

    def people(self, activity_id):
        text = self.with_retries(lambda: self.reveal(f"social_people_{activity_id}").text)
        return int(re.search(r"\d+", text).group())

    def stable_people(self, activity_id, quiet_seconds=2.0):
        last = self.people(activity_id)
        since = time.monotonic()
        while time.monotonic() - since < quiet_seconds:
            time.sleep(0.5)
            current = self.people(activity_id)
            if current != last:
                last = current
                since = time.monotonic()
        return last

    def toggle(self, activity_id):
        self.with_retries(lambda: self.reveal(f"social_join_{activity_id}").click())

    def wait_button(self, activity_id, expected):
        self.wait.until(
            lambda d: self.button_text(activity_id) == expected,
            message=f"el botón de la actividad {activity_id} no pasó a {expected}",
        )

    def wait_people(self, activity_id, expected):
        self.wait.until(
            lambda d: self.people(activity_id) == expected,
            message=f"el contador de la actividad {activity_id} no llegó a {expected}",
        )

    def ensure_not_joined(self, activity_id):
        self.stable_people(activity_id)
        if self.button_text(activity_id) == UNIDO:
            self.toggle(activity_id)
            self.wait_button(activity_id, UNIRSE)

    def leave_all(self):
        self.stable_people(self.first_activity_id())
        ids = [button.get_attribute("resource-id").rsplit("_", 1)[-1] for button in self.elements_matching("social_join_.*")]
        for activity_id in ids:
            if self.button_text(activity_id) == UNIDO:
                self.toggle(activity_id)
                self.wait_button(activity_id, UNIRSE)

    def open_create_dialog(self):
        self.tap("social_fab")
        return self.dialog_fields(4)

    def create_activity(self, title, place, minutes, description=""):
        fields = self.open_create_dialog()
        self.fill(fields[0], title)
        if description:
            self.fill(fields[1], description)
        self.fill(fields[2], place)
        self.fill(fields[3], minutes)
        self.tap_text("Crear")

    def activity_id_by_title(self, title):
        def read():
            element = self.reveal_text(title)
            resource_id = element.get_attribute("resource-id")
            if not resource_id or not resource_id.startswith("social_title_"):
                raise NoSuchElementException(f"la tarjeta de {title} todavía no expone su identificador")
            return resource_id.rsplit("_", 1)[-1]

        return self.with_retries(read, attempts=5)
