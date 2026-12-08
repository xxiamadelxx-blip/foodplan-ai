"""Tests for M6 baseline versioning and install-update preflight rules."""
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from m6_prepare_update_baseline import prepare_baseline
from m6_installed_update_smoke import (
    _await_focused_field,
    _field_matches_label,
    _contains_point,
    _enter_field,
    _is_focused_editable,
    _scroll_delta,
    _scroll_target_into_view,
    _select_tap_node,
    inspect_apk,
    validate_baseline_evidence,
    validate_update_pair,
)


class M6UpdateSmokeTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        root = Path(self.tmp.name)
        self.current = root / "current.gradle.kts"
        self.baseline = root / "baseline.gradle.kts"
        self.current.write_text(
            'defaultConfig {\n        applicationId = "com.foodplan.ai"\n'
            '        versionCode = 9\n    }\n', encoding="utf-8")
        self.baseline.write_text(
            'defaultConfig {\n        applicationId = "com.foodplan.ai"\n'
            '        versionCode = 8\n    }\n', encoding="utf-8")
        self.settings = Path(self.tmp.name) / "settings.gradle.kts"
        self.settings.write_text(
            'pluginManagement { repositories { mavenCentral() } }\n'
            'dependencyResolutionManagement { repositories { mavenCentral() } }\n',
            encoding="utf-8")
        self.apk = root / "candidate.apk"
        self.apk.write_bytes(b"x" * 1_100_000)

    def test_real_main_version_is_preserved_when_candidate_is_newer(self):
        before_current = self.current.read_text(encoding="utf-8")
        before_baseline = self.baseline.read_text(encoding="utf-8")
        evidence = prepare_baseline(self.current, self.baseline, "b" * 40,
                                    self.settings)
        self.assertEqual(8, evidence["baseline_version_code"])
        self.assertEqual(9, evidence["current_version_code"])
        self.assertFalse(evidence["baseline_version_code_is_test_override"])
        self.assertTrue(evidence["actual_main_to_candidate_version_increase"])
        self.assertTrue(evidence["baseline_google_maven_mirror_added_for_ci"])
        self.assertEqual(2, self.settings.read_text(encoding="utf-8").count(
            "maven-central.storage-download.googleapis.com/maven2"))
        self.assertEqual(before_current, self.current.read_text(encoding="utf-8"))
        self.assertEqual(before_baseline, self.baseline.read_text(encoding="utf-8"))

    def test_same_version_baseline_gets_only_a_temporary_test_override(self):
        self.current.write_text(self.current.read_text(encoding="utf-8").replace(
            "versionCode = 9", "versionCode = 8"), encoding="utf-8")
        before_current = self.current.read_text(encoding="utf-8")
        evidence = prepare_baseline(self.current, self.baseline, "b" * 40)
        self.assertEqual(7, evidence["baseline_version_code"])
        self.assertEqual(8, evidence["current_version_code"])
        self.assertTrue(evidence["baseline_version_code_is_test_override"])
        self.assertFalse(evidence["actual_main_to_candidate_version_increase"])
        self.assertEqual(before_current, self.current.read_text(encoding="utf-8"))
        self.assertIn("versionCode = 7", self.baseline.read_text(encoding="utf-8"))

    def test_package_mismatch_fails_before_editing_baseline(self):
        self.baseline.write_text(
            'applicationId = "other.app"\nversionCode = 8\n', encoding="utf-8")
        original = self.baseline.read_text(encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "BASELINE_APPLICATION_ID_MISMATCH"):
            prepare_baseline(self.current, self.baseline, "b" * 40)
        self.assertEqual(original, self.baseline.read_text(encoding="utf-8"))

    @patch("m6_installed_update_smoke._run")
    def test_release_apk_metadata_is_independently_read(self, run):
        run.side_effect = [
            "package: name='com.foodplan.ai' versionCode='7' versionName='old'\n"
            "launchable-activity: name='com.foodplan.ai.MainActivity'\n",
            "Verifies\nSigner #1 certificate SHA-256 digest: " + "a" * 64 + "\n",
        ]
        info = inspect_apk(self.apk, Path("/aapt"), Path("/apksigner"))
        self.assertEqual("com.foodplan.ai", info["package_name"])
        self.assertEqual(7, info["version_code"])
        self.assertEqual("a" * 64, info["signer_sha256"])

    def test_pair_requires_same_package_signer_and_increasing_version(self):
        baseline = {"package_name": "com.foodplan.ai", "signer_sha256": "a" * 64,
                    "version_code": 7}
        current = {"package_name": "com.foodplan.ai", "signer_sha256": "a" * 64,
                   "version_code": 8}
        self.assertTrue(validate_update_pair(baseline, current))
        with self.assertRaisesRegex(ValueError, "BASELINE_SIGNER_MISMATCH"):
            validate_update_pair(baseline, {**current, "signer_sha256": "b" * 64})
        with self.assertRaisesRegex(ValueError, "CURRENT_VERSION_CODE_NOT_NEWER"):
            validate_update_pair(baseline, {**current, "version_code": 7})
        with self.assertRaisesRegex(ValueError, "BASELINE_APPLICATION_ID_MISMATCH"):
            validate_update_pair({**baseline, "package_name": "other.app"}, current)

    def test_profile_field_requires_enabled_focused_editable_control(self):
        focused = {"class": "android.widget.EditText", "focused": "true",
                   "enabled": "true"}
        self.assertTrue(_is_focused_editable(focused))
        self.assertFalse(_is_focused_editable({**focused, "focused": "false"}))
        self.assertFalse(_is_focused_editable({**focused, "enabled": "false"}))
        self.assertFalse(_is_focused_editable(
            {**focused, "class": "android.widget.TextView"}))
        self.assertTrue(_contains_point("[10,20][110,80]", (50, 50)))
        self.assertFalse(_contains_point("[10,20][110,80]", (120, 50)))

    def test_profile_tap_targets_editable_parent_of_visible_label(self):
        label = {"class": "android.widget.TextView", "text": "Рост, см",
                 "bounds": "[30,100][100,120]", "clickable": "false"}
        field = {"class": "android.widget.EditText", "text": "",
                 "bounds": "[20,80][300,145]", "clickable": "true"}
        target = _select_tap_node([label, field], "Рост, см")
        self.assertIs(field, target)

    def test_scroll_delta_brings_partially_clipped_profile_field_fully_into_view(self):
        self.assertEqual(("up", 55), _scroll_delta(
            "[20,444][300,508]", "[20,31][300,477]"))
        self.assertEqual(("down", 55), _scroll_delta(
            "[20,0][300,60]", "[20,31][300,477]"))
        self.assertIsNone(_scroll_delta(
            "[20,100][300,145]", "[20,31][300,477]"))

    @patch("m6_installed_update_smoke.time.sleep", return_value=None)
    @patch("m6_installed_update_smoke._read_ui")
    @patch("m6_installed_update_smoke._adb")
    def test_clipped_editable_is_scrolled_then_reselected_from_fresh_hierarchy(
            self, adb, read_ui, sleep):
        viewport = {"class": "android.widget.ScrollView", "scrollable": "true",
                    "bounds": "[20,31][300,477]"}
        old_label = {"class": "android.widget.TextView", "text": "Рост, см",
                     "bounds": "[36,443][87,459]"}
        old_field = {"class": "android.widget.EditText", "text": "",
                     "bounds": "[20,444][300,508]"}
        new_label = {**old_label, "bounds": "[36,388][87,404]"}
        new_field = {**old_field, "bounds": "[20,389][300,453]"}
        read_ui.return_value = ("<hierarchy />", [viewport, new_label, new_field])

        nodes, target = _scroll_target_into_view(
            [viewport, old_label, old_field], old_field, "Рост, см")

        adb.assert_called_once_with("shell", "input", "swipe", "160", "447",
                                    "160", "392", "300")
        self.assertIs(new_field, target)
        self.assertEqual([viewport, new_label, new_field], nodes)

    @patch("m6_installed_update_smoke.time.sleep", return_value=None)
    @patch("m6_installed_update_smoke._read_ui")
    def test_focus_failure_reports_target_point_and_accessibility_candidates(
            self, read_ui, sleep):
        read_ui.return_value = ("<hierarchy />", [{
            "class": "android.widget.EditText", "hint": "Рост, см",
            "text": "", "bounds": "[20,80][300,145]",
            "focused": "false", "enabled": "true",
        }])

        with self.assertRaisesRegex(RuntimeError, "UI_FIELD_NOT_FOCUSED") as raised:
            _await_focused_field("Рост, см", (80, 60), seconds=0.02)

        message = str(raised.exception)
        self.assertIn("tap_point=(80, 60)", message)
        self.assertIn('"hint": "Рост, см"', message)
        self.assertIn('"focused": "false"', message)

    def test_focused_field_matches_its_label_after_android_scrolls_on_focus(self):
        # Opening the IME can scroll the form after the tap. The original tap
        # coordinate may then lie over the next input even though the intended
        # field is focused and its separate TextView label moved with it.
        label = {"class": "android.widget.TextView", "text": "Рост, см",
                 "bounds": "[36,355][87,371]"}
        height = {"class": "android.widget.EditText", "text": "",
                  "bounds": "[20,355][300,419]", "focused": "true",
                  "enabled": "true"}
        adjacent_weight = {"class": "android.widget.EditText", "text": "",
                           "bounds": "[20,431][300,495]", "focused": "false",
                           "enabled": "true"}
        self.assertTrue(_field_matches_label([label, height, adjacent_weight],
                                             height, "Рост, см"))
        self.assertFalse(_field_matches_label([label, height, adjacent_weight],
                                              adjacent_weight, "Рост, см"))

    @patch("m6_installed_update_smoke._await_focused_field",
           side_effect=RuntimeError("UI_FIELD_NOT_FOCUSED"))
    @patch("m6_installed_update_smoke._tap", return_value=(80, 60))
    @patch("m6_installed_update_smoke._await_text", return_value=[{"text": "Рост, см"}])
    @patch("m6_installed_update_smoke._adb")
    def test_profile_helper_stops_before_back_when_field_did_not_focus(
            self, adb, await_text, tap, focused):
        with self.assertRaisesRegex(RuntimeError, "UI_FIELD_NOT_FOCUSED"):
            _enter_field("Рост, см", "175")
        commands = [call.args for call in adb.call_args_list]
        self.assertNotIn(("shell", "input", "keyevent", "4"), commands)

    def test_installed_update_evidence_requires_actual_main_to_candidate_increase(self):
        baseline = {"package_name": "com.foodplan.ai", "version_code": 8}
        current = {"package_name": "com.foodplan.ai", "version_code": 9}
        evidence = {
            "package_name": "com.foodplan.ai",
            "baseline_source_sha": "b" * 40,
            "baseline_version_code": 8,
            "current_version_code": 9,
            "baseline_version_code_is_test_override": False,
            "actual_main_to_candidate_version_increase": True,
        }
        self.assertTrue(validate_baseline_evidence(
            evidence, baseline, current, "b" * 40
        ))
        with self.assertRaisesRegex(ValueError, "BASELINE_VERSION_CODE_TEST_OVERRIDE"):
            validate_baseline_evidence(
                {**evidence, "baseline_version_code_is_test_override": True},
                baseline, current, "b" * 40
            )
        with self.assertRaisesRegex(ValueError, "ACTUAL_MAIN_TO_CANDIDATE_VERSION_INCREASE_UNPROVEN"):
            validate_baseline_evidence(
                {**evidence, "actual_main_to_candidate_version_increase": False},
                baseline, current, "b" * 40
            )
        with self.assertRaisesRegex(ValueError, "BASELINE_EVIDENCE_APK_VERSION_MISMATCH"):
            validate_baseline_evidence(
                {**evidence, "baseline_version_code": 7},
                baseline, current, "b" * 40
            )

    def test_workflow_runs_update_only_on_ephemeral_emulator_and_does_not_upload_signatures(self):
        workflow = (Path(__file__).resolve().parents[1] /
                    ".github/workflows/m6-unsigned-release-candidate.yml").read_text(
                        encoding="utf-8")
        self.assertIn("git worktree add --detach", workflow)
        self.assertIn("android-emulator-runner@v2", workflow)
        self.assertIn("tools/m6_installed_update_smoke.py", workflow)
        self.assertIn('name: Install previous APK, update in place and restore profile', workflow)
        artifact = workflow.split(
            "name: Archive technical evidence and unsigned non-installable artifact", 1
        )[1].split("name: Release stays blocked", 1)[0]
        self.assertIn("app-release-unsigned.apk", artifact)
        self.assertIn("installed-update-smoke.json", artifact)
        sign_smoke = (Path(__file__).resolve().parents[1] /
                      "tools/m6_ephemeral_sign_smoke.sh").read_text(encoding="utf-8")
        self.assertIn("--baseline-evidence m6-build-evidence/update-baseline.json", sign_smoke)
        self.assertNotIn("signed-test-only.apk", artifact)
        self.assertNotIn("baseline-signed.apk", artifact)
        self.assertNotIn("test-only.p12", artifact)


if __name__ == "__main__":
    unittest.main()
