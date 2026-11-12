from pages.base_page import BasePage


class SchedulePage(BasePage):
    def wait_loaded(self):
        self.visible("schedule_fab")
        return self

    def class_names(self):
        return [row.text for row in self.elements_matching("class_name_.*")]

    def add_class(self, name, room, start, end):
        self.tap("schedule_fab")
        fields = self.dialog_fields(4)
        self.fill(fields[0], name)
        self.fill(fields[1], room)
        self.fill(fields[2], start)
        self.fill(fields[3], end)
        self.tap_text("Guardar")

    def wait_class(self, name):
        self.wait.until(lambda d: name in self.class_names(), message=f"la clase {name} no apareció")

    def wait_no_class(self, name):
        self.wait.until(lambda d: name not in self.class_names(), message=f"la clase {name} no se eliminó")

    def delete_class(self, name):
        for row in self.elements_matching("class_name_.*"):
            if row.text == name:
                class_id = row.get_attribute("resource-id").rsplit("_", 1)[-1]
                self.tap(f"class_delete_{class_id}")
                return
