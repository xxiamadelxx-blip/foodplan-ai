import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

sys.path.insert(0, str(Path(__file__).parent))
import m6_unsigned_release_gate


class M6UnsignedReleaseGateTests(unittest.TestCase):
    def test_external_blocker_list_names_current_m2_evidence_not_old_review_count(self):
        with tempfile.TemporaryDirectory() as temp_dir:
            apk = Path(temp_dir) / "candidate.apk"
            with ZipFile(apk, "w") as archive:
                archive.writestr("AndroidManifest.xml", b"manifest")
                archive.writestr("classes.dex", b"dex")
                archive.writestr("assets/payload.bin", os.urandom(1_100_000))

            aapt = subprocess.CompletedProcess(
                ["aapt"], 0,
                stdout="package: name='com.foodplan.ai' versionCode='9'\n",
                stderr=""
            )
            unsigned = subprocess.CompletedProcess(
                ["apksigner"], 1, stdout="", stderr="DOES NOT VERIFY"
            )
            with patch.object(m6_unsigned_release_gate.subprocess, "run",
                              side_effect=[aapt, unsigned]):
                result = m6_unsigned_release_gate.inspect_apk(
                    apk, Path("aapt"), Path("apksigner")
                )

        blockers = result["outstanding_external_acceptance"]
        self.assertIn("M2_WHOLE_DISH_YIELD_RETENTION_AND_EXACT_SKU_LABEL_EVIDENCE",
                      blockers)
        self.assertNotIn("M2_150_INDEPENDENT_RECIPE_REVIEWS", blockers)


if __name__ == "__main__":
    unittest.main()
