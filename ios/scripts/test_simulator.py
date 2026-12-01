import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location("simulator", Path(__file__).with_name("select-simulator.py"))
simulator = importlib.util.module_from_spec(spec)
spec.loader.exec_module(simulator)


class SimulatorTests(unittest.TestCase):
    def testInstalledRuntimeMatchesTheSelectedXcodeMajorVersion(self):
        inventory = {"devices": {
            "com.apple.CoreSimulator.SimRuntime.iOS-18-6": [
                {"isAvailable": True, "name": "iPhone 16", "udid": "supported"}],
            "com.apple.CoreSimulator.SimRuntime.iOS-26-5": [
                {"isAvailable": True, "name": "iPhone Air", "udid": "newer"}],
        }}
        self.assertEqual("supported", simulator.select_device(inventory, 18))
        self.assertEqual("newer", simulator.select_device(inventory, 26))

    def testUnavailableOrTooOldPhonesCannotQualifyTheApplication(self):
        inventory = {"devices": {
            "com.apple.CoreSimulator.SimRuntime.iOS-16-4": [
                {"isAvailable": True, "name": "iPhone 14", "udid": "old"}],
            "com.apple.CoreSimulator.SimRuntime.iOS-18-6": [
                {"isAvailable": False, "name": "iPhone 16", "udid": "unavailable"},
                {"isAvailable": True, "name": "iPad", "udid": "tablet"}],
        }}
        with self.assertRaisesRegex(RuntimeError, "No available iPhone"):
            simulator.select_device(inventory, 18)
