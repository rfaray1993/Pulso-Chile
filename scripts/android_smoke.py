import pathlib, re, subprocess, time, xml.etree.ElementTree as ET

OUT = pathlib.Path("build/emulator-evidence")
OUT.mkdir(parents=True, exist_ok=True)
PKG = "cl.pulso.app"
APK = "app/build/outputs/apk/debug/app-debug.apk"

def run(*args):
    return subprocess.run(args, check=True, capture_output=True).stdout

def adb(*args):
    return run("adb", *args)

def snapshot(label):
    for _ in range(3):
        adb("shell", "uiautomator", "dump", "/sdcard/pulso-window.xml")
        xml = adb("shell", "cat", "/sdcard/pulso-window.xml")
        try:
            root = ET.fromstring(xml)
            (OUT / (label + ".xml")).write_bytes(xml)
            (OUT / (label + ".png")).write_bytes(adb("exec-out", "screencap", "-p"))
            return root
        except ET.ParseError:
            time.sleep(1)
    raise AssertionError("No se pudo leer la jerarquía de Android")

def node(root, phrase):
    for n in root.iter():
        if phrase.casefold() in (n.get("text") or "").casefold():
            return n
    return None

def wait(label, phrase, present=True, timeout=20):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        root = snapshot(label)
        if (node(root, phrase) is not None) == present:
            return root
        time.sleep(1)
    raise AssertionError(f"{label}: texto {phrase!r} presente esperado={present}")

def tap(n):
    bounds = re.findall(r"\d+", n.get("bounds", ""))
    assert len(bounds) == 4, "Control sin coordenadas"
    x1, y1, x2, y2 = map(int, bounds)
    adb("shell", "input", "tap", str((x1+x2)//2), str((y1+y2)//2))

def launch():
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")

def home(label):
    root = wait(label, "Inicio")
    assert node(root, "Privacidad y tratamiento") is None, "La aceptación no persistió"
    return root

try:
    adb("install", "-r", APK)
    adb("shell", "pm", "clear", PKG)
    launch()
    root = wait("01-privacy", "Privacidad y tratamiento")
    assert node(root, "Inicio") is None, "Navegación visible antes de aceptar"
    button = node(root, "Aceptar y continuar")
    assert button is not None and button.get("enabled") == "false", "Aceptación habilitada sin consentimiento"
    tap(node(root, "Política de privacidad"))
    wait("02-document", "Política de privacidad")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    root = wait("03-return", "He leído y acepto")
    tap(node(root, "He leído y acepto"))
    root = wait("04-consent", "Aceptar y continuar")
    button = node(root, "Aceptar y continuar")
    assert button.get("enabled") == "true", "Aceptación no habilitada"
    tap(button)
    home("05-home")
    adb("shell", "am", "force-stop", PKG)
    launch()
    home("06-restart")
    adb("install", "-r", APK)
    launch()
    home("07-reinstall")
    (OUT / "result.txt").write_text("PASS: clean install, consent gate, document access, acceptance, restart, same-version reinstall\n")
except Exception as exc:
    (OUT / "result.txt").write_text("FAIL: " + str(exc) + "\n")
    try:
        snapshot("failure")
        (OUT / "logcat.txt").write_bytes(adb("logcat", "-d", "-t", "1000"))
    except Exception:
        pass
    raise
