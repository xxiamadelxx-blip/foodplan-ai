#!/usr/bin/env python3
"""Real ADB OS process-death + cold UI relaunch on an ANDROID EMULATOR only.

Normal connectedDebugAndroidTest verifies DataStore and Compose recreation,
but does not terminate the OS process. This independent host-side probe does:
generate and save a first-time week through the production UI, force-stop the
app, relaunch with a new PID, and compare all seven days and shopping with the
deterministic plan. It then checks repeated explicit feedback, a 3-day batch,
expired stock and a kitchen edit after separate cold relaunches. No AI or
secrets.
A physical phone remains a separately unverified release criterion.
"""
import argparse
from datetime import datetime, timezone
import json
from pathlib import Path
import re
import subprocess
import time
import xml.etree.ElementTree as ET

PACKAGE = "com.foodplan.ai"
COMPONENT = "com.foodplan.ai/.MainActivity"
RUNNER = "com.foodplan.ai.test/androidx.test.runner.AndroidJUnitRunner"
SEED_TEST = "com.foodplan.ai.M5ColdRestartSeedTest#prepareSavedWeekForExternalProcessRestart"


def adb(*args, timeout=60, check=True):
    cmd = ["adb", *args]
    completed = subprocess.run(cmd, capture_output=True, timeout=timeout, check=False)
    if check and completed.returncode != 0:
        message = (completed.stdout + completed.stderr).decode("utf-8", errors="replace")
        raise RuntimeError("ADB_FAILED " + " ".join(args) + ": " + message[-1400:])
    return completed.stdout.decode("utf-8", errors="replace").strip()


def xml_nodes(xml_content):
    root = ET.fromstring(xml_content)
    return [node.attrib for node in root.iter("node")]


def matches_text(node, expected):
    return any(expected in node.get(attr, "") for attr in ("text", "content-desc"))


def visible_shopping_rows(nodes):
    # UIAutomator exposes only what is visible after scrolling, not the
    # long list's heading above the viewport. Return distinct actual rows
    # so a short viewport can be scanned over multiple scroll positions.
    # The real Products screen now says "Купить 174 г" for unknown
    # retailer packaging and "По рецептам: 174 г" for verified packs.
    # Preserve the legacy wording in saved test fixtures, but require
    # actual numeric ingredient demand, not just generic buttons/headers.
    amount_pattern = re.compile(
        r"^(?:Купить|Нужно купить:|По рецептам:)\s*\d+\s*г(?:\s*по рецептам)?$"
    )
    rows = set()
    amounts = [
        (index, next((n.get(attr, "").strip()
                      for attr in ("text", "content-desc")
                      if amount_pattern.fullmatch(n.get(attr, "").strip())), ""))
        for index, n in enumerate(nodes)
    ]
    amounts = [(index, amount) for index, amount in amounts if amount]
    visible_text = [
        next((n.get(attr, "").strip() for attr in ("text", "content-desc")
              if n.get(attr, "").strip()), "")
        for n in nodes
    ]

    def is_product_label(text):
        if not text or amount_pattern.fullmatch(text) or "уп. по" in text:
            return False
        return not text.startswith((
            "FoodPlan AI", "Покупки на неделю", "Покупки на 7 дней",
            "Продукты на 7 дней", "На неделю:", "На ", "Купить ",
            "Нужно купить:", "По рецептам:", "Фасовка уточняется",
            "Дома:",
            "Ваша цена за упаковку", "Вес упаковки по этикетке",
            "Сохранить мою цену", "Оценка по вашей цене:",
            "Оценка учитывается", "Введённые фасовка", "Для этого продукта",
            "Цена магазина", "Изменить бюджет", "Продукты", "Рецепты",
            "Настройки", "Указать цену", "Изменить мою цену", "Скрыть ввод",
        ))

    for offset, (index, amount) in enumerate(amounts):
        next_amount = amounts[offset + 1][0] if offset + 1 < len(amounts) else len(nodes)
        # Verified package rows show pack count before "По рецептам";
        # unknown rows show the caveat after "Купить N г". Skip quantity,
        # price and screen controls when locating the ingredient label.
        label_index = next((candidate for candidate in range(index - 1, -1, -1)
                            if is_product_label(visible_text[candidate])), None)
        if label_index is None:
            continue
        label = visible_text[label_index]
        details = nodes[label_index:next_amount]
        # Pack count must be backed by an observed/user-confirmed package;
        # otherwise the UI explicitly says that packaging is unknown.
        has_purchase_basis = any(
            matches_text(n, "Фасовка уточняется") or matches_text(n, "уп. по")
            for n in details
        )
        if label and has_purchase_basis:
            rows.add((label, amount))
    return rows


def visible_row_has_label(rows, label):
    """Match a product label only when it has a real quantity/package row."""
    return any(name == label for name, _amount in rows)


def parse_week_meal_manifest(contents):
    """Parse a seven-day, ordered manifest emitted from the real DataStore plan."""
    days = [[] for _ in range(7)]
    occupied_slots = [set() for _ in range(7)]
    try:
        for line in contents.splitlines():
            if not line:
                continue
            day_raw, slot_raw, name = line.split("\t", 2)
            day, slot = int(day_raw), int(slot_raw)
            if day not in range(7) or slot < 0 or not name.strip():
                raise ValueError("invalid day, meal slot or recipe name")
            if slot in occupied_slots[day]:
                raise ValueError("duplicate meal slot")
            occupied_slots[day].add(slot)
            days[day].append((slot, name.strip()))
        if any(not entries for entries in days):
            raise ValueError("missing day")
        ordered = []
        for day, entries in enumerate(days):
            entries.sort(key=lambda entry: entry[0])
            if [slot for slot, _name in entries] != list(range(len(entries))):
                raise ValueError(f"unordered meal slots for day {day}")
            ordered.append([name for _slot, name in entries])
        return ordered
    except (ValueError, TypeError) as error:
        raise ValueError("INVALID_INITIAL_WEEK_MANIFEST: " + str(error)) from error


def assert_recipe_name_visible(nodes, day_index, recipe_name):
    if not any(matches_text(node, recipe_name) for node in nodes):
        raise RuntimeError(
            f"INITIAL_WEEK_MEALS_MISSING_AFTER_COLD_RELAUNCH: "
            f"day {day_index + 1}: {recipe_name}"
        )


def assert_restored_day_meals(day_index, recipe_names):
    """Reset to the week summary, then scan downward without fling-sized swipes."""
    await_ui_scrolling("За неделю по использованным количествам:",
                       direction="backward")
    for recipe_name in recipe_names:
        _xml, nodes = await_ui_scrolling(recipe_name, direction="forward")
        assert_recipe_name_visible(nodes, day_index, recipe_name)


def assert_shopping_labels_present(rows, expected_labels):
    observed = {name for name, _amount in rows}
    missing = sorted(set(expected_labels) - observed)
    if missing:
        raise RuntimeError(
            "INITIAL_WEEK_PURCHASES_MISSING_AFTER_COLD_RELAUNCH: " +
            ", ".join(missing[:12]) +
            "; visible rows: " + ", ".join(sorted(observed)[:24])
        )


def scan_shopping_rows(expected_labels, max_swipes=80):
    """Collect every expected purchase row using overlapping viewport swipes."""
    expected = set(expected_labels)
    observed_rows = set()
    if not expected:
        return observed_rows

    for attempt in range(max_swipes + 1):
        _xml, nodes = read_ui()
        if dismiss_emulator_launcher_anr(nodes):
            continue
        observed_rows.update(visible_shopping_rows(nodes))
        observed_labels = {name for name, _amount in observed_rows}
        if expected <= observed_labels:
            return observed_rows
        if attempt == max_swipes:
            break

        x1, y1, x2, y2, duration = vertical_scroll_gesture(nodes, "forward")
        adb("shell", "input", "swipe", str(x1), str(y1), str(x2), str(y2),
            str(duration))
        time.sleep(0.5)

    assert_shopping_labels_present(observed_rows, expected)
    return observed_rows


def assert_kitchen_plan_reconciled(nodes, stale_recipe_name, retained_recipe_name):
    """Fail if the cold-launched UI restores the removed-tool pin or drops a safe pin."""
    visible = "\n".join(
        value for node in nodes for value in (node.get("text", ""),
                                               node.get("content-desc", ""))
    )
    if stale_recipe_name in visible:
        raise RuntimeError("STALE_OVEN_RECIPE_RESTORED: " + stale_recipe_name)
    if retained_recipe_name not in visible:
        raise RuntimeError("COMPATIBLE_PIN_NOT_RESTORED: " + retained_recipe_name)


def assert_shopping_product_count(nodes, expected_count):
    """Check the user-facing grocery count against the replanned need rows."""
    pattern = re.compile(r"На \d+ чел\. · (\d+) продуктов")
    counts = {
        int(match.group(1))
        for node in nodes
        for value in (node.get("text", ""), node.get("content-desc", ""))
        if (match := pattern.search(value))
    }
    if expected_count not in counts:
        raise RuntimeError(
            "RECOMPUTED_SHOPPING_COUNT_MISMATCH: expected " +
            str(expected_count) + ", visible " + str(sorted(counts))
        )


def center(bounds):
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
    if not match:
        raise ValueError("INVALID_UI_BOUNDS")
    x1, y1, x2, y2 = map(int, match.groups())
    if x2 <= x1 or y2 <= y1:
        raise ValueError("EMPTY_UI_BOUNDS")
    return (x1 + x2) // 2, (y1 + y2) // 2


def read_ui():
    adb("shell", "uiautomator", "dump", "/sdcard/foodplan-m5-ui.xml", timeout=45)
    xml = adb("exec-out", "cat", "/sdcard/foodplan-m5-ui.xml", timeout=20)
    return xml, xml_nodes(xml)


def await_ui(needle, seconds=35):
    last_xml = ""
    end = time.monotonic() + seconds
    while time.monotonic() < end:
        try:
            last_xml, nodes = read_ui()
            if dismiss_emulator_launcher_anr(nodes):
                continue
            if any(matches_text(n, needle) for n in nodes):
                return last_xml, nodes
        except (RuntimeError, ET.ParseError):
            pass
        time.sleep(1)
    raise RuntimeError("UI_NOT_FOUND: " + needle + "; XML: " + last_xml[-1000:])


def open_tab(nodes, label, screen_title):
    """Tap an accessible tab and wait until its page is rendered before scrolling."""
    tap_label(nodes, label)
    return await_ui(screen_title)


def _rect_area(bounds):
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
    if match is None:
        return 2**31
    left, top, right, bottom = map(int, match.groups())
    return max(0, right - left) * max(0, bottom - top)


def vertical_scroll_gesture(nodes, direction):
    """Return a short, slow swipe contained by the visible vertical scroll view."""
    if direction not in {"forward", "backward"}:
        raise ValueError("INVALID_SCROLL_DIRECTION")
    viewports = [node for node in nodes
                 if node.get("scrollable") == "true" and
                 "ScrollView" in node.get("class", "") and
                 "Horizontal" not in node.get("class", "")]
    if not viewports:
        raise RuntimeError("VERTICAL_SCROLL_VIEWPORT_MISSING")
    viewport = min(viewports, key=lambda node: _rect_area(node.get("bounds", "")))
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",
                         viewport.get("bounds", ""))
    if match is None:
        raise RuntimeError("VERTICAL_SCROLL_VIEWPORT_HAS_INVALID_BOUNDS")
    left, top, right, bottom = map(int, match.groups())
    viewport_height = bottom - top
    if right <= left or viewport_height < 180:
        raise RuntimeError("VERTICAL_SCROLL_VIEWPORT_HAS_EMPTY_BOUNDS")
    inset = min(40, viewport_height // 4)
    distance = min(120, viewport_height // 3)
    x = (left + right) // 2
    if direction == "forward":
        start_y = bottom - inset
        end_y = max(top + inset, start_y - distance)
    else:
        start_y = top + inset
        end_y = min(bottom - inset, start_y + distance)
    if start_y == end_y:
        raise RuntimeError("VERTICAL_SCROLL_GESTURE_HAS_EMPTY_DISTANCE")
    return x, start_y, x, end_y, 900


def await_ui_scrolling(needle, direction="forward", max_swipes=12):
    """Scroll the actual Android viewport until a real accessibility label appears."""
    if direction not in {"forward", "backward"}:
        raise ValueError("INVALID_SCROLL_DIRECTION")
    last_xml = ""
    for attempt in range(max_swipes + 1):
        last_xml, nodes = read_ui()
        if dismiss_emulator_launcher_anr(nodes):
            continue
        if any(matches_text(node, needle) for node in nodes):
            return last_xml, nodes
        if attempt == max_swipes:
            break
        x1, y1, x2, y2, duration = vertical_scroll_gesture(nodes, direction)
        adb("shell", "input", "swipe", str(x1), str(y1), str(x2), str(y2),
            str(duration))
        time.sleep(0.5)
    raise RuntimeError("UI_NOT_FOUND_AFTER_SCROLL: " + needle + "; XML: " + last_xml[-1000:])


def await_day_tab(day_index, max_swipes=12):
    """Reveal a day chip using the horizontal strip's own viewport and swipe axis."""
    if day_index not in range(7):
        raise ValueError("INVALID_WEEK_DAY_INDEX")
    needle = f"День {day_index + 1}"
    last_xml = ""
    for attempt in range(max_swipes + 1):
        last_xml, nodes = read_ui()
        if dismiss_emulator_launcher_anr(nodes):
            continue
        if any(matches_text(node, needle) for node in nodes):
            return last_xml, nodes
        if attempt == max_swipes:
            break
        viewport = next((node for node in nodes
                         if node.get("class") == "android.widget.HorizontalScrollView"
                         and node.get("scrollable") == "true"), None)
        if viewport is None:
            raise RuntimeError("HORIZONTAL_DAY_TAB_VIEWPORT_MISSING: " + needle)
        match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",
                             viewport.get("bounds", ""))
        if match is None:
            raise RuntimeError("HORIZONTAL_DAY_TAB_VIEWPORT_HAS_INVALID_BOUNDS")
        left, top, right, bottom = map(int, match.groups())
        if right - left < 50 or bottom <= top:
            raise RuntimeError("HORIZONTAL_DAY_TAB_VIEWPORT_HAS_EMPTY_BOUNDS")
        y = (top + bottom) // 2
        adb("shell", "input", "swipe", str(right - 24), str(y),
            str(left + 24), str(y), "320")
        time.sleep(0.5)
    raise RuntimeError("DAY_TAB_NOT_FOUND_AFTER_HORIZONTAL_SCROLL: " + needle +
                       "; XML: " + last_xml[-1000:])


def tap_label(nodes, label):
    exact = [n for n in nodes if label in (n.get("text"), n.get("content-desc"))]
    candidates = exact or [n for n in nodes if matches_text(n, label)]
    if not candidates:
        raise RuntimeError("CONTROL_NOT_FOUND: " + label)
    # The most specific matching label node usually has its own visible bounds;
    # Android's gesture dispatch targets the clickable parent at that point.
    x, y = center(candidates[-1].get("bounds", ""))
    adb("shell", "input", "tap", str(x), str(y))


def dismiss_emulator_launcher_anr(nodes):
    """Wait out Android Emulator's launcher ANR without closing the tested app."""
    if not any(matches_text(node, "Pixel Launcher isn't responding") for node in nodes):
        return False
    tap_label(nodes, "Wait")
    time.sleep(2)
    return True


def pid():
    return adb("shell", "pidof", PACKAGE, check=False).strip()


def screenshot(path):
    completed = subprocess.run(["adb", "exec-out", "screencap", "-p"],
                               capture_output=True, timeout=25, check=False)
    if completed.returncode != 0 or not completed.stdout.startswith(b"\x89PNG"):
        raise RuntimeError("SCREENSHOT_FAILED")
    path.write_bytes(completed.stdout)


def assert_text_absent(nodes, text, failure_code):
    if any(matches_text(node, text) for node in nodes):
        raise RuntimeError(failure_code + ": " + text)


def capture_failure_diagnostics(output_dir: Path):
    """Keep Android's own ANR trace and recent logs beside failed UI evidence."""
    commands = {
        "last-anr.txt": ["adb", "shell", "dumpsys", "activity", "lastanr"],
        "logcat-main-system-events.txt": [
            "adb", "logcat", "-d", "-v", "threadtime", "-t", "3000",
            "-b", "main", "-b", "system", "-b", "events"
        ],
        "app-memory.txt": ["adb", "shell", "dumpsys", "meminfo", PACKAGE],
    }
    for filename, command in commands.items():
        try:
            completed = subprocess.run(command, capture_output=True, timeout=60,
                                       check=False)
            contents = (completed.stdout + completed.stderr).decode(
                "utf-8", errors="replace"
            )[-200_000:]
            (output_dir / filename).write_text(contents, encoding="utf-8")
        except Exception as error:
            (output_dir / filename).write_text(
                f"DIAGNOSTIC_CAPTURE_FAILED: {type(error).__name__}: {error}\n",
                encoding="utf-8"
            )


def run_probe(output_dir: Path):
    output_dir.mkdir(parents=True, exist_ok=True)
    evidence = {
        "checked_at_utc": datetime.now(timezone.utc).isoformat(),
        "device_type": "EMULATOR",
        "physical_android_verified": False,
        "user_data_used": False,
        "source": "REAL_ANDROID_ADB_UITEST_WITH_PROCESS_FORCE_STOP",
        "steps": []
    }
    last_xml = ""
    try:
        adb("wait-for-device", timeout=60)
        # Destructive pm clear is permitted ONLY on an Android emulator.
        emulated = [adb("shell", "getprop", prop)
                    for prop in ("ro.kernel.qemu", "ro.boot.qemu")]
        if "1" not in emulated:
            raise RuntimeError("REFUSE_DESTRUCTIVE_TEST_ON_NON_EMULATOR")
        evidence["steps"].append("emulator_identity_verified")
        apk = Path("android/app/build/outputs/apk/debug/app-debug.apk")
        android_test_apk = Path(
            "android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
        )
        for package_file in (apk, android_test_apk):
            if not package_file.is_file():
                raise RuntimeError("APK_MISSING: " + str(package_file))
            adb("install", "-r", str(package_file), timeout=120)
        adb("shell", "pm", "clear", PACKAGE)
        evidence["steps"].append("emulator_profile_isolated_from_previous_tests")

        # Start with a completed new-user profile but no selected week. The
        # production MainActivity must generate and persist the initial week.
        # The success message only appears after the real DataStore callback
        # confirms the write. A deterministic week manifest was prepared
        # before app launch and is used to compare the post-relaunch UI.
        first_week_seed = adb(
            "shell", "am", "instrument", "-w",
            "-e", "class",
            "com.foodplan.ai.M5ColdRestartSeedTest#prepareNewUserWithoutWeekForAutomaticSave",
            "-e", "foodplan_m5_initial_week_seed", "1", RUNNER, timeout=150
        )
        if not re.search(r"\bOK\s*\(1\s+test\)", first_week_seed) or "FAILURES" in first_week_seed:
            raise RuntimeError("INITIAL_WEEK_NO_WEEK_SEED_FAILED: " + first_week_seed[-1600:])
        evidence["steps"].append("new_user_profile_seeded_without_saved_week")
        adb("shell", "am", "start", "-W", "-n", COMPONENT, timeout=60)
        last_xml, nodes = await_ui("Покупки на неделю")
        last_xml, nodes = open_tab(nodes, "Рецепты", "Меню и рецепты")
        last_xml, nodes = await_ui("Меню на неделю сохранено.")
        screenshot(output_dir / "09-first-generated-week-saved.png")
        evidence["steps"].append("production_ui_confirms_first_week_datastore_save")
        meals_manifest = adb(
            "exec-out", "run-as", PACKAGE, "cat",
            "files/m5-initial-week-meals.txt"
        )
        first_week_meals = parse_week_meal_manifest(meals_manifest)
        if len(first_week_meals) != 7 or sum(map(len, first_week_meals)) != 21:
            raise RuntimeError("FIRST_GENERATED_WEEK_SHAPE_MISMATCH")
        shopping_manifest = adb(
            "exec-out", "run-as", PACKAGE, "cat",
            "files/m5-initial-week-shopping.txt"
        )
        expected_initial_shopping = [
            line.strip() for line in shopping_manifest.splitlines() if line.strip()
        ]
        if not expected_initial_shopping:
            raise RuntimeError("FIRST_GENERATED_WEEK_SHOPPING_MANIFEST_EMPTY")
        shopping_count_raw = adb(
            "exec-out", "run-as", PACKAGE, "cat",
            "files/m5-initial-week-shopping-count.txt"
        ).strip()
        if not shopping_count_raw.isdigit() or int(shopping_count_raw) != len(expected_initial_shopping):
            raise RuntimeError("FIRST_GENERATED_WEEK_SHOPPING_MANIFEST_COUNT_MISMATCH")
        expected_shopping_count = int(shopping_count_raw)
        evidence["steps"].append("deterministic_initial_week_manifest_ready_for_relaunch_comparison")
        evidence["initial_week_recipe_names"] = first_week_meals
        evidence["initial_week_shopping_product_count"] = expected_shopping_count

        first_pid = pid()
        if not re.fullmatch(r"\d+", first_pid):
            raise RuntimeError("FIRST_GENERATED_WEEK_APP_NOT_RUNNING_BEFORE_FORCE_STOP")
        evidence["initial_week_pid_before_stop"] = first_pid
        adb("shell", "am", "force-stop", PACKAGE)
        if pid():
            raise RuntimeError("FIRST_GENERATED_WEEK_FORCE_STOP_DID_NOT_KILL_PROCESS")
        evidence["steps"].append("adb_force_stop_after_initial_week_save")
        adb("shell", "am", "start", "-W", "-n", COMPONENT, timeout=60)
        last_xml, nodes = await_ui("Покупки на неделю")
        relaunched_pid = pid()
        if not re.fullmatch(r"\d+", relaunched_pid) or relaunched_pid == first_pid:
            raise RuntimeError("FIRST_GENERATED_WEEK_NO_DISTINCT_COLD_RELAUNCH_PID")
        if any(matches_text(node, "Настроим питание один раз") for node in nodes):
            raise RuntimeError("ONBOARDING_REAPPEARED_AFTER_INITIAL_WEEK_COLD_START")
        evidence["initial_week_pid_after_relaunch"] = relaunched_pid
        evidence["steps"].append("initial_week_profile_restored_in_new_process")
        last_xml, nodes = open_tab(nodes, "Рецепты", "Меню и рецепты")
        for day_index, recipe_names in enumerate(first_week_meals):
            last_xml, nodes = await_day_tab(day_index)
            day_label = f"День {day_index + 1}"
            tap_label(nodes, day_label)
            time.sleep(0.5)
            assert_restored_day_meals(day_index, recipe_names)
            evidence["steps"].append(
                f"initial_generated_day_{day_index + 1}_restored_with_same_meals"
            )
            if day_index in (0, 6):
                screenshot(output_dir / f"{10 + day_index}-first-week-day-{day_index + 1}-after-restart.png")

        last_xml, nodes = open_tab(nodes, "Продукты", "Покупки на неделю")
        assert_shopping_product_count(nodes, expected_shopping_count)
        visible_initial_rows = scan_shopping_rows(expected_initial_shopping)
        evidence["initial_week_shopping_visible_labels"] = sorted(
            {name for name, _amount in visible_initial_rows}
        )
        assert_shopping_labels_present(visible_initial_rows, expected_initial_shopping)
        evidence["steps"].append("initial_week_shopping_lines_match_after_cold_relaunch")
        screenshot(output_dir / "17-first-week-shopping-after-restart.png")

        # The original pantry/feedback fixture is kept separate from the
        # first-week persistence journey so both tests start from known data.
        adb("shell", "am", "force-stop", PACKAGE)
        adb("shell", "pm", "clear", PACKAGE)
        evidence["steps"].append("first_week_cold_restart_fixture_cleared_before_pantry_fixture")

        result = adb("shell", "am", "instrument", "-w",
                     "-e", "class", SEED_TEST, "-e", "foodplan_m5_seed", "1",
                     RUNNER, timeout=150)
        if not re.search(r"\bOK\s*\(1\s+test\)", result) or "FAILURES" in result:
            raise RuntimeError("FIXTURE_INSTRUMENTATION_NOT_PASS: " + result[-1600:])
        evidence["steps"].append("saved_real_three_day_batch_in_android_datastore")
        pantry_covered_label = adb("exec-out", "run-as", PACKAGE, "cat",
                                   "files/m5-pantry-covered-label.txt").strip()
        if not pantry_covered_label:
            raise RuntimeError("PANTRY_COVERED_PRODUCT_LABEL_MISSING_FROM_SEED")
        evidence["pantry_covered_product_label"] = pantry_covered_label
        expired_pantry_label = adb("exec-out", "run-as", PACKAGE, "cat",
                                   "files/m5-expired-pantry-label.txt").strip()
        expired_pantry_warning = adb("exec-out", "run-as", PACKAGE, "cat",
                                     "files/m5-expired-pantry-warning.txt").strip()
        if not expired_pantry_label or not expired_pantry_warning:
            raise RuntimeError("EXPIRED_PANTRY_WARNING_MARKERS_MISSING_FROM_SEED")
        evidence["expired_pantry_product_label"] = expired_pantry_label
        evidence["expired_pantry_warning"] = expired_pantry_warning
        feedback_explanation = adb(
            "exec-out", "run-as", PACKAGE, "cat",
            "files/m5-feedback-explanation.txt"
        ).strip()
        if not feedback_explanation.startswith("После повторных отметок «долго готовить»"):
            raise RuntimeError("INVALID_SEEDED_FEEDBACK_EXPLANATION")
        feedback_target_day = adb(
            "exec-out", "run-as", PACKAGE, "cat",
            "files/m5-feedback-explanation-day.txt"
        ).strip()
        if not re.fullmatch(r"[0-6]", feedback_target_day):
            raise RuntimeError("INVALID_FEEDBACK_TARGET_DAY: " + feedback_target_day)
        evidence["feedback_explanation"] = feedback_explanation
        evidence["feedback_target_day_index"] = int(feedback_target_day)

        adb("shell", "am", "start", "-W", "-n", COMPONENT, timeout=60)
        last_xml, _ = await_ui("Покупки на неделю")
        before = pid()
        if not re.fullmatch(r"\d+", before):
            raise RuntimeError("APP_NOT_RUNNING_BEFORE_FORCE_STOP: " + before)
        evidence["pid_before_stop"] = before
        adb("shell", "am", "force-stop", PACKAGE)
        if pid():
            raise RuntimeError("FORCE_STOP_DID_NOT_KILL_PROCESS")
        evidence["steps"].append("adb_force_stop_confirmed_process_gone")

        adb("shell", "am", "start", "-W", "-n", COMPONENT, timeout=60)
        last_xml, nodes = await_ui("Покупки на неделю")
        after = pid()
        if not re.fullmatch(r"\d+", after) or before == after:
            raise RuntimeError("NO_DISTINCT_APP_PROCESS_AFTER_RELAUNCH")
        evidence["pid_after_relaunch"] = after
        if any(matches_text(n, "Настроим питание один раз") for n in nodes):
            raise RuntimeError("ONBOARDING_REAPPEARED_AFTER_COLD_START")
        evidence["steps"].append("cold_new_pid_opens_saved_week_not_onboarding")
        screenshot(output_dir / "01-cold-start-shopping.png")

        last_xml, nodes = open_tab(nodes, "Рецепты", "Меню и рецепты")
        last_xml, nodes = await_ui_scrolling("Приготовить сразу на 3 дня")
        evidence["steps"].append("day_1_batch_selection_restored_in_real_ui")
        screenshot(output_dir / "02-restored-meal-day1.png")

        # The meal marker can sit below the sticky day selector on a short
        # viewport. Return to the top before selecting the next day.
        last_xml, nodes = await_ui_scrolling("День 2", direction="backward")
        tap_label(nodes, "День 2")
        last_xml, nodes = await_ui_scrolling(
            "Блюдо готовится заранее на 3 дня")
        evidence["steps"].append("day_2_linked_batch_restored_in_real_ui")
        screenshot(output_dir / "03-restored-meal-day2.png")

        # Select the saved-week day that instrumentation identified as
        # showing the repeated-feedback explanation, then inspect the real UI.
        feedback_day_label = f"День {int(feedback_target_day) + 1}"
        last_xml, nodes = await_ui_scrolling(feedback_day_label, direction="backward")
        tap_label(nodes, feedback_day_label)
        last_xml, nodes = await_ui_scrolling(feedback_explanation)
        evidence["steps"].append(
            "repeated_time_feedback_explanation_survives_force_stop_cold_relaunch"
        )
        screenshot(output_dir / "04-feedback-explanation-after-restart.png")

        tap_label(nodes, "Продукты")
        last_xml, nodes = await_ui("Покупки на неделю")
        display = re.search(r"(\d+)x(\d+)", adb("shell", "wm", "size"))
        if display is None:
            raise RuntimeError("CANNOT_DETERMINE_EMULATOR_SCREEN_SIZE")
        width, height = map(int, display.groups())
        # Grocery list is below budget/store controls; Android UIAutomator
        # reports only visible nodes. Scroll the user-facing list to inspect it.
        visible_rows = set()
        visible_expired_warning = False
        previous_screen = None
        unchanged_screens = 0
        for _ in range(40):
            visible_rows.update(visible_shopping_rows(nodes))
            warning_is_visible = any(
                matches_text(node, expired_pantry_warning) for node in nodes
            )
            if warning_is_visible and not visible_expired_warning:
                screenshot(output_dir / "06-expired-stock-warning-after-cold-relaunch.png")
            visible_expired_warning = visible_expired_warning or warning_is_visible
            current_screen = tuple(
                (node.get("text", ""), node.get("content-desc", ""),
                 node.get("bounds", "")) for node in nodes
            )
            if current_screen == previous_screen:
                unchanged_screens += 1
            else:
                unchanged_screens = 0
            if unchanged_screens >= 2:
                break
            previous_screen = current_screen
            adb("shell", "input", "swipe", str(width // 2),
                str(height * 78 // 100), str(width // 2),
                str(height * 25 // 100), "320")
            time.sleep(0.5)
            last_xml, nodes = read_ui()
        else:
            raise RuntimeError(
                "SHOPPING_LIST_DID_NOT_REACH_A_STABLE_BOTTOM_AFTER_SCROLL: "
                f"found {len(visible_rows)} distinct rows"
            )
        if len(visible_rows) < 2:
            raise RuntimeError(
                "SAVED_SHOPPING_ROWS_NOT_VISIBLE_AFTER_SCROLL: "
                f"found {len(visible_rows)} distinct rows"
            )
        if visible_row_has_label(visible_rows, pantry_covered_label):
            raise RuntimeError(
                "PANTRY_STOCK_DID_NOT_REMOVE_COVERED_PURCHASE_AFTER_COLD_RELAUNCH: "
                + pantry_covered_label
            )
        evidence["steps"].append(
            "persisted_pantry_stock_removes_covered_product_from_real_shopping_ui"
        )
        if not visible_expired_warning:
            raise RuntimeError(
                "EXPIRED_PANTRY_WARNING_NOT_RESTORED_AFTER_COLD_RELAUNCH: "
                + expired_pantry_warning
            )
        if not visible_row_has_label(visible_rows, expired_pantry_label):
            raise RuntimeError(
                "EXPIRED_STOCK_WRONGLY_REDUCED_SHOPPING_AFTER_COLD_RELAUNCH: "
                + expired_pantry_label
            )
        evidence["steps"].append(
            "expired_pantry_warning_and_purchase_need_survive_force_stop_cold_relaunch"
        )
        evidence["steps"].append("weekly_shopping_list_remains_visible_after_restart")
        screenshot(output_dir / "05-restored-weekly-shopping.png")

        # A second isolated scenario follows a real Settings edit in the
        # production Compose flow, then kills the app process from ADB. This
        # verifies the repaired week, its compatible pin and derived shopping
        # count after MainActivity reconstructs from the actual DataStore file.
        adb("shell", "am", "force-stop", PACKAGE)
        adb("shell", "pm", "clear", PACKAGE)
        evidence["steps"].append("kitchen_restart_fixture_isolated_on_emulator")
        kitchen_result = adb(
            "shell", "am", "instrument", "-w", "-r",
            "-e", "class",
            "com.foodplan.ai.M5KitchenColdRestartSeedTest#editKitchenAndPersistSafeWeekForExternalColdRelaunch",
            "-e", "foodplan_m5_kitchen_seed", "1", RUNNER, timeout=240
        )
        if not re.search(r"\bOK\s*\(1\s+test\)", kitchen_result) or "FAILURES" in kitchen_result:
            raise RuntimeError("KITCHEN_EDIT_UI_SEED_FAILED: " + kitchen_result[-1800:])
        evidence["steps"].append("production_settings_edit_removed_oven_and_saved_safe_week")
        stale_recipe_name = adb(
            "exec-out", "run-as", PACKAGE, "cat",
            "files/m5-kitchen-stale-recipe-name.txt"
        ).strip()
        retained_recipe_name = adb(
            "exec-out", "run-as", PACKAGE, "cat",
            "files/m5-kitchen-retained-recipe-name.txt"
        ).strip()
        shopping_product_count_raw = adb(
            "exec-out", "run-as", PACKAGE, "cat",
            "files/m5-kitchen-shopping-product-count.txt"
        ).strip()
        if not stale_recipe_name or not retained_recipe_name or stale_recipe_name == retained_recipe_name:
            raise RuntimeError("INVALID_KITCHEN_RESTART_FIXTURE_RECIPE_MARKERS")
        if not shopping_product_count_raw.isdigit():
            raise RuntimeError("INVALID_KITCHEN_RESTART_SHOPPING_COUNT_MARKER")
        shopping_product_count = int(shopping_product_count_raw)
        evidence["kitchen_removed_recipe"] = stale_recipe_name
        evidence["kitchen_retained_pin"] = retained_recipe_name
        evidence["kitchen_shopping_product_count"] = shopping_product_count

        adb("shell", "am", "force-stop", PACKAGE)
        if pid():
            raise RuntimeError("KITCHEN_EDIT_FORCE_STOP_DID_NOT_KILL_PROCESS")
        evidence["steps"].append("adb_force_stop_after_actual_kitchen_edit")
        adb("shell", "am", "start", "-W", "-n", COMPONENT, timeout=60)
        kitchen_pid = pid()
        if not re.fullmatch(r"\d+", kitchen_pid):
            raise RuntimeError("KITCHEN_EDIT_APP_DID_NOT_COLD_LAUNCH")
        last_xml, nodes = await_ui("Покупки на неделю")
        if any(matches_text(node, "Настроим питание один раз") for node in nodes):
            raise RuntimeError("ONBOARDING_REAPPEARED_AFTER_KITCHEN_EDIT_RESTART")
        evidence["kitchen_edit_relaunch_pid"] = kitchen_pid
        evidence["steps"].append("cold_relaunch_opened_saved_kitchen_profile")

        last_xml, nodes = open_tab(nodes, "Рецепты", "Меню и рецепты")
        last_xml, nodes = await_ui_scrolling("День 1", direction="backward")
        tap_label(nodes, "День 1")
        last_xml, nodes = read_ui()
        assert_text_absent(nodes, stale_recipe_name, "STALE_OVEN_RECIPE_RESTORED")
        last_xml, nodes = await_ui_scrolling(retained_recipe_name)
        assert_kitchen_plan_reconciled(nodes, stale_recipe_name, retained_recipe_name)
        evidence["steps"].append("safe_meal_and_compatible_pin_visible_after_cold_relaunch")
        screenshot(output_dir / "07-kitchen-edit-cold-relaunch-menu.png")

        tap_label(nodes, "Продукты")
        last_xml, nodes = await_ui_scrolling("Продукты на 7 дней", direction="backward")
        last_xml, nodes = await_ui_scrolling(
            f"· {shopping_product_count} продуктов", max_swipes=16
        )
        assert_shopping_product_count(nodes, shopping_product_count)
        evidence["steps"].append("recomputed_weekly_shopping_count_visible_after_cold_relaunch")
        screenshot(output_dir / "08-kitchen-edit-cold-relaunch-shopping.png")

        evidence["status"] = "PASS_EMULATOR_OS_FORCE_STOP_COLD_RELAUNCH"
        evidence["release_gate"] = "BLOCKED_EXTERNAL_PHYSICAL_ANDROID_AND_M2_M4"
    except Exception as error:
        evidence["status"] = "FAIL_EMULATOR_COLD_RELAUNCH"
        evidence["reason"] = str(error)[:1800]
        capture_failure_diagnostics(output_dir)
        try:
            last_xml, _ = read_ui()
            screenshot(output_dir / "failure-screen.png")
        except Exception:
            pass
    finally:
        if last_xml:
            (output_dir / "last-ui.xml").write_text(last_xml, encoding="utf-8")
        (output_dir / "evidence.json").write_text(
            json.dumps(evidence, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8"
        )
    return evidence


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--output", default="m5-cold-restart-evidence")
    args = p.parse_args()
    evidence = run_probe(Path(args.output))
    print("M5 cold restart:", evidence["status"],
          "; steps:", len(evidence["steps"]), "; external physical QA still required")
    if evidence["status"] != "PASS_EMULATOR_OS_FORCE_STOP_COLD_RELAUNCH":
        print("M5 failure:", evidence.get("reason"))
        raise SystemExit(1)


if __name__ == "__main__":
    main()
