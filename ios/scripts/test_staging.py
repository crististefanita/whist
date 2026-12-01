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

    def testCanonicalAssignmentsFollowValidationAndNormalization(self):
        source = '''public record Sample(java.util.List<String> values, int count) {
    public Sample {
        values = java.util.List.copyOf(values);
        if (count < 0) { throw new IllegalArgumentException("braces { in a string }"); }
    }
}'''
        expanded = staging.expand_compact_constructors(source, {"Sample"})
        self.assertIn("public Sample(java.util.List<String> values, int count)", expanded)
        self.assertIn("this.values = values;", expanded)
        self.assertIn("this.count = count;", expanded)
        self.assertLess(expanded.index("values = java.util.List.copyOf"), expanded.index("this.values = values"))
        self.assertLess(expanded.index("throw new IllegalArgumentException"), expanded.index("this.count = count"))

    def testGenericCommasDoNotSplitRecordComponents(self):
        source = '''public record Sample(java.util.Map<String, Integer> values, int count) {
    public Sample { if (count < 0) throw new IllegalArgumentException(); }
}'''
        expanded = staging.expand_compact_constructors(source, {"Sample"})
        self.assertEqual(1, expanded.count("this.values = values;"))
        self.assertEqual(1, expanded.count("this.count = count;"))

    def testUnreviewedCompactConstructorsAreRejected(self):
        source = 'public record Sample(int count) {\n    public Sample { }\n}'
        with self.assertRaisesRegex(ValueError, "needs review"):
            staging.expand_compact_constructors(source, set())
        with self.assertRaisesRegex(ValueError, "needs review"):
            staging.expand_compact_constructors("class Changed {}", {"Sample"})

    def testRestoredPlayedCardsUseNestedValueEquality(self):
        source = 'public record PlayedCard(int seat, Card card) {\n    public PlayedCard { }\n}'
        expanded = staging.adapt(staging.PLAYED_CARD_PATH, source)
        self.assertIn("java.util.Objects.equals(card, other.card)", expanded)
        self.assertIn("this.card = card;", expanded)
        with self.assertRaisesRegex(ValueError, "needs review"):
            staging.adapt(staging.PLAYED_CARD_PATH,
                          source.replace("public PlayedCard { }", "public PlayedCard { }\n public boolean equals(Object value) { return false; }"))


if __name__ == "__main__":
    unittest.main()
