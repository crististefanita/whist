import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location("staging", Path(__file__).with_name("stage-java-sources.py"))
staging = importlib.util.module_from_spec(spec)
spec.loader.exec_module(staging)


class StagingTests(unittest.TestCase):
    def testOnlyTheKnownConstructorExpressionIsAdapted(self):
        source = "before\n" + staging.INLINE_BUDGET + "\nafter"
        self.assertEqual("before\n" + staging.LOCAL_BUDGET + "\nafter",
                         staging.adapt(staging.ADAPTED_PATH, source))
        self.assertEqual(source, staging.adapt("other/Game.java", source))

    def testChangedOrRepeatedSourceRequiresReview(self):
        for source in ("changed budget", staging.INLINE_BUDGET * 2):
            with self.assertRaisesRegex(ValueError, "needs review"):
                staging.adapt(staging.ADAPTED_PATH, source)


if __name__ == "__main__":
    unittest.main()
