"""Host-side unit checks for ADB UI parser and destructive-test safety."""
import tempfile
import unittest
from pathlib import Path
from unittest.mock import call, patch

import m5_emulator_cold_restart as cold

UI = '''<?xml version="1.0" encoding="UTF-8"?>
<hierarchy rotation="0">
<node text="Продукты на 7 дней" content-desc="" bounds="[0,50][400,150]"/>
<node text="Рецепты" content-desc="" bounds="[210,720][310,770]"/>
<node text="" content-desc="День 2" bounds="[120,150][200,190]"/>
<node text="Приготовить сразу на 3 дня" content-desc="" bounds="[40,300][350,340]"/>
</hierarchy>'''


class ColdRestartHostTests(unittest.TestCase):
    def test_parse_real_accessibility_text_and_bounds(self):
        nodes = cold.xml_nodes(UI)
        self.assertEqual(4, len(nodes))
        self.assertTrue(any(cold.matches_text(n, "Продукты на 7 дней") for n in nodes))
        self.assertTrue(any(cold.matches_text(n, "День 2") for n in nodes))
        self.assertEqual((260, 745), cold.center(nodes[1]["bounds"]))

    def test_first_week_manifest_requires_seven_days_and_ordered_meal_slots(self):
        manifest = "\n".join(
            f"{day}\t{slot}\tMeal {day}-{slot}"
            for day in range(7) for slot in range(3)
        )
        expected = cold.parse_week_meal_manifest(manifest)
        self.assertEqual(7, len(expected))
        self.assertEqual(["Meal 0-0", "Meal 0-1", "Meal 0-2"], expected[0])
        self.assertEqual(["Meal 6-0", "Meal 6-1", "Meal 6-2"], expected[6])
        with self.assertRaisesRegex(ValueError, "INVALID_INITIAL_WEEK_MANIFEST"):
            cold.parse_week_meal_manifest(manifest.replace("6\t2\tMeal 6-2", "5\t2\tMeal 5-2"))

    def test_cold_restart_requires_expected_meals_and_shopping(self):
        menu_nodes = cold.xml_nodes("""<hierarchy>
<node text="Блюдо 1"/><node text="Блюдо 2"/><node text="Блюдо 3"/>
</hierarchy>""")
        cold.assert_recipe_name_visible(menu_nodes, 0, "Блюдо 1")
        with self.assertRaisesRegex(RuntimeError,
                                    "INITIAL_WEEK_MEALS_MISSING_AFTER_COLD_RELAUNCH"):
            cold.assert_recipe_name_visible(menu_nodes, 1, "Блюдо 4")

        rows = {("Рис", "Купить 200 г")}
        cold.assert_shopping_labels_present(rows, ["Рис"])
        with self.assertRaisesRegex(RuntimeError,
                                    "INITIAL_WEEK_PURCHASES_MISSING_AFTER_COLD_RELAUNCH"):
            cold.assert_shopping_labels_present(rows, ["Рис", "Капуста"])

    @patch("m5_emulator_cold_restart.await_ui_scrolling")
    @patch("m5_emulator_cold_restart.assert_recipe_name_visible")
    def test_first_week_meal_scan_returns_to_week_header_then_moves_down(
            self, assert_visible, await_scrolling):
        await_scrolling.return_value = ("<hierarchy />", [])
        cold.assert_restored_day_meals(
            0, ["Завтрак", "Обед", "Ужин"]
        )

        self.assertEqual([
            call("За неделю по использованным количествам:", direction="backward"),
            call("Завтрак", direction="forward"),
            call("Обед", direction="forward"),
            call("Ужин", direction="forward"),
        ], await_scrolling.call_args_list)
        self.assertEqual(3, assert_visible.call_count)

    def test_vertical_recipe_scan_uses_short_slow_swipes_inside_the_scroll_view(self):
        nodes = cold.xml_nodes("""<hierarchy>
<node class="android.widget.HorizontalScrollView" scrollable="true"
 bounds="[16,68][304,116]"/>
<node class="android.widget.ScrollView" scrollable="true"
 bounds="[16,152][304,536]"/>
</hierarchy>""")

        self.assertEqual(
            (160, 496, 160, 376, 900),
            cold.vertical_scroll_gesture(nodes, "forward"))
        self.assertEqual(
            (160, 192, 160, 312, 900),
            cold.vertical_scroll_gesture(nodes, "backward"))

    @patch("m5_emulator_cold_restart.time.sleep")
    @patch("m5_emulator_cold_restart.adb")
    @patch("m5_emulator_cold_restart.read_ui")
    def test_initial_week_shopping_scan_uses_short_slow_viewport_swipes(
            self, read_ui, adb, sleep):
        first = """<hierarchy>
<node class="android.widget.ScrollView" scrollable="true"
 bounds="[0,68][320,536]"/>
<node text="Рис"/><node text="Купить 200 г"/>
<node text="Фасовка уточняется · Цена магазина неизвестна"/>
</hierarchy>"""
        second = """<hierarchy>
<node class="android.widget.ScrollView" scrollable="true"
 bounds="[0,68][320,536]"/>
<node text="Картофель"/><node text="Купить 500 г"/>
<node text="Фасовка уточняется · Цена магазина неизвестна"/>
</hierarchy>"""
        read_ui.side_effect = [
            (first, cold.xml_nodes(first)),
            (second, cold.xml_nodes(second)),
        ]

        rows = cold.scan_shopping_rows(["Рис", "Картофель"])

        self.assertEqual({"Рис", "Картофель"}, {name for name, _ in rows})
        adb.assert_called_once_with(
            "shell", "input", "swipe", "160", "496", "160", "376", "900"
        )
        sleep.assert_called_once_with(0.5)

    @patch("m5_emulator_cold_restart.time.sleep")
    @patch("m5_emulator_cold_restart.adb")
    @patch("m5_emulator_cold_restart.read_ui")
    def test_initial_week_shopping_scan_fails_if_a_need_never_becomes_visible(
            self, read_ui, adb, _sleep):
        screen = """<hierarchy>
<node class="android.widget.ScrollView" scrollable="true"
 bounds="[0,68][320,536]"/>
<node text="Рис"/><node text="Купить 200 г"/>
<node text="Фасовка уточняется · Цена магазина неизвестна"/>
</hierarchy>"""
        read_ui.side_effect = [
            (screen, cold.xml_nodes(screen)),
            (screen, cold.xml_nodes(screen)),
        ]

        with self.assertRaisesRegex(
                RuntimeError, "INITIAL_WEEK_PURCHASES_MISSING_AFTER_COLD_RELAUNCH"):
            cold.scan_shopping_rows(["Рис", "Морковь"], max_swipes=1)

        adb.assert_called_once()

    @patch("m5_emulator_cold_restart.time.sleep")
    @patch("m5_emulator_cold_restart.adb")
    @patch("m5_emulator_cold_restart.read_ui")
    def test_offscreen_week_day_is_revealed_by_horizontal_tab_scroll(
            self, read_ui, adb, _sleep):
        before = """<hierarchy>
<node class="android.widget.HorizontalScrollView" scrollable="true"
 bounds="[16,68][304,116]">
 <node text="День 4" bounds="[287,82][304,102]"/>
</node></hierarchy>"""
        after = """<hierarchy>
<node class="android.widget.HorizontalScrollView" scrollable="true"
 bounds="[16,68][304,116]">
 <node text="День 5" bounds="[32,82][79,102]"/>
</node></hierarchy>"""
        read_ui.side_effect = [
            (before, cold.xml_nodes(before)),
            (after, cold.xml_nodes(after)),
        ]

        result = cold.await_day_tab(4)

        self.assertEqual((after, cold.xml_nodes(after)), result)
        adb.assert_called_once_with(
            "shell", "input", "swipe", "280", "92", "40", "92", "320"
        )

    @patch("m5_emulator_cold_restart.time.sleep")
    @patch("m5_emulator_cold_restart.tap_label")
    @patch("m5_emulator_cold_restart.read_ui")
    def test_waits_through_emulator_launcher_anr_dialog(self, read_ui, tap_label, _sleep):
        dialog = '''<hierarchy>
<node text="Pixel Launcher isn't responding" bounds="[40,246][280,292]"/>
<node text="Close app" bounds="[16,307][304,355]"/>
<node text="Wait" bounds="[16,355][304,403]"/>
</hierarchy>'''
        home = '''<hierarchy>
<node text="FoodPlan AI" bounds="[16,10][180,50]"/>
<node text="Покупки на неделю" bounds="[16,52][240,76]"/>
</hierarchy>'''
        read_ui.side_effect = [
            (dialog, cold.xml_nodes(dialog)), (home, cold.xml_nodes(home))
        ]

        result = cold.await_ui("Покупки на неделю", seconds=2)

        tap_label.assert_called_once_with(cold.xml_nodes(dialog), "Wait")
        self.assertIn("Покупки на неделю", result[0])

    def test_scrolled_shopping_rows_count_even_when_heading_is_offscreen(self):
        rows = """<hierarchy>
<node text="Сыр Гауда" bounds="[0,0][100,30]"/>
<node text="Нужно купить: 230 г" bounds="[0,30][100,60]"/>
<node text="Фасовка уточняется · Цена неизвестна" bounds="[0,60][300,90]"/>
<node text="Чечевица сухая" bounds="[0,90][100,120]"/>
<node text="Нужно купить: 448 г" bounds="[0,120][100,150]"/>
<node text="Фасовка уточняется · Цена неизвестна" bounds="[0,150][300,180]"/>
</hierarchy>"""
        self.assertEqual(2, len(cold.visible_shopping_rows(cold.xml_nodes(rows))))
        self.assertEqual(set(), cold.visible_shopping_rows(cold.xml_nodes(UI)))

    @patch("m5_emulator_cold_restart.await_ui")
    @patch("m5_emulator_cold_restart.tap_label")
    def test_recipe_tab_waits_for_its_screen_before_scrolling(self, tap_label,
                                                             await_ui):
        nodes = cold.xml_nodes(UI)
        await_ui.return_value = (UI, nodes)

        result = cold.open_tab(nodes, "Рецепты", "Меню и рецепты")

        tap_label.assert_called_once_with(nodes, "Рецепты")
        await_ui.assert_called_once_with("Меню и рецепты")
        self.assertEqual((UI, nodes), result)

    def test_real_new_products_screen_after_force_stop_is_not_a_false_failure(self):
        # Extracted literal strings from emulator CI #40014617540 failure UI.
        # The selected 3-day meal and list were actually RESTORED; the probe
        # still required obsolete "Нужно купить:" copy and incorrectly failed.
        rows = """<hierarchy>
<node text="Сыр Гауда" bounds="[0,10][280,40]"/>
<node text="Купить 174 г" bounds="[0,41][280,80]"/>
<node text="Фасовка уточняется · Цена магазина неизвестна" bounds="[0,81][300,121]"/>
<node text="Творог" bounds="[0,122][280,158]"/>
<node text="Купить 1103 г" bounds="[0,159][280,195]"/>
<node text="Фасовка уточняется · Цена магазина неизвестна" bounds="[0,196][300,236]"/>
<node text="Треска" bounds="[0,237][280,274]"/>
<node text="Купить 1071 г" bounds="[0,275][280,309]"/>
<node text="Фасовка уточняется · Цена магазина неизвестна" bounds="[0,310][300,345]"/>
</hierarchy>"""
        self.assertEqual(3, len(cold.visible_shopping_rows(cold.xml_nodes(rows))))
        self.assertEqual(set(), cold.visible_shopping_rows(cold.xml_nodes(
            """<hierarchy>
            <node text="Продукты на 7 дней"/>
            <node text="Фасовка уточняется"/>
            <node text="Купить что-нибудь"/>
            </hierarchy>""")))

    def test_verified_pack_rows_prove_ingredient_demand_without_old_label(self):
        rows = """<hierarchy>
<node text="Рис"/>
<node text="2 уп. по 800 г · ~99,98 ₽"/>
<node text="По рецептам: 901 г"/>
<node text="Чечевица"/>
<node text="3 уп. по 450 г · ~129,99 ₽"/>
<node text="По рецептам: 1103 г"/>
</hierarchy>"""
        self.assertEqual(2, len(cold.visible_shopping_rows(cold.xml_nodes(rows))))

    def test_pantry_coverage_checks_only_real_purchase_rows(self):
        rows = cold.visible_shopping_rows(cold.xml_nodes("""<hierarchy>
<node text="Сыр Гауда" bounds="[0,0][200,30]"/>
<node text="Купить 230 г" bounds="[0,30][200,60]"/>
<node text="Фасовка уточняется" bounds="[0,60][300,90]"/>
</hierarchy>"""))
        self.assertTrue(cold.visible_row_has_label(rows, "Сыр Гауда"))
        self.assertFalse(cold.visible_row_has_label(rows, "Рис"))

    def test_expiry_warning_does_not_replace_ingredient_label_in_purchase_row(self):
        rows = cold.visible_shopping_rows(cold.xml_nodes("""<hierarchy>
<node text="Рис" bounds="[0,0][200,30]"/>
<node text="Дома: 447 г, срок годности истёк — в запас не засчитано."
      bounds="[0,30][300,70]"/>
<node text="Купить 447 г" bounds="[0,70][200,100]"/>
<node text="Фасовка уточняется · Цена магазина неизвестна"
      bounds="[0,100][300,130]"/>
</hierarchy>"""))
        self.assertTrue(cold.visible_row_has_label(rows, "Рис"))

    def test_kitchen_relaunch_requires_safe_replanned_meal_and_kept_pin(self):
        nodes = cold.xml_nodes("""<hierarchy>
<node text="Меню и рецепты"/>
<node text="Овсяная каша с яблоком"/>
<node text="Тушёная курица с гречкой"/>
</hierarchy>""")
        cold.assert_kitchen_plan_reconciled(
            nodes, "Омлет из духовки", "Тушёная курица с гречкой")
        with self.assertRaisesRegex(RuntimeError, "STALE_OVEN_RECIPE_RESTORED"):
            cold.assert_kitchen_plan_reconciled(
                cold.xml_nodes("""<hierarchy>
<node text="Омлет из духовки"/><node text="Тушёная курица с гречкой"/>
</hierarchy>"""), "Омлет из духовки", "Тушёная курица с гречкой")
        with self.assertRaisesRegex(RuntimeError, "COMPATIBLE_PIN_NOT_RESTORED"):
            cold.assert_kitchen_plan_reconciled(
                cold.xml_nodes("""<hierarchy><node text="Овсяная каша"/></hierarchy>"""),
                "Омлет из духовки", "Тушёная курица с гречкой")

    def test_kitchen_relaunch_shopping_count_matches_recomputed_week(self):
        nodes = cold.xml_nodes("""<hierarchy>
<node text="На 2 чел. · 19 продуктов"/>
</hierarchy>""")
        cold.assert_shopping_product_count(nodes, 19)
        with self.assertRaisesRegex(RuntimeError, "RECOMPUTED_SHOPPING_COUNT_MISMATCH"):
            cold.assert_shopping_product_count(nodes, 18)

    @patch("m5_emulator_cold_restart.adb")
    def test_taps_actual_accessibility_label_not_fixed_coordinates(self, fake_adb):
        nodes = cold.xml_nodes(UI)
        cold.tap_label(nodes, "Рецепты")
        fake_adb.assert_called_once_with(
            "shell", "input", "tap", "260", "745")
        fake_adb.reset_mock()
        cold.tap_label(nodes, "День 2")
        fake_adb.assert_called_once_with(
            "shell", "input", "tap", "160", "170")

    @patch("m5_emulator_cold_restart.time.sleep")
    @patch("m5_emulator_cold_restart.read_ui")
    @patch("m5_emulator_cold_restart.adb")
    def test_scrolls_recipes_to_find_restored_batch_label(self, fake_adb,
                                                         fake_read_ui, _sleep):
        not_visible = '''<hierarchy>
<node class="android.widget.ScrollView" scrollable="true"
 bounds="[16,152][304,536]"/>
<node text="День 1"/>
</hierarchy>'''
        visible = '''<hierarchy>
<node class="android.widget.ScrollView" scrollable="true"
 bounds="[16,152][304,536]"/>
<node text="Приготовить сразу на 3 дня"/>
</hierarchy>'''
        fake_read_ui.side_effect = [
            (not_visible, cold.xml_nodes(not_visible)),
            (visible, cold.xml_nodes(visible)),
        ]

        xml, nodes = cold.await_ui_scrolling("Приготовить сразу на 3 дня")

        self.assertIn("Приготовить сразу на 3 дня", xml)
        self.assertTrue(any(cold.matches_text(n, "Приготовить сразу на 3 дня")
                            for n in nodes))
        fake_adb.assert_any_call(
            "shell", "input", "swipe", "160", "496", "160", "376", "900")

    def test_bad_ui_geometry_and_missing_label_fail(self):
        with self.assertRaisesRegex(ValueError, "INVALID_UI_BOUNDS"):
            cold.center("missing")
        with self.assertRaisesRegex(ValueError, "EMPTY_UI_BOUNDS"):
            cold.center("[2,2][1,1]")
        with self.assertRaisesRegex(RuntimeError, "CONTROL_NOT_FOUND"):
            cold.tap_label(cold.xml_nodes(UI), "День 8")

    @patch("m5_emulator_cold_restart.adb")
    def test_never_clears_a_physical_phone(self, fake_adb):
        def pretend(*args, **kwargs):
            if args[:2] == ("shell", "getprop"):
                return "0"
            return ""
        fake_adb.side_effect = pretend
        with tempfile.TemporaryDirectory() as folder:
            report = cold.run_probe(Path(folder))
            self.assertEqual("FAIL_EMULATOR_COLD_RELAUNCH", report["status"])
            self.assertIn("REFUSE_DESTRUCTIVE_TEST_ON_NON_EMULATOR",
                          report["reason"])
            self.assertTrue((Path(folder) / "evidence.json").is_file())
        self.assertFalse(any(
            args[0][:3] == ("shell", "pm", "clear")
            for args in (call.args for call in fake_adb.call_args_list)))


if __name__ == "__main__":
    unittest.main()
