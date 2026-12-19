"""Peanuts-style gamepad layout and independent floating-stick routing."""
import pathlib
import shutil
import subprocess
import tempfile
import unittest

REPO = pathlib.Path(__file__).resolve().parents[3]
SRC = REPO / 'android/app/src/main/java/dev/nxnative/android'
TEST = REPO / 'android/app/src/jvmtest/java/dev/nxnative/android/PeanutsPadJvmTest.java'

@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class PeanutsPadTest(unittest.TestCase):
    def test_routing_and_layout(self):
        with tempfile.TemporaryDirectory() as tmp:
            subprocess.run(['javac', '-Xlint:all', '-Werror', '-d', tmp,
                            str(SRC/'PadDefaults.java'), str(SRC/'StickFloat.java'), str(TEST)], check=True)
            result = subprocess.run(['java','-cp',tmp,'dev.nxnative.android.PeanutsPadJvmTest'],
                                    check=True, capture_output=True, text=True)
            self.assertEqual(result.stdout.strip(), 'ok')
