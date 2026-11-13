import base64

import config


def save_screenshot(driver, name):
    config.SCREENSHOTS_DIR.mkdir(parents=True, exist_ok=True)
    path = config.SCREENSHOTS_DIR / f"{name}.png"
    driver.get_screenshot_as_file(str(path))
    return path


def start_video(driver):
    driver.start_recording_screen(timeLimit=180)


def save_video(driver, name):
    config.VIDEOS_DIR.mkdir(parents=True, exist_ok=True)
    path = config.VIDEOS_DIR / f"{name}.mp4"
    path.write_bytes(base64.b64decode(driver.stop_recording_screen()))
    return path
