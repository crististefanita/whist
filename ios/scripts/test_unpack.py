import importlib.util
import io
from pathlib import Path
import tarfile
import tempfile
import unittest
import zipfile

spec = importlib.util.spec_from_file_location('unpack', Path(__file__).with_name('unpack-pages.py'))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


class PagesExtractionTests(unittest.TestCase):
    def archive(self, root, name, kind=tarfile.REGTYPE):
        data = io.BytesIO()
        with tarfile.open(fileobj=data, mode='w') as tar:
            item = tarfile.TarInfo(name)
            item.type = kind
            item.size = 4 if kind == tarfile.REGTYPE else 0
            item.linkname = '../outside'
            tar.addfile(item, io.BytesIO(b'test') if item.size else None)
        archive = root / 'pages.zip'
        with zipfile.ZipFile(archive, 'w') as zipped:
            zipped.writestr('artifact.tar', data.getvalue())
        return archive

    def testFlatFilesAreExtractedWithoutChangingBytes(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            module.unpack(self.archive(root, './table.mjs'), root / 'site')
            self.assertEqual(b'test', (root / 'site/table.mjs').read_bytes())

    def testTraversalAbsoluteAndNestedNamesAreRefused(self):
        for name in ('../outside', '/absolute', 'folder/file', r'..\outside', r'C:\outside'):
            with self.subTest(name=name), tempfile.TemporaryDirectory() as directory:
                root = Path(directory)
                with self.assertRaises(ValueError):
                    module.unpack(self.archive(root, name), root / 'site')

    def testLinksAreRefused(self):
        for kind in (tarfile.SYMTYPE, tarfile.LNKTYPE):
            with self.subTest(kind=kind), tempfile.TemporaryDirectory() as directory:
                root = Path(directory)
                with self.assertRaises(ValueError):
                    module.unpack(self.archive(root, 'link', kind), root / 'site')
