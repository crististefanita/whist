"""Recovery cannot replay passed or started native UI cases."""
import importlib.util
import pathlib
import tempfile
import unittest

spec = importlib.util.spec_from_file_location("native_ui", pathlib.Path(__file__).with_name("run-native-ui.py"))
native_ui = importlib.util.module_from_spec(spec)
spec.loader.exec_module(native_ui)


class NativeUiRecoveryTests(unittest.TestCase):
    def exercise(self, outcomes, suite="Journey"):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        log = pathlib.Path(directory.name) / (suite + ".log")
        calls, resets = [], []

        def invoke(command, destination):
            code, text = outcomes[len(calls)]
            calls.append(command)
            destination.write_text(text, encoding="utf-8")
            return code

        command = ["xcodebuild", "test-without-building", "-resultBundlePath",
                   str(pathlib.Path(directory.name) / (suite + ".xcresult"))]
        result = native_ui.run(command, "test-device", log, invoke, resets.append)
        return result, calls, resets, log

    def test_success_is_never_replayed(self):
        result, calls, resets, _ = self.exercise([(0, "Test Case passed")])
        self.assertEqual((result, len(calls), resets), (0, 1, []))

    def test_an_assertion_failure_is_preserved(self):
        result, calls, resets, _ = self.exercise([(65, "XCTAssertTrue failed")])
        self.assertEqual((result, len(calls), resets), (65, 1, []))

    def test_accessibility_before_cases_recovers_once_with_distinct_results(self):
        result, calls, resets, log = self.exercise([
            (65, "Timed out while loading Accessibility"), (0, "Test Case passed")])
        self.assertEqual((result, len(calls), resets), (0, 2, ["test-device"]))
        self.assertNotEqual(calls[0][-1], calls[1][-1])
        self.assertEqual(log.with_name("Journey.initialization-failure.log").read_text(),
                         "Timed out while loading Accessibility")

    def test_started_cases_cannot_be_replayed_by_an_accessibility_message(self):
        result, calls, resets, _ = self.exercise([
            (65, "Test Case '-[Flow play]' started.\nTimed out while loading Accessibility")])
        self.assertEqual((result, len(calls), resets), (65, 1, []))

    def test_a_second_initialization_failure_is_final(self):
        result, calls, resets, _ = self.exercise([
            (65, "Timed out while loading Accessibility"),
            (70, "Timed out while loading Accessibility")])
        self.assertEqual((result, len(calls), resets), (70, 2, ["test-device"]))

    def test_separate_journeys_retain_separate_retry_bundles(self):
        result, calls, _, _ = self.exercise([
            (65, "Timed out while loading Accessibility"), (0, "Test Case passed")], "SafariRestart")
        self.assertEqual(result, 0)
        self.assertEqual(pathlib.Path(calls[1][-1]).name, "SafariRestartRetry.xcresult")


if __name__ == "__main__":
    unittest.main()
