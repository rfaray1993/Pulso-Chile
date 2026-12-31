import pathlib, re, subprocess, time, xml.etree.ElementTree as ET

OUT = pathlib.Path("build/emulator-evidence")
OUT.mkdir(parents=True, exist_ok=True)
PKG = "cl.pulso.app"
APK = "app/build/outputs/apk/debug/app-debug.apk"

def run(*args):
    return subprocess.run(args, check=True, capture_output=True, timeout=45).stdout

def adb(*args):
    return run("adb", *args)

def snapshot(label):
    for _ in range(6):
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/pulso-window.xml")
            xml = adb("shell", "cat", "/sdcard/pulso-window.xml")
            root = ET.fromstring(xml)
            (OUT / (label + ".xml")).write_bytes(xml)
            (OUT / (label + ".png")).write_bytes(adb("exec-out", "screencap", "-p"))
            return root
        except (ET.ParseError, subprocess.SubprocessError):
            time.sleep(1)
    raise AssertionError("No se pudo leer la jerarquía de Android")

def node(root, phrase):
    q = " ".join(phrase.casefold().split())
    nodes = list(root.iter())
    def values(n):
        return [" ".join((n.get(k) or "").casefold().split()) for k in ("text","content-desc")]
    for n in nodes:
        if n.get("clickable") == "true" and q in values(n):
            return n
    for n in nodes:
        if q in values(n):
            return n
    for n in nodes:
        if n.get("clickable") == "true" and any(q in v for v in values(n)):
            return n
    for n in nodes:
        if any(q in v for v in values(n)):
            return n
    return None

def diagnostic(root):
    return " | ".join(f"{n.get('text','')} [{n.get('content-desc','')}] {n.get('bounds','')}" for n in root.iter() if n.get("text") or n.get("content-desc"))

def wait(label, phrase, present=True, timeout=20):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        root = snapshot(label)
        if (node(root, phrase) is not None) == present:
            return root
        time.sleep(1)
    print("UI FAILURE", label, diagnostic(root), flush=True)
    raise AssertionError(f"{label}: texto {phrase!r} presente esperado={present}")

def tap(n):
    bounds = re.findall(r"\d+", n.get("bounds", ""))
    assert len(bounds) == 4, "Control sin coordenadas"
    x1, y1, x2, y2 = map(int, bounds)
    adb("shell", "input", "tap", str((x1+x2)//2), str((y1+y2)//2))

def seek(label, phrase, attempts=20, reverse=False):
    for i in range(attempts):
        root = snapshot(label)
        target = node(root, phrase)
        if target is not None:
            bounds = list(map(int, re.findall(r"\d+", target.get("bounds", ""))))
            if len(bounds) == 4 and bounds[2] > bounds[0] and bounds[3] > bounds[1]:
                return root, target
        scroll = next((n for n in root.iter() if n.get("scrollable") == "true"), None)
        if scroll is not None:
            x1,y1,x2,y2 = map(int,re.findall(r"\d+",scroll.get("bounds","")))
            x=(x1+x2)//2; top=y1+(y2-y1)//5; bottom=y2-(y2-y1)//5
        else:
            x,top,bottom=500,400,1500
        up = (i < attempts//2) != reverse
        adb("shell","input","swipe",str(x),str(bottom if up else top),str(x),str(top if up else bottom),"350")
        time.sleep(0.4)
    raise AssertionError(f"{label}: control no visible {phrase!r}")

def click_visible(label, phrase):
    root, target = seek(label, phrase)
    tap(target)
    time.sleep(0.7)
    return root

def back():
    adb("shell","input","keyevent","KEYCODE_BACK")
    time.sleep(0.5)

def described(root, phrase):
    return next((n for n in root.iter() if phrase.casefold() in (n.get("content-desc") or "").casefold()), None)

def focused(root):
    return next((n for n in root.iter() if n.get("focused") == "true"), None)

def wait_focus(label, hint, timeout=20):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        root = snapshot(label)
        target = focused(root)
        if target is not None and (target.get("hint") == hint or target.get("text") == hint):
            return root
        time.sleep(1)
    raise AssertionError(f"{label}: campo esperado {hint!r} no recibió foco")

def enter(n, value):
    tap(n)
    adb("shell", "input", "text", value)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")

def new_movement(label, kind):
    root = home(label + "-home")
    fab = described(root, "Nuevo movimiento")
    assert fab is not None, "No se encontró el acceso a nuevo movimiento"
    tap(fab)
    root = wait(label + "-types", "¿Qué movimiento quieres registrar?")
    tap(node(root, kind))
    return wait(label + "-form", "Nombre del movimiento")

def launch():
    # Resolve the app launcher component without invoking Pixel Launcher via monkey.
    component = adb("shell", "cmd", "package", "resolve-activity", "--brief", "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", PKG).decode().strip().splitlines()[-1].strip()
    assert component.startswith(PKG + "/"), "No se pudo resolver la actividad principal de PULSO"
    adb("shell", "am", "start", "-W", "-n", component)

def prepare_device():
    adb("wait-for-device")
    deadline = time.monotonic() + 120
    while time.monotonic() < deadline:
        boot = adb("shell", "getprop", "sys.boot_completed").decode().strip()
        if boot == "1":
            break
        time.sleep(2)
    else:
        raise AssertionError("INFRASTRUCTURE: Android no completó el arranque")
    adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
    adb("shell", "wm", "dismiss-keyguard")
    for setting in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        adb("shell", "settings", "put", "global", setting, "0")
    adb("shell", "am", "force-stop", "com.google.android.apps.nexuslauncher")
    adb("shell", "am", "force-stop", "com.android.launcher3")
    time.sleep(2)

def home(label):
    root = wait(label, "Inicio")
    assert node(root, "Privacidad y tratamiento") is None, "La aceptación no persistió"
    return root

try:
    prepare_device()
    adb("install", "-r", APK)
    adb("shell", "pm", "clear", PKG)
    launch()
    root = wait("01-privacy", "Privacidad y tratamiento")
    assert node(root, "Inicio") is None, "Navegación visible antes de aceptar"
    root, button = seek("01-accept-control", "Aceptar y continuar")
    assert button is not None and button.get("enabled") == "false", "Aceptación habilitada sin consentimiento"
    tap(node(root, "Política de privacidad"))
    wait("02-document", "Responsable: Taldev")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    root, _ = seek("03-return", "He leído y acepto")
    tap(node(root, "Tratamiento de información sensible"))
    wait("03-procedure", "Minimización: registra")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    root, consent = seek("03-both-documents", "He leído y acepto")
    tap(seek("04-checkbox", "He leído y acepto")[1])
    root, button = seek("04-consent", "Aceptar y continuar")
    assert button.get("enabled") == "true", "Aceptación no habilitada"
    tap(node(root, "He leído y acepto"))
    root, button = seek("04-withdraw", "Aceptar y continuar")
    assert button.get("enabled") == "false", "Desmarcar no bloqueó aceptación"
    tap(node(root, "He leído y acepto"))
    root, button = seek("04-reconsent", "Aceptar y continuar")
    tap(button)
    root = home("05-home")
    tap(node(root, "Configuración"))
    root = wait("05-settings-page", "Personaliza tu experiencia PULSO")
    root, doc = seek("05-settings", "Política de privacidad", reverse=True)
    root, procedure = seek("05-settings-procedure", "Tratamiento de información sensible")
    assert procedure is not None, "Falta procedimiento en configuración"
    root, doc = seek("05-settings-policy-return", "Política de privacidad", reverse=True)
    tap(doc)
    wait("05-settings-document", "Responsable: Taldev")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    root = home("05-settings-return")
    adb("shell", "am", "force-stop", PKG)
    launch()
    home("06-restart")
    adb("install", "-r", APK)
    launch()
    home("07-reinstall")
    # Flujo real del formulario: validación obligatoria y cancelación sin guardar.
    for kind in ("Ingreso", "Egreso", "Traslado"):
        label = "08-" + kind.lower()
        root = new_movement(label, kind)
        assert node(root, "Monto por ocurrencia") is not None, kind + ": falta campo monto"
        root, save = seek(label + "-save-empty", "Guardar movimiento")
        tap(save)
        root = wait_focus(label + "-required-name", "Ej.: Sueldo, arriendo, ahorro")
        assert focused(root) is not None, kind + ": no se mantuvo el foco de validación"
        enter(focused(root), "PruebaTemporal")
        root, save = seek(label + "-save-zero", "Guardar movimiento")
        tap(save)
        root = wait_focus(label + "-required-amount", "0")
        assert focused(root) is not None, kind + ": no se mantuvo el foco de validación del monto"
        root, cancel = seek(label + "-cancel", "Cancelar")
        tap(cancel)
        root = home(label + "-cancelled")
        assert node(root, "PruebaTemporal") is None, kind + ": cancelación dejó movimiento visible"
    # Navegación y módulos de lectura: cada pantalla se abre realmente en el emulador.
    root=home("09-navigation-home")
    click_visible("09-projection-tab","Proyección")
    root=wait("09-projection","Análisis del período")
    for phrase in ("Evolución financiera acumulada","Comparación de escenarios","Proyección patrimonial","Meses críticos"):
        seek("09-projection-"+phrase[:12],phrase)
    click_visible("09-projection-info","Cómo leer la proyección")
    wait("09-projection-info-open","Balance Mensual")
    click_visible("09-projection-info-close","Entendido")
    back()
    root=home("10-home-return")
    click_visible("10-settings-tab","Configuración")
    wait("10-settings","Personaliza tu experiencia PULSO")
    click_visible("10-appearance","Apariencia ›")
    wait("10-appearance-page","Modo de visualización")
    for phrase in ("Día","Noche","PULSO","TALDEV"):
        seek("10-appearance-"+phrase,phrase)
    back()
    home("10-appearance-return-home")
    click_visible("10-settings-return-tab","Configuración")
    wait("10-settings-return","Personaliza tu experiencia PULSO")
    click_visible("10-accounts","Administrar cuentas")
    wait("10-accounts-page","Cuentas y subcuentas")
    seek("10-account-create","+ Nueva cuenta")
    click_visible("10-account-existing","Cuenta Scotiabank")
    wait("10-account-actions","Editar cuenta")
    for phrase in ("Eliminar cuenta","Nueva subcuenta","Ver detalle de flujos"):
        seek("10-account-action-"+phrase[:12],phrase)
    back()
    wait("10-settings-after-account","Personaliza tu experiencia PULSO")
    click_visible("10-categories-income","Categorías de ingresos")
    wait("10-categories-income-page","Nueva clasificación")
    seek("10-category-search","Buscar")
    back()
    wait("10-settings-after-income","Personaliza tu experiencia PULSO")
    click_visible("10-categories-expense","Categorías de egresos")
    wait("10-categories-expense-page","Nueva clasificación")
    back()
    wait("10-settings-after-expense","Personaliza tu experiencia PULSO")
    click_visible("10-indicators","Seleccionar indicadores")
    wait("10-indicators-dialog","Seleccionar todos")
    click_visible("10-indicators-cancel","Cancelar")
    wait("10-settings-after-indicators","Personaliza tu experiencia PULSO")
    seek("10-notifications","Activar recordatorios")
    seek("10-currency","Cambiar moneda principal")
    click_visible("10-currency","Cambiar moneda principal")
    wait("10-currency-dialog","Moneda principal")
    click_visible("10-currency-cancel","Cancelar")
    wait("10-settings-after-currency","Personaliza tu experiencia PULSO")
    click_visible("10-backups","Restaurar respaldo local")
    root=snapshot("10-backups-dialog")
    assert node(root,"Respaldos locales") is not None or node(root,"Aún no hay respaldos") is not None
    click_visible("10-backups-cancel","Cancelar")
    wait("10-settings-after-backups","Personaliza tu experiencia PULSO")
    back()
    home("10-final-home")
    (OUT / "result.txt").write_text("PASS: clean install, consent, documents, restart, reinstall, movement validation/cancellation, projection and help, appearance, accounts, categories, indicators, notifications, currency, backups\n")
except Exception as exc:
    (OUT / "result.txt").write_text("FAIL: " + str(exc) + "\n")
    try:
        root = snapshot("failure")
        print("FINAL UI", diagnostic(root), flush=True)
        (OUT / "logcat.txt").write_bytes(adb("logcat", "-d", "-t", "1000"))
    except Exception:
        pass
    raise
