import importlib.util,unittest
from pathlib import Path
spec=importlib.util.spec_from_file_location('architecture',Path(__file__).with_name('reference-architecture.py'))
architecture=importlib.util.module_from_spec(spec);spec.loader.exec_module(architecture)
class ArchitectureTests(unittest.TestCase):
    def testIntelUsesTheActualX86SimulatorRuntime(self):
        for host in ('X64','x86_64'):
            self.assertEqual({'simulator':'simulator','clang':'x86_64','flavor':'iphone64-simulator'},architecture.profile(host))
    def testAppleSiliconUsesTheArmSimulatorRuntime(self):
        self.assertEqual('simulator64',architecture.profile('ARM64')['simulator'])
        self.assertEqual('arm64',architecture.profile('arm64')['clang'])
    def testUnknownArchitectureCannotReuseAConvenientRuntime(self):
        with self.assertRaisesRegex(ValueError,'Unsupported'):architecture.profile('unknown')
