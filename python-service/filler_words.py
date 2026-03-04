import requests

SPRING_URL = "http://localhost:8080/api/filler-words/active"

FALLBACK_RU = ["ну", "вот", "типа", "как бы", "короче", "значит"]
FALLBACK_EN = ["um", "uh", "like", "you know", "basically"]

def get_filler_words() -> dict:
    try:
        response = requests.get(SPRING_URL, timeout=3)
        words = response.json()
        ru = [w["word"] for w in words if w["language"] == "ru"]
        en = [w["word"] for w in words if w["language"] == "en"]
        return {"ru": ru or FALLBACK_RU, "en": en or FALLBACK_EN}
    except Exception:
        return {"ru": FALLBACK_RU, "en": FALLBACK_EN}
