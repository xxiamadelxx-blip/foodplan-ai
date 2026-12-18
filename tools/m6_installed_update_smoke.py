"""Install a real baseline APK, update it in-place, and verify the saved profile.

Both APKs are signed with a disposable per-run CI key. They are installed only
on the explicitly verified GitHub Actions emulator and never uploaded.
"""
import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import re
import subprocess
import time
import xml.etree.ElementTree as ET


PACKAGE = "com.foodplan.ai"
ACTIVITY = "com.foodplan.ai/.MainActivity"


def _run(argv, timeout=60):
    result = subprocess.run(argv, capture_output=True, text=True,
                           timeout=timeout, check=False)
    if result.returncode != 0:
        raise ValueError("COMMAND_FAILED: " + " ".join(map(str, argv)) +
                         ": " + (result.stderr or result.stdout)[-1200:])
    return result.stdout


def inspect_apk(apk: Path, aapt: Path, apksigner: Path):
    if not apk.is_file() or apk.stat().st_size < 1_000_000:
        raise ValueError("MISSING_OR_SMALL_APK")
    badging = _run([str(aapt), "dump", "badging", str(apk)], timeout=30)
    package = re.search(
        r"^package: name='([^']+)' versionCode='([0-9]+)' versionName='([^']*)'",
        badging, re.MULTILINE
    )
    activity = re.search(r"^launchable-activity: name='([^']+)'", badging,
                         re.MULTILINE)
    if package is None or activity is None:
        raise ValueError("APK_IDENTITY_OR_LAUNCHER_MISSING")
    if package.group(1) != PACKAGE:
        raise ValueError("WRONG_PACKAGE_ID")
    if re.search(r"^application-debuggable\b", badging, re.MULTILINE):
        raise ValueError("DEBUGGABLE_RELEASE_APK")
    signature = _run([
        str(apksigner), "verify", "--verbose", "--print-certs", str(apk)
    ], timeout=30)
    signers = re.findall(
        r"^Signer #([0-9]+) certificate SHA-256 digest:\s*([0-9a-fA-F:]{64,95})\s*$",
        signature, re.MULTILINE
    )
    if len(signers) != 1 or signers[0][0] != "1":
        raise ValueError("UNEXPECTED_SIGNER_SET")
    return {
        "package_name": package.group(1),
        "version_code": int(package.group(2)),
        "version_name": package.group(3),
        "launchable_activity": activity.group(1),
        "signer_sha256": signers[0][1].lower().replace(":", ""),
        "sha256": hashlib.sha256(apk.read_bytes()).hexdigest(),
        "bytes": apk.stat().st_size,
    }


def validate_update_pair(baseline, current):
    if baseline["package_name"] != current["package_name"]:
        raise ValueError("BASELINE_APPLICATION_ID_MISMATCH")
    if baseline["signer_sha256"] != current["signer_sha256"]:
        raise ValueError("BASELINE_SIGNER_MISMATCH")
    if baseline["version_code"] >= current["version_code"]:
        raise ValueError("CURRENT_VERSION_CODE_NOT_NEWER")
    return True


def validate_baseline_evidence(evidence, baseline, current, expected_baseline_sha):
    """Bind the installed APK pair to the source-baseline gate evidence."""
    if evidence.get("package_name") != PACKAGE:
        raise ValueError("BASELINE_EVIDENCE_PACKAGE_MISMATCH")
    if evidence.get("baseline_source_sha") != expected_baseline_sha:
        raise ValueError("BASELINE_EVIDENCE_SOURCE_SHA_MISMATCH")
    if evidence.get("baseline_version_code") != baseline["version_code"]:
        raise ValueError("BASELINE_EVIDENCE_APK_VERSION_MISMATCH")
    if evidence.get("current_version_code") != current["version_code"]:
        raise ValueError("CURRENT_EVIDENCE_APK_VERSION_MISMATCH")
    if evidence.get("baseline_version_code_is_test_override") is not False:
        raise ValueError("BASELINE_VERSION_CODE_TEST_OVERRIDE")
    if evidence.get("actual_main_to_candidate_version_increase") is not True:
        raise ValueError("ACTUAL_MAIN_TO_CANDIDATE_VERSION_INCREASE_UNPROVEN")
    if baseline["version_code"] >= current["version_code"]:
        raise ValueError("CURRENT_VERSION_CODE_NOT_NEWER_THAN_MAIN")
    return True


def _adb(*args, timeout=60, check=True):
    cmd = ["adb", *map(str, args)]
    result = subprocess.run(cmd, capture_output=True, text=True,
                            timeout=timeout, check=False)
    if check and result.returncode != 0:
        raise RuntimeError("ADB_FAILED: " + " ".join(cmd[1:]) + ": " +
                           (result.stderr or result.stdout)[-1200:])
    return (result.stdout + result.stderr).strip()


def _read_ui():
    _adb("shell", "uiautomator", "dump", "/sdcard/foodplan-m6-ui.xml",
         timeout=45)
    xml = _adb("exec-out", "cat", "/sdcard/foodplan-m6-ui.xml", timeout=20)
    return xml, [node.attrib for node in ET.fromstring(xml).iter("node")]


def _matches(node, text):
    return any(text in node.get(key, "")
               for key in ("text", "content-desc", "hint"))


def _field_matches_label(nodes, field, label):
    """Match a focused editable node to either its hint or visible label."""
    if _matches(field, label):
        return True
    for anchor in nodes:
        if not _matches(anchor, label):
            continue
        try:
            label_center = _center(anchor.get("bounds", ""))
        except RuntimeError:
            continue
        if _contains_point(field.get("bounds", ""), label_center):
            return True
    return False


def _is_focused_editable(node):
    return (_is_editable(node) and
            node.get("focused") == "true" and
            node.get("enabled", "true") == "true")


def _is_editable(node):
    return node.get("class") in ("android.widget.EditText",
                                  "android.widget.AutoCompleteTextView")


def _contains_point(bounds, point):
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
    if match is None:
        return False
    left, top, right, bottom = map(int, match.groups())
    x, y = point
    return left <= x < right and top <= y < bottom


def _select_tap_node(nodes, text):
    matching = [node for node in nodes if _matches(node, text)]
    if not matching:
        raise RuntimeError("UI_CONTROL_NOT_FOUND: " + text)

    # Compose can expose a TextField label as a separate TextView. Prefer the
    # editable node that contains the label's center so a tap focuses input,
    # not the decorative label that happens to carry the same text.
    for anchor in reversed(matching):
        try:
            point = _center(anchor.get("bounds", ""))
        except RuntimeError:
            continue
        editable = [node for node in nodes if _is_editable(node) and
                    _contains_point(node.get("bounds", ""), point)]
        if editable:
            return min(editable, key=lambda node: _bounds_area(node.get("bounds", "")))
        clickable = [node for node in nodes
                     if node.get("clickable") == "true" and
                     node.get("enabled", "true") == "true" and
                     _contains_point(node.get("bounds", ""), point)]
        if clickable:
            return min(clickable, key=lambda node: _bounds_area(node.get("bounds", "")))
    return matching[-1]


def _bounds_area(bounds):
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
    if match is None:
        return 2**31
    left, top, right, bottom = map(int, match.groups())
    return max(0, right - left) * max(0, bottom - top)


def _bounds_rect(bounds):
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
    if match is None:
        raise RuntimeError("UI_CONTROL_HAS_INVALID_BOUNDS")
    return tuple(map(int, match.groups()))


def _scroll_delta(target_bounds, viewport_bounds):
    """Return the finger direction and distance needed to reveal a clipped node."""
    _, target_top, _, target_bottom = _bounds_rect(target_bounds)
    _, viewport_top, _, viewport_bottom = _bounds_rect(viewport_bounds)
    if target_top < viewport_top:
        return ("down", viewport_top - target_top + 24)
    if target_bottom > viewport_bottom:
        return ("up", target_bottom - viewport_bottom + 24)
    return None


def _scroll_target_into_view(nodes, target, label):
    if not _is_editable(target):
        return nodes, target
    for _ in range(4):
        target_bounds = target.get("bounds", "")
        target_left, _, target_right, _ = _bounds_rect(target_bounds)
        viewports = []
        for node in nodes:
            if node.get("scrollable") != "true":
                continue
            left, top, right, bottom = _bounds_rect(node.get("bounds", ""))
            if target_right > left and target_left < right:
                viewports.append((node, (left, top, right, bottom)))
        if not viewports:
            return nodes, target

        viewport, (left, top, right, bottom) = min(
            viewports, key=lambda item: _bounds_area(item[0].get("bounds", "")))
        action = _scroll_delta(target_bounds, viewport.get("bounds", ""))
        if action is None:
            return nodes, target

        direction, distance = action
        x = (left + right) // 2
        if direction == "up":
            start_y = bottom - 30
            end_y = max(top + 30, start_y - distance)
        else:
            start_y = top + 30
            end_y = min(bottom - 30, start_y + distance)
        _adb("shell", "input", "swipe", str(x), str(start_y), str(x),
             str(end_y), "300")
        time.sleep(0.25)
        _, nodes = _read_ui()
        target = _select_tap_node(nodes, label)

    target_left, _, target_right, _ = _bounds_rect(target.get("bounds", ""))
    if any(node.get("scrollable") == "true" and
           target_right > _bounds_rect(node.get("bounds", ""))[0] and
           target_left < _bounds_rect(node.get("bounds", ""))[2] and
           _scroll_delta(target.get("bounds", ""), node.get("bounds", ""))
           for node in nodes):
        raise RuntimeError("UI_CONTROL_NOT_FULLY_VISIBLE: " + label)
    return nodes, target


def _await_text(text, seconds=45):
    deadline = time.monotonic() + seconds
    last = ""
    while time.monotonic() < deadline:
        try:
            last, nodes = _read_ui()
            if any(_matches(node, text) for node in nodes):
                return nodes
        except (RuntimeError, ET.ParseError):
            pass
        time.sleep(1)
    raise RuntimeError("UI_TEXT_NOT_FOUND: " + text + "; " + last[-900:])


def _center(bounds):
    m = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
    if m is None:
        raise RuntimeError("UI_CONTROL_HAS_INVALID_BOUNDS")
    x1, y1, x2, y2 = map(int, m.groups())
    if x2 <= x1 or y2 <= y1:
        raise RuntimeError("UI_CONTROL_HAS_EMPTY_BOUNDS")
    return (x1 + x2) // 2, (y1 + y2) // 2


def _tap(nodes, text):
    target = _select_tap_node(nodes, text)
    nodes, target = _scroll_target_into_view(nodes, target, text)
    x, y = _center(target.get("bounds", ""))
    print("UI_TAP_TARGET " + text + " " + json.dumps(
        {key: target.get(key) for key in ("class", "text", "hint", "bounds",
                                          "clickable", "focusable", "enabled")},
        ensure_ascii=False))
    _adb("shell", "input", "tap", str(x), str(y))
    return x, y


def _await_focused_field(label, point, seconds=10):
    deadline = time.monotonic() + seconds
    last = ""
    last_nodes = []
    while time.monotonic() < deadline:
        try:
            last, nodes = _read_ui()
            last_nodes = nodes
            has_visible_label = any(_matches(node, label) for node in nodes)
            if any(_is_focused_editable(node) and
                   (_field_matches_label(nodes, node, label) or
                    (not has_visible_label and
                     _contains_point(node.get("bounds", ""), point)))
                   for node in nodes):
                return nodes
        except (RuntimeError, ET.ParseError):
            pass
        time.sleep(0.25)
    relevant = [node for node in last_nodes
                if _matches(node, label) or _is_editable(node) or
                _contains_point(node.get("bounds", ""), point)]
    raise RuntimeError("UI_FIELD_NOT_FOCUSED: " + label +
                       "; tap_point=" + repr(point) +
                       "; nodes=" + json.dumps(relevant[-20:], ensure_ascii=False) +
                       "; hierarchy_tail=" + last[-500:])


def _await_focused_field_value(label, value, point, seconds=10):
    deadline = time.monotonic() + seconds
    last = ""
    while time.monotonic() < deadline:
        try:
            last, nodes = _read_ui()
            has_visible_label = any(_matches(node, label) for node in nodes)
            if any(_is_focused_editable(node) and
                   (_field_matches_label(nodes, node, label) or
                    (not has_visible_label and
                     _contains_point(node.get("bounds", ""), point))) and
                   value in node.get("text", "")
                   for node in nodes):
                return nodes
        except (RuntimeError, ET.ParseError):
            pass
        time.sleep(0.25)
    raise RuntimeError("UI_FIELD_VALUE_NOT_ENTERED: " + label +
                       "=" + value + "; " + last[-900:])


def _enter_field(label, value):
    nodes = _await_text(label)
    point = _tap(nodes, label)
    _await_focused_field(label, point)
    _adb("shell", "input", "text", value)
    _await_focused_field_value(label, value, point)
    _adb("shell", "input", "keyevent", "4")
    _await_text(label)


def _save_baseline_profile():
    _adb("shell", "am", "start", "-W", "-n", ACTIVITY, timeout=60)
    nodes = _await_text("Шаг 1 из 5")
    _enter_field("Возраст, лет", "30")
    _enter_field("Рост, см", "175")
    _enter_field("Вес, кг", "75")
    for _ in range(2):
        nodes = _await_text("Далее")
        _tap(nodes, "Далее")
    _enter_field("Бюджет на 7 дней, ₽", "356")
    nodes = _await_text("Далее")
    _tap(nodes, "Далее")
    nodes = _await_text("Далее")
    _tap(nodes, "Далее")
    nodes = _await_text("Сохранить профиль")
    _tap(nodes, "Сохранить профиль")
    _await_text("Анкета сохранена на этом устройстве")


def run_update_smoke(baseline_apk: Path, current_apk: Path,
                     aapt: Path, apksigner: Path, baseline_sha: str,
                     baseline_evidence_path: Path):
    baseline = inspect_apk(baseline_apk, aapt, apksigner)
    current = inspect_apk(current_apk, aapt, apksigner)
    validate_update_pair(baseline, current)
    baseline_evidence = json.loads(
        baseline_evidence_path.read_text(encoding="utf-8")
    )
    validate_baseline_evidence(
        baseline_evidence, baseline, current, baseline_sha
    )

    emulated = [_adb("shell", "getprop", prop).strip()
                for prop in ("ro.kernel.qemu", "ro.boot.qemu")]
    if "1" not in emulated:
        raise RuntimeError("REFUSE_TO_INSTALL_APKS_OUTSIDE_EMULATOR")
    _adb("wait-for-device", timeout=90)
    _adb("uninstall", PACKAGE, timeout=90, check=False)
    old_install = _adb("install", str(baseline_apk), timeout=180)
    if "Success" not in old_install:
        raise RuntimeError("BASELINE_INSTALL_FAILED: " + old_install)
    _save_baseline_profile()

    _adb("shell", "am", "force-stop", PACKAGE)
    update_result = _adb("install", "-r", str(current_apk), timeout=180)
    if "Success" not in update_result:
        raise RuntimeError("IN_PLACE_UPDATE_FAILED: " + update_result)
    _adb("shell", "am", "start", "-W", "-n", ACTIVITY, timeout=60)
    nodes = _await_text("Продукты")
    _tap(nodes, "Настройки")
    nodes = _await_text("Цель: Поддержание")
    if any(_matches(node, "Шаг 1 из 4") or
           _matches(node, "Настроим питание один раз") for node in nodes):
        raise RuntimeError("SAVED_PROFILE_NOT_RESTORED_AFTER_UPDATE")

    return {
        "checked_at_utc": datetime.now(timezone.utc).isoformat(),
        "status": "PASS_EMULATOR_INSTALLED_VERSION_UPDATE_AND_PROFILE_RESTORE",
        "device_type": "EMULATOR",
        "physical_device_verified": False,
        "package_name": PACKAGE,
        "baseline_source_sha": baseline_sha,
        "baseline_version_code": baseline["version_code"],
        "updated_version_code": current["version_code"],
        "baseline_version_code_test_override": baseline_evidence[
            "baseline_version_code_is_test_override"
        ],
        "actual_main_to_candidate_version_increase": baseline_evidence[
            "actual_main_to_candidate_version_increase"
        ],
        "baseline_apk_sha256": baseline["sha256"],
        "updated_apk_sha256": current["sha256"],
        "ephemeral_signer_sha256": current["signer_sha256"],
        "signer_scope": "EPHEMERAL_PER_CI_RUN",
        "same_signer_verified": True,
        "adb_install_replace_succeeded": True,
        "saved_profile_restored_after_update": True,
        "synthetic_profile_fixture_used": True,
        "persistent_release_signer_verified": False,
        "public_release_gate": "BLOCKED",
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--baseline-apk", required=True)
    parser.add_argument("--current-apk", required=True)
    parser.add_argument("--aapt", required=True)
    parser.add_argument("--apksigner", required=True)
    parser.add_argument("--baseline-sha", required=True)
    parser.add_argument("--baseline-evidence", required=True)
    parser.add_argument("--output", required=True)
    args = parser.parse_args()
    evidence = run_update_smoke(
        Path(args.baseline_apk), Path(args.current_apk),
        Path(args.aapt), Path(args.apksigner), args.baseline_sha,
        Path(args.baseline_evidence)
    )
    output = Path(args.output)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(evidence, indent=2) + "\n", encoding="utf-8")
    print("M6 installed update:", evidence["status"],
          "; profile restored:", evidence["saved_profile_restored_after_update"])


if __name__ == "__main__":
    main()
