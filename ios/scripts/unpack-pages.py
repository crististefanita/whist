"""Extract only regular, flat assets from a GitHub Pages artifact."""
import io
import re
from pathlib import Path, PurePosixPath
import sys
import tarfile
import zipfile


def unpack(archive, destination):
    destination = Path(destination).resolve()
    destination.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(archive) as zipped:
        members = zipped.namelist()
        if members != ['artifact.tar']:
            raise ValueError('Expected exactly one GitHub Pages artifact.tar')
        data = zipped.read('artifact.tar')
    with tarfile.open(fileobj=io.BytesIO(data), mode='r:*') as tar:
        for item in tar:
            path = PurePosixPath(item.name)
            if item.isdir() and str(path) == '.':
                continue
            if (not item.isfile() or path.is_absolute() or len(path.parts) != 1 or path.name in ('.', '..')
                    or not re.fullmatch(r"[A-Za-z0-9._-]+", path.name)):
                raise ValueError('Unsupported Pages artifact entry: ' + item.name)
            target = destination / path.name
            if target.is_symlink():
                raise ValueError('Refusing an existing symbolic link')
            target.write_bytes(tar.extractfile(item).read())


if __name__ == '__main__':
    unpack(sys.argv[1], sys.argv[2])
