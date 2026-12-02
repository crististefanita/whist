"""Retry only Accessibility initialization before any native UI case has started."""
import pathlib
import subprocess
import sys


def execute(command, log):
    with log.open("w", encoding="utf-8") as output:
        child = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                 text=True, encoding="utf-8", errors="replace")
        for line in child.stdout:
            output.write(line)
            output.flush()
            print(line, end="", flush=True)
        return child.wait()


def recover(device):
    subprocess.run(["xcrun", "simctl", "shutdown", device], check=False, timeout=30)
    subprocess.run(["xcrun", "simctl", "boot", device], check=True, timeout=60)
    subprocess.run(["xcrun", "simctl", "bootstatus", device, "-b"], check=True, timeout=180)


def run(command, device, log, invoke=execute, reset=recover):
    code = invoke(command, log)
    text = log.read_text(encoding="utf-8")
    initialization = "Timed out while loading Accessibility" in text
    if code == 0 or not initialization or "Test Case " in text:
        return code
    print("No UI case started; retaining the initialization failure and recovering once.", flush=True)
    log.rename(log.with_name(log.stem + ".initialization-failure.log"))
    reset(device)
    result = command.copy()
    index = result.index("-resultBundlePath") + 1
    bundle = pathlib.Path(result[index])
    result[index] = str(bundle.with_name(bundle.stem + "Retry" + bundle.suffix))
    return invoke(result, log)


if __name__ == "__main__":
    device, log, *command = sys.argv[1:]
    if not command or command[0] != "xcodebuild" or "-resultBundlePath" not in command:
        raise SystemExit("Use <device> <log> xcodebuild ... -resultBundlePath <path>")
    raise SystemExit(run(command, device, pathlib.Path(log)))
