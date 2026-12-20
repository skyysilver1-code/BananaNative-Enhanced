"""Peanuts-style gamepad layout and independent floating-stick routing."""
import pathlib
import shutil
import subprocess
import tempfile
import unittest

REPO = pathlib.Path(__file__).resolve().parents[3]
SRC = REPO / 'android/app/src/main/java/dev/nxnative/android'
TEST = REPO / 'android/app/src/jvmtest/java/dev/nxnative/android/PeanutsPadJvmTest.java'
SKIN_TEST = REPO / 'android/app/src/jvmtest/java/dev/nxnative/android/PadSkinJvmTest.java'
ASSETS = REPO / 'android/app/src/main/assets'

@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class PeanutsPadTest(unittest.TestCase):
    def test_routing_and_layout(self):
        with tempfile.TemporaryDirectory() as tmp:
            subprocess.run(['javac', '-Xlint:all', '-Werror', '-d', tmp,
                            str(SRC/'PadDefaults.java'), str(SRC/'StickFloat.java'), str(SRC/'PadSnap.java'), str(TEST)], check=True)
            result = subprocess.run(['java','-cp',tmp,'dev.nxnative.android.PeanutsPadJvmTest'],
                                    check=True, capture_output=True, text=True)
            self.assertEqual(result.stdout.strip(), 'ok')

    def test_button_style_pictures(self):
        with tempfile.TemporaryDirectory() as tmp:
            subprocess.run(['javac', '-Xlint:all', '-Werror', '-d', tmp,
                            str(SRC/'PadSkin.java'), str(SKIN_TEST)], check=True)
            result = subprocess.run(['java','-cp',tmp,'dev.nxnative.android.PadSkinJvmTest'],
                                    check=True, capture_output=True, text=True)
            lines = result.stdout.split()
            self.assertEqual(lines[-1], 'ok')
            paths = lines[:-1]
            self.assertEqual(len(paths), 96)
            for p in paths:
                f = ASSETS / p
                self.assertTrue(f.is_file(), p)
                self.assertEqual(f.read_bytes()[:8], b'\x89PNG\r\n\x1a\n', p)
            # no picture shipped that nothing draws
            shipped = {str(f.relative_to(ASSETS)) for f in (ASSETS/'padskin').rglob('*.png')}
            self.assertEqual(shipped, set(paths))

