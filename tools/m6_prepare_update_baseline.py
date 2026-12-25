"""Prepare the main APK source tree as an M6 installed-update baseline.

The checkout is created under RUNNER_TEMP from origin/main. This helper edits
only that disposable worktree's Gradle app configuration when main is not older
than the candidate. A real older main version stays unchanged and is reported as
an actual update test. It never changes the FoodPlan source checkout or app ID.
"""
import argparse
from datetime import datetime, timezone
import json
from pathlib import Path
import re


def gradle_identity(path: Path):
    text = path.read_text(encoding="utf-8")
    app_ids = re.findall(r"(?m)^\s*applicationId\s*=\s*['\"]([^'\"]+)['\"]", text)
    versions = re.findall(r"(?m)^\s*versionCode\s*=\s*(\d+)\s*(?:\n|$)", text)
    if len(app_ids) != 1 or len(versions) != 1:
        raise ValueError("EXPECTED_ONE_APPLICATION_ID_AND_VERSION_CODE")
    return text, app_ids[0], int(versions[0])


def prepare_baseline(current_gradle: Path, baseline_gradle: Path, baseline_sha: str,
                     baseline_settings: Path | None = None):
    _, current_app_id, current_version = gradle_identity(current_gradle)
    baseline_text, baseline_app_id, baseline_version = gradle_identity(baseline_gradle)
    if baseline_app_id != current_app_id:
        raise ValueError("BASELINE_APPLICATION_ID_MISMATCH")
    if current_version <= 1:
        raise ValueError("CURRENT_VERSION_CODE_CANNOT_BE_DECREMENTED")
    is_test_override = baseline_version >= current_version
    if is_test_override:
        previous_version = current_version - 1
        patched, count = re.subn(
            r"(?m)^(\s*versionCode\s*=\s*)\d+(\s*(?:\n|$))",
            lambda m: m.group(1) + str(previous_version) + m.group(2),
            baseline_text,
        )
        if count != 1:
            raise ValueError("BASELINE_VERSION_CODE_PATCH_FAILED")
        baseline_gradle.write_text(patched, encoding="utf-8")
    _, patched_app_id, patched_version = gradle_identity(baseline_gradle)
    if patched_app_id != current_app_id or patched_version >= current_version:
        raise ValueError("BASELINE_IDENTITY_OR_VERSION_INVALID")
    mirror_added = False
    if baseline_settings is not None:
        settings_text = baseline_settings.read_text(encoding="utf-8")
        mirror = 'maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }'
        if mirror not in settings_text:
            if settings_text.count("mavenCentral()") != 2:
                raise ValueError("BASELINE_MAVEN_REPOSITORY_LAYOUT_CHANGED")
            settings_text = settings_text.replace(
                "mavenCentral()", mirror + "\n        mavenCentral()"
            )
            baseline_settings.write_text(settings_text, encoding="utf-8")
            mirror_added = True
    return {
        "checked_at_utc": datetime.now(timezone.utc).isoformat(),
        "package_name": current_app_id,
        "baseline_source_sha": baseline_sha,
        "baseline_version_code_before_test_override": baseline_version,
        "baseline_version_code": patched_version,
        "current_version_code": current_version,
        "baseline_version_code_is_test_override": is_test_override,
        "actual_main_to_candidate_version_increase": current_version > baseline_version,
        "baseline_signer_scope": "EPHEMERAL_PER_CI_RUN",
        "baseline_google_maven_mirror_added_for_ci": mirror_added,
        "persistent_release_signer_verified": False,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--current-gradle", required=True)
    parser.add_argument("--baseline-gradle", required=True)
    parser.add_argument("--baseline-settings", required=True)
    parser.add_argument("--baseline-sha", required=True)
    parser.add_argument("--output", required=True)
    args = parser.parse_args()
    evidence = prepare_baseline(
        Path(args.current_gradle), Path(args.baseline_gradle), args.baseline_sha,
        Path(args.baseline_settings)
    )
    output = Path(args.output)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(evidence, indent=2) + "\n", encoding="utf-8")
    print("Prepared temporary previous-version baseline:",
          evidence["package_name"], evidence["baseline_version_code"],
          "->", evidence["current_version_code"])


if __name__ == "__main__":
    main()
