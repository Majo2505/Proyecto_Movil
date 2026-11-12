from io import BytesIO

from PIL import Image


def background_color(driver, x_fraction=0.02, y_fraction=0.5):
    image = Image.open(BytesIO(driver.get_screenshot_as_png())).convert("RGB")
    width, height = image.size
    return image.getpixel((int(width * x_fraction), int(height * y_fraction)))


def brightness(color):
    red, green, blue = color
    return (red * 299 + green * 587 + blue * 114) // 1000
